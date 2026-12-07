package com.karelisio.kalisto.player

import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.player.engine.PlayerEngine
import com.karelisio.kalisto.player.engine.PlayerEvent
import com.karelisio.kalisto.player.engine.PlayerState
import com.karelisio.kalisto.player.engine.PlayerSteps
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Effets des événements du lecteur (sons, vibrations, voix) ; voir [PlayerFeedback]. */
interface PlayerEffects {
    fun onStart() {}
    fun onEvents(state: PlayerState, events: List<PlayerEvent>)
    fun onStop() {}
}

/**
 * Séance en cours, unique dans le processus : détient le [PlayerEngine] et publie son état
 * ([state], null hors séance). L'écran du lecteur et [PlayerService] (minuteur, notification,
 * wake lock) le pilotent ; les actions de la notification aussi ([PlayerActionReceiver]).
 *
 * À utiliser depuis le fil principal uniquement (le moteur n'est pas thread-safe).
 */
class SessionPlayer(private val clock: () -> Long) {

    private var engine: PlayerEngine? = null
    private val _state = MutableStateFlow<PlayerState?>(null)

    val state: StateFlow<PlayerState?> = _state.asStateFlow()

    var effects: PlayerEffects? = null

    /** Horloge monotone du moteur (ms). */
    fun now(): Long = clock()

    /** Démarre (ou remplace) la séance ; faux si elle n'a aucune série. */
    fun start(session: Session): Boolean {
        if (PlayerSteps.flatten(session).isEmpty()) return false
        val e = PlayerEngine(session, clock = clock)
        engine = e
        effects?.onStart()
        publish(e, e.begin())
        return true
    }

    fun tick() = act { it.tick() }
    fun togglePause() = act { it.togglePause() }
    fun pause() = act { it.pause() }
    fun resume() = act { it.resume() }
    fun skip() = act { it.skip() }
    fun completeSet() = act { it.completeSet() }
    fun askRepCount() = act { it.askRepCount() }
    fun cancelRepCount() = act { it.cancelRepCount() }
    fun confirmRepCount(count: Int) = act { it.confirmRepCount(count) }
    fun confirmSideSwitch() = act { it.confirmSideSwitch() }
    fun skipSideBreak() = act { it.skipSideBreak() }
    fun startResumeDelay() = act { it.startResumeDelay() }

    /** Conseils ouverts en pleine séance : vrai si le chrono tournait (à relancer en les fermant). */
    fun pauseForTips(): Boolean {
        val e = engine ?: return false
        val wasRunning = e.pauseForTips()
        _state.value = e.state
        return wasRunning
    }
    fun restart() = act { it.restart() }
    fun adjustRest(deltaSeconds: Int) = act { it.adjustRest(deltaSeconds) }

    fun millisToNextTick(): Long? = engine?.millisToNextTick()

    /** Abandon, ou bilan enregistré / ignoré : plus aucune séance en cours. */
    fun stop() {
        if (engine == null) return
        engine = null
        _state.value = null
        effects?.onStop()
    }

    private inline fun act(action: (PlayerEngine) -> List<PlayerEvent>) {
        val e = engine ?: return
        publish(e, action(e))
    }

    private fun publish(e: PlayerEngine, events: List<PlayerEvent>) {
        _state.value = e.state
        if (events.isNotEmpty()) effects?.onEvents(e.state, events)
    }
}
