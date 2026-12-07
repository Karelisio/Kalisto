package com.karelisio.kalisto.player

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.player.engine.PlayerEvent
import com.karelisio.kalisto.player.engine.PlayerPhase
import com.karelisio.kalisto.player.engine.PlayerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Séance en cours du processus : état publié, effets transmis, arrêt. */
class SessionPlayerTest {

    private var now = 0L
    private val session = Session("s", "S", exos = listOf(SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 2, 10, 30)))

    private class Recorder : PlayerEffects {
        val log = mutableListOf<String>()
        override fun onStart() { log += "start" }
        override fun onEvents(state: PlayerState, events: List<PlayerEvent>) { log += events.joinToString { it.toString() } }
        override fun onStop() { log += "stop" }
    }

    @Test
    fun `demarrage, commandes, arret`() {
        val effects = Recorder()
        val player = SessionPlayer { now }.also { it.effects = effects }
        assertNull(player.state.value)
        assertTrue(player.start(session))
        assertEquals(PlayerPhase.WORK, player.state.value!!.phase)
        player.completeSet()
        assertEquals(PlayerPhase.REST, player.state.value!!.phase)
        player.togglePause()
        assertFalse(player.state.value!!.running)
        player.togglePause()
        now += 30_000
        player.tick()
        assertEquals(1, player.state.value!!.stepIndex)
        player.stop()
        assertNull(player.state.value)
        assertNull(player.millisToNextTick())
        player.skip() // sans effet hors séance
        assertEquals(
            listOf("start", "ExerciseStarted(exoIndex=0, name=Pompes)", "SetCompleted, RestStarted(seconds=30)", "CountdownEnded, LastSet", "stop"),
            effects.log,
        )
    }

    @Test
    fun `seance sans serie refusee`() {
        val player = SessionPlayer { now }
        assertFalse(player.start(Session("vide", "Vide", exos = emptyList())))
        assertNull(player.state.value)
    }
}
