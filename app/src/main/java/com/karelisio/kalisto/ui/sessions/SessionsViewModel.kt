package com.karelisio.kalisto.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionMath
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.domain.flex.Flex
import com.karelisio.kalisto.ui.transfer.ImportUndoActions
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Carte de séance prête à afficher (calculs de `renderHome`) : [minutes] échauffement et
 * étirements compris, dont [flexMinutes] (0 s'ils sont désactivés).
 */
data class SessionCardUi(
    val session: Session,
    val totalSets: Int,
    val minutes: Int,
    val muscles: List<String>,
    val flexMinutes: Int = 0,
)

data class SessionsUiState(
    val loading: Boolean = true,
    val cards: List<SessionCardUi> = emptyList(),
    /** Échauffement + étirements automatiques (bouton 🔥) et leur durée. */
    val warmup: Boolean = true,
    val warmupMode: WarmupMode = WarmupMode.SHORT,
)

class SessionsViewModel(private val repository: KalistoRepository) : ViewModel() {

    val state: StateFlow<SessionsUiState> = combine(repository.sessions, repository.customExos, repository.settings) { sessions, custom, settings ->
        val byId = exerciseIndex(repository.library.lookup(custom))
        val flexSec = Flex.estimateSeconds(repository.library.flexCatalog, settings.warmup, settings.warmupMode)
        SessionsUiState(
            loading = false,
            cards = sessions.map { s ->
                SessionCardUi(
                    s, SessionMath.totalSets(s), SessionMath.estimatedMinutes(s, flexSec), SessionMath.muscles(s, byId::get),
                    SessionMath.flexMinutes(flexSec),
                )
            },
            warmup = settings.warmup,
            warmupMode = settings.warmupMode,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionsUiState())

    fun setWarmup(on: Boolean) = updateSettings { it.copy(warmup = on) }
    fun setWarmupMode(mode: WarmupMode) = updateSettings { it.copy(warmupMode = mode) }

    private fun updateSettings(transform: (Settings) -> Settings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }

    /** Bandeau « Données importées · Annuler l'import / Garder ». */
    val importUndo = ImportUndoActions(repository, viewModelScope)

    private val deletions = Channel<KalistoRepository.Removed<Session>>(Channel.BUFFERED)

    /** Séances supprimées, à proposer d'annuler (Snackbar). */
    val deleted: Flow<KalistoRepository.Removed<Session>> = deletions.receiveAsFlow()

    fun delete(id: String) {
        viewModelScope.launch { repository.deleteSession(id)?.let { deletions.send(it) } }
    }

    fun undoDelete(removed: KalistoRepository.Removed<Session>) {
        viewModelScope.launch { repository.restoreSession(removed.item, removed.index) }
    }
}

/** `getExoById` : premier exercice portant l'id (intégrés avant perso). */
fun exerciseIndex(catalog: List<Exercise>): Map<String, Exercise> =
    LinkedHashMap<String, Exercise>().apply { catalog.forEach { putIfAbsent(it.id, it) } }
