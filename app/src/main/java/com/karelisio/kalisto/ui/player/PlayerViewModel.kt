package com.karelisio.kalisto.ui.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Lunges
import com.karelisio.kalisto.domain.flex.Flex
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
import com.karelisio.kalisto.ui.sessions.exerciseIndex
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
import kotlin.random.Random

/** Ce que montre l'écran du lecteur. */
sealed interface PlayerUi {
    data object Loading : PlayerUi

    /** Séance supprimée ou vide. */
    data object Missing : PlayerUi

    /** Séance faite uniquement de fentes, toutes retirées par « Éviter les fentes ». */
    data object OnlyLunges : PlayerUi

    data class Running(val state: PlayerState) : PlayerUi

    /**
     * Bilan (`renderReviewExo`) : une réponse par exercice de la séance jouée (échauffement et
     * étirements compris, non affichés) ; [suggestions] = progressions proposées (index de la
     * séance enregistrée), [applied] = celles appliquées ; [feeling] et [note] = ressenti et note.
     */
    data class Review(
        val state: PlayerState,
        val answers: List<ReviewAnswer>,
        val saving: Boolean,
        val suggestions: List<ProgressionSuggestion> = emptyList(),
        val applied: Set<Int> = emptySet(),
        val feeling: Feeling? = null,
        val note: String = "",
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
    /** Hasard de l'échauffement / des étirements automatiques (`Math.random`). */
    private val random: () -> Double = Random.Default::nextDouble,
    /** Après l'enregistrement local (Health Connect) : entrée, début et fin réels ; ne doit pas bloquer. */
    private val onLogSaved: (Log, Instant, Instant) -> Unit = { _, _, _ -> },
) : ViewModel() {

    val sessionId: String = savedState.toRoute<PlayerRoute>().sessionId

    private val missing = MutableStateFlow<PlayerUi?>(null)
    private val answers = MutableStateFlow<List<ReviewAnswer>?>(null)
    private val saving = MutableStateFlow(false)
    private val exits = Channel<Boolean>(Channel.BUFFERED)

    /** Suivi tel qu'avant cette séance (progression : « la fois précédente »). */
    private val previousLogs = MutableStateFlow<List<Log>?>(null)
    private val applied = MutableStateFlow<Set<Int>>(emptySet())
    private val feeling = MutableStateFlow<Feeling?>(null)
    private val note = MutableStateFlow("")

    /** Conseils ouverts pendant que le chrono tournait : il repart (après 3 s) à leur fermeture. */
    private var resumeAfterTips = false

    /** Sortie du lecteur : vrai si la séance vient d'être enregistrée dans le suivi. */
    val exit: Flow<Boolean> = exits.receiveAsFlow()

    val library: StateFlow<LibraryUi> = repository.libraryUi()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUi())

    /** Vrai une fois la sortie demandée : l'écran garde son dernier contenu pendant la transition. */
    private val leaving = MutableStateFlow(false)
    private var lastShown: PlayerUi = PlayerUi.Loading

    private val progression = combine(previousLogs, applied) { logs, applied -> logs to applied }
    private val feelingAndNote = combine(feeling, note) { f, n -> f to n }

