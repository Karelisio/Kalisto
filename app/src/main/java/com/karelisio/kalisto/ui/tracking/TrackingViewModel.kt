package com.karelisio.kalisto.ui.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.ZoneId

data class TrackingUiState(
    val loading: Boolean = true,
    val total: Int = 0,
    val groups: List<LogMonthGroup> = emptyList(),
)

/** Onglet Suivi : historique groupé par mois, suppression annulable, « Tout supprimer ». */
class TrackingViewModel(
    private val repository: KalistoRepository,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) : ViewModel() {

    val state: StateFlow<TrackingUiState> = repository.logs
        .map { logs -> TrackingUiState(loading = false, total = logs.size, groups = LogHistory.group(logs, zone())) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrackingUiState())

    private val deletions = Channel<KalistoRepository.Removed<Log>>(Channel.BUFFERED)
    private val clears = Channel<List<Log>>(Channel.BUFFERED)

    /** Entrées supprimées, à proposer d'annuler. */
    val deleted: Flow<KalistoRepository.Removed<Log>> = deletions.receiveAsFlow()

    /** Historique vidé (ancien contenu), à proposer d'annuler. */
    val cleared: Flow<List<Log>> = clears.receiveAsFlow()

    fun delete(entry: LogEntryUi) {
        viewModelScope.launch { repository.deleteLog(entry.index, entry.log)?.let { deletions.send(it) } }
    }

    fun undoDelete(removed: KalistoRepository.Removed<Log>) {
        viewModelScope.launch { repository.restoreLog(removed.item, removed.index) }
    }

    fun clearAll() {
        viewModelScope.launch {
            val previous = repository.clearLogs()
            if (previous.isNotEmpty()) clears.send(previous)
        }
    }

    fun undoClear(previous: List<Log>) {
        viewModelScope.launch { repository.restoreLogs(previous) }
    }
}
