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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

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

    /** Ordre affiché pendant un glisser (ids), avant son enregistrement ; null = ordre enregistré. */
    private val dragOrder = MutableStateFlow<List<String>?>(null)

    private val orderedSessions = combine(repository.sessions, dragOrder) { sessions, order ->
        if (order == null) sessions else applyOrder(sessions, order)
    }

    val state: StateFlow<SessionsUiState> = combine(orderedSessions, repository.customExos, repository.settings) { sessions, custom, settings ->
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

    /** Glisser en cours : la séance [fromId] passe à la place de [toId] (affichage seulement). */
    fun dragMove(fromId: String, toId: String) {
        val ids = dragOrder.value ?: state.value.cards.map { it.session.id }
        val from = ids.indexOf(fromId)
        val to = ids.indexOf(toId)
        if (from < 0 || to < 0 || from == to) return
        dragOrder.value = ids.toMutableList().apply { add(to, removeAt(from)) }
    }

    /** Fin du glisser de [id] : la nouvelle position est enregistrée (transaction), puis l'ordre affiché suit la base. */
    fun dragEnd(id: String) {
        val ids = dragOrder.value ?: return
        viewModelScope.launch {
            repository.moveSession(id, ids.indexOf(id))
            // Garde l'ordre glissé jusqu'à ce que la base l'émette (pas de retour visuel en arrière).
            withTimeoutOrNull(ORDER_SYNC_TIMEOUT_MS) { repository.sessions.first { list -> list.map { it.id } == ids } }
            if (dragOrder.value == ids) dragOrder.value = null
        }
    }

    /** « Monter » / « Descendre » (flèches ↑↓ de la version material-design) : [delta] = −1 ou +1. */
    fun moveBy(id: String, delta: Int) {
        val index = state.value.cards.indexOfFirst { it.session.id == id }
        if (index < 0) return
        viewModelScope.launch { repository.moveSession(id, index + delta) }
    }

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

private const val ORDER_SYNC_TIMEOUT_MS = 2_000L

/** Séances dans l'ordre des ids [order] ; celles qui n'y figurent pas (ajoutées entre-temps) à la fin. */
fun applyOrder(sessions: List<Session>, order: List<String>): List<Session> {
    val rank = order.withIndex().associate { it.value to it.index }
    return sessions.sortedBy { rank[it.id] ?: Int.MAX_VALUE }
}

/** `getExoById` : premier exercice portant l'id (intégrés avant perso). */
fun exerciseIndex(catalog: List<Exercise>): Map<String, Exercise> =
    LinkedHashMap<String, Exercise>().apply { catalog.forEach { putIfAbsent(it.id, it) } }