    val ui: StateFlow<PlayerUi> = combine(player.state, answers, missing, saving, leaving) { state, answers, missing, saving, leaving ->
        when {
            missing != null -> missing
            state == null || state.session.id != sessionId -> PlayerUi.Loading
            state.isFinished -> PlayerUi.Review(state, answers ?: state.answers, saving)
            else -> PlayerUi.Running(state)
        } to leaving
    }.combine(progression) { (next, leaving), (logs, applied) ->
        val shown = if (next is PlayerUi.Review && logs != null) {
            // Progression sur la séance enregistrée : sans l'échauffement ni les étirements.
            val (main, mainAnswers) = SessionReview.withoutFlex(next.state.session, next.answers)
            next.copy(suggestions = Progression.suggest(main, SessionReview.completed(main, mainAnswers), logs), applied = applied)
        } else {
            next
        }
        shown to leaving
    }.combine(feelingAndNote) { (next, leaving), (feeling, note) ->
        val shown = if (next is PlayerUi.Review) next.copy(feeling = feeling, note = note) else next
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
            val settings = repository.settings.first()
            val byId = exerciseIndex(repository.library.lookup(repository.customExos.first()))
            // « Éviter les fentes » : fentes retirées de la COPIE jouée (bilan, suivi et
            // échauffement ne voient que ce qui est joué).
            val main = session?.let { Lunges.filter(it, settings.avoidLunges, byId::get) }
            if (session != null && session.exos.isNotEmpty() && main?.exos?.isEmpty() == true) {
                missing.value = PlayerUi.OnlyLunges
                return@launch
            }
            // Échauffement et étirements automatiques : ajoutés à une COPIE, jamais enregistrés.
            val played = main?.let {
                Flex.withFlex(it, repository.library.flexCatalog, settings, repository.equipment.first(), byId::get, random)
            }
            if (played != null && player.start(played)) startService() else missing.value = PlayerUi.Missing
        }
    }

    /** Horloge monotone du moteur, pour l'animation continue de l'anneau. */
    fun clock(): Long = player.now()

    fun tick() = player.tick()
    fun togglePause() = player.togglePause()

    /** « Passer » : une série à répétitions demande d'abord ce qui a été fait (« Rep max »). */
    fun skip() {
        if (player.state.value?.awaitsSetDone == true) player.askRepCount() else player.skip()
    }

    fun completeSet() = player.completeSet()
    fun cancelRepCount() = player.cancelRepCount()

    /** « Valider » la saisie « Rep max » ([text] : chiffres, vide = 0). */
    fun confirmRepCount(text: String) = player.confirmRepCount(SessionReview.readCount(text))
    fun confirmSideSwitch() = player.confirmSideSwitch()
    fun skipSideBreak() = player.skipSideBreak()

    /** Ouverture des conseils : le chrono est mis en pause pendant la lecture. */
    fun openTips() {
        resumeAfterTips = player.pauseForTips() || resumeAfterTips
    }

    /** Conseils refermés : reprise après le décompte [PlayerEngine.RESUME_DELAY_SEC] s s'il tournait. */
    fun closeTips() {
        if (resumeAfterTips) player.startResumeDelay()
        resumeAfterTips = false
    }

    /** « Reprendre maintenant » pendant le décompte de reprise. */
    fun resumeNow() = player.resume()
    fun restart() = player.restart()
    fun restMinus() = player.adjustRest(-PlayerEngine.REST_ADJUST_STEP)
    fun restPlus() = player.adjustRest(PlayerEngine.REST_ADJUST_STEP)

    /** Quitter en cours de séance (après confirmation) : rien n'est enregistré. */
    fun abandon() = leave(saved = false)

    // ---------- Bilan ----------

    private fun editAnswer(index: Int, transform: (ReviewAnswer) -> ReviewAnswer) {
        val state = player.state.value ?: return
        answers.update { list ->
            (list ?: state.answers).mapIndexed { i, a -> if (i == index) transform(a) else a }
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

    /** Ressenti : toucher le ressenti choisi le désélectionne (`data-feeling`). */
    fun toggleFeeling(value: Feeling) = feeling.update { if (it == value) null else value }

    fun setNote(text: String) {
        note.value = text.take(com.karelisio.kalisto.exchange.Clean.MAX_NOTE)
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
                val log = SessionReview.buildLog(review.state.session, review.answers, end, review.feeling, review.note)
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

    /**
     * « Appliquer » une progression suggérée : modifie la séance (pas l'entrée du suivi).
     * [ProgressionSuggestion.exoIndex] désigne l'exercice joué ; si des fentes ont été retirées,
     * l'exercice de la séance enregistrée est retrouvé par [Lunges.savedIndex].
     */
    fun applyProgression(suggestion: ProgressionSuggestion) {
        if (suggestion.exoIndex in applied.value) return
        val state = player.state.value ?: return
        viewModelScope.launch {
            val saved = repository.sessions.first().firstOrNull { it.id == sessionId } ?: return@launch
            val main = state.session.copy(exos = state.session.exos.filter { it.meta == null })
            val savedIndex = Lunges.savedIndex(saved, main, suggestion.exoIndex) ?: return@launch
            val ok = repository.applyProgression(
                sessionId = sessionId,
                exoIndex = savedIndex,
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
