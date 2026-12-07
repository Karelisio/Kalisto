package com.karelisio.kalisto.ui.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.progression.Progression
import com.karelisio.kalisto.domain.progression.ProgressionSuggestion
import com.karelisio.kalisto.player.SessionPlayer
import com.karelisio.kalisto.player.engine.PlayerEngine
import com.karelisio.kalisto.player.engine.PlayerState
import com.karelisio.kalisto.player.review.ReviewAnswer
import com.karelisio.kalisto.player.review.SessionReview
import com.karelisio.kalisto.ui.LibraryUi
import com.karelisio.kalisto.ui.libraryUi
import com.karelisio.kalisto.ui.navigation.PlayerRoute
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

/** Ce que montre l'écran du lecteur. */
sealed interface PlayerUi {
    data object Loading : PlayerUi

    /** Séance supprimée ou vide. */
    data object Missing : PlayerUi

    data class Running(val state: PlayerState) : PlayerUi

    /**
     * Bilan (`renderReviewExo`) : une réponse par exercice ; [suggestions] = progressions
     * proposées, [applied] = index des exercices dont la progression a été appliquée.
     */
    data class Review(
        val state: PlayerState,
        val answers: List<ReviewAnswer>,
        val saving: Boolean,
        val suggestions: List<ProgressionSuggestion> = emptyList(),
        val applied: Set<Int> = emptySet(),
    ) : PlayerUi
}

/**
 * Écran du lecteur : démarre la séance de la route dans [SessionPlayer] (ou s'y rattache si
 * elle tourne déjà, après une recréation de l'activité), lance [com.karelisio.kalisto.player.PlayerService],
 * relaie les commandes et gère le bilan puis l'enregistrement dans le suivi.
 */
