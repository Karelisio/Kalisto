package com.karelisio.kalisto.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.stats.Stats
import com.karelisio.kalisto.domain.stats.StatsSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import java.time.ZonedDateTime

/** Onglet Stats : null tant que les données ne sont pas chargées. */
class StatsViewModel(
    repository: KalistoRepository,
    private val now: () -> ZonedDateTime = ZonedDateTime::now,
) : ViewModel() {

    val stats: StateFlow<StatsSnapshot?> =
        combine(repository.logs, repository.sessions, repository.customExos) { logs, sessions, custom ->
            Stats.compute(logs, sessions, repository.library.catalog(custom), now())
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
