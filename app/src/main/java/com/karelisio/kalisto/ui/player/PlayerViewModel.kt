package com.karelisio.kalisto.ui.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.ui.navigation.PlayerRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Lecteur provisoire (jalon 4) : expose seulement la séance à jouer. */
class PlayerViewModel(repository: KalistoRepository, savedState: SavedStateHandle) : ViewModel() {

    val sessionId: String = savedState.toRoute<PlayerRoute>().sessionId

    val session: StateFlow<Session?> = repository.sessions
        .map { list -> list.firstOrNull { it.id == sessionId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