class PlayerViewModel(
    private val repository: KalistoRepository,
    private val player: SessionPlayer,
    savedState: SavedStateHandle,
    private val startService: () -> Unit,
    private val now: () -> Instant = Instant::now,
    /** Après l'enregistrement local (Health Connect) : entrée, début et fin réels ; ne doit pas bloquer. */
    private val onLogSaved: (Log, Instant, Instant) -> Unit = { _, _, _ -> },
) : ViewModel() {

    val sessionId: String = savedState.toRoute<PlayerRoute>().sessionId

    private val missing = MutableStateFlow(false)
    private val answers = MutableStateFlow<List<ReviewAnswer>?>(null)
    private val saving = MutableStateFlow(false)
    private val exits = Channel<Boolean>(Channel.BUFFERED)

    /** Suivi tel qu'avant cette séance (progression : « la fois précédente »). */
    private val previousLogs = MutableStateFlow<List<Log>?>(null)
    private val applied = MutableStateFlow<Set<Int>>(emptySet())

    /** Sortie du lecteur : vrai si la séance vient d'être enregistrée dans le suivi. */
    val exit: Flow<Boolean> = exits.receiveAsFlow()

    val library: StateFlow<LibraryUi> = repository.libraryUi()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUi())

    /** Vrai une fois la sortie demandée : l'écran garde son dernier contenu pendant la transition. */
    private val leaving = MutableStateFlow(false)
    private var lastShown: PlayerUi = PlayerUi.Loading

    private val progression = combine(previousLogs, applied) { logs, applied -> logs to applied }

    val ui: StateFlow<PlayerUi> = combine(player.state, answers, missing, saving, leaving) { state, answers, missing, saving, leaving ->
        when {
            missing -> PlayerUi.Missing
            state == null || state.session.id != sessionId -> PlayerUi.Loading
            state.isFinished -> PlayerUi.Review(state, answers ?: SessionReview.initialAnswers(state.session), saving)
            else -> PlayerUi.Running(state)
        } to leaving
    }.combine(progression) { (next, leaving), (logs, applied) ->
        val shown = if (next is PlayerUi.Review && logs != null) {
            next.copy(
                suggestions = Progression.suggest(next.state.session, SessionReview.completed(next.state.session, next.answers), logs),
                applied = applied,
            )
        } else {
            next
        }
        if (leaving && shown == PlayerUi.Loading) lastShown else shown.also { lastShown = it }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, PlayerUi.Loading)

    init {
        viewModelScope.launch { previousLogs.value = repository.logs.first() }
        viewModelScope.launch {
            val current = player.state.value
            if (current != null && current.session.id == sessionId) {
                // Séance déjà en cours (activité recréée, retour par la notification).
                if (!current.isFinished) startService()
                return@launch
            }
            val session = repository.sessions.first().firstOrNull { it.id == sessionId }
            if (session != null && player.start(session)) startService() else missing.value = true
        }
    }

    /** Horloge monotone du moteur, pour l'animation continue de l'anneau. */
    fun clock(): Long = player.now()

    fun tick() = player.tick()
    fun togglePause() = player.togglePause()
    fun skip() = player.skip()
    fun completeSet() = player.completeSet()
    fun restart() = player.restart()
    fun restMinus() = player.adjustRest(-PlayerEngine.REST_ADJUST_STEP)
    fun restPlus() = player.adjustRest(PlayerEngine.REST_ADJUST_STEP)

    /** Quitter en cours de séance (après confirmation) : rien n'est enregistré. */
    fun abandon() = leave(saved = false)

    // ---------- Bilan ----------

    private fun editAnswer(index: Int, transform: (ReviewAnswer) -> ReviewAnswer) {
        val state = player.state.value ?: return
        answers.update { list ->
            (list ?: SessionReview.initialAnswers(state.session)).mapIndexed { i, a -> if (i == index) transform(a) else a }
        }
    }

    /**
     * « Comme prévu » (coché) ou « Détailler » : revenir à « comme prévu » remet chaque série à
     * l'objectif, comme la version material-design ; détailler garde les valeurs saisies.
     */
    fun setAsPlanned(index: Int, asPlanned: Boolean) {
        val exo = player.state.value?.session?.exos?.getOrNull(index) ?: return
        editAnswer(index) { if (asPlanned) ReviewAnswer.initial(exo) else it.copy(detailed = true) }
    }

    /** Valeur réalisée de la série [set] (répétitions ou secondes), chiffres seulement. */
    fun setRep(index: Int, set: Int, text: String) = editAnswer(index) { a ->
        a.copy(reps = a.reps.mapIndexed { j, r -> if (j == set) text.filter(Char::isDigit).take(MAX_DIGITS) else r })
    }

    /** « Enregistrer dans le suivi » : entrée au format material-design, puis fin du lecteur. */
    fun save() {
        val review = ui.value as? PlayerUi.Review ?: return
        if (saving.value) return
        saving.value = true
        viewModelScope.launch {
            try {
                val end = now()
                val log = SessionReview.buildLog(review.state.session, review.answers, end)
                repository.addLog(log)
                val state = review.state
                val finished = state.finishedAtWallMs?.let(Instant::ofEpochMilli) ?: end
                val started = state.elapsedMs?.let { finished.minusMillis(it) } ?: finished
                onLogSaved(log, if (state.startedAtWallMs > 0) Instant.ofEpochMilli(state.startedAtWallMs) else started, finished)
                leave(saved = true)
            } finally {
                saving.value = false
            }
        }
    }

    /** « Appliquer » une progression suggérée : modifie la séance (pas l'entrée du suivi). */
    fun applyProgression(suggestion: ProgressionSuggestion) {
        if (suggestion.exoIndex in applied.value) return
        viewModelScope.launch {
            val ok = repository.applyProgression(
                sessionId = sessionId,
                exoIndex = suggestion.exoIndex,
                expectedName = suggestion.exo.name,
                expectedValue = suggestion.exo.value,
                newValue = suggestion.newValue,
            )
            if (ok) applied.update { it + suggestion.exoIndex }
        }
    }

    /** « Ne pas enregistrer ». */
    fun discard() = leave(saved = false)

    private fun leave(saved: Boolean) {
        leaving.value = true
        player.stop()
        exits.trySend(saved)
    }

    private companion object {
        const val MAX_DIGITS = 4
    }
}
