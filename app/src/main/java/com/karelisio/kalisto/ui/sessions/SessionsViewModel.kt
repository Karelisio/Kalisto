package com.karelisio.kalisto.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionMath
import com.karelisio.kalisto.ui.transfer.ImportUndoActions
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Carte de séance prête à afficher (calculs de `renderHome`). */
data class SessionCardUi(
    val session: Session,
    val totalSets: Int,
    val minutes: Int,
    val muscles: List<String>,
)

data class SessionsUiState(
    val loading: Boolean = true,
    val cards: List<SessionCardUi> = emptyList(),
)

class SessionsViewModel(private val repository: KalistoRepository) : ViewModel() {

    val state: StateFlow<SessionsUiState> = combine(repository.sessions, repository.customExos) { sessions, custom ->
        val byId = exerciseIndex(repository.library.catalog(custom))
        SessionsUiState(
            loading = false,
            cards = sessions.map { s ->
                SessionCardUi(s, SessionMath.totalSets(s), SessionMath.estimatedMinutes(s), SessionMath.muscles(s, byId::get))
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionsUiState())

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
