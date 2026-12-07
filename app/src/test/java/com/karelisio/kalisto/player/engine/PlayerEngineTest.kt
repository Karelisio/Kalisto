package com.karelisio.kalisto.player.engine

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.player.engine.PlayerEvent.CountdownBeep
import com.karelisio.kalisto.player.engine.PlayerEvent.CountdownEnded
import com.karelisio.kalisto.player.engine.PlayerEvent.ExerciseStarted
import com.karelisio.kalisto.player.engine.PlayerEvent.LastSet
import com.karelisio.kalisto.player.engine.PlayerEvent.RestStarted
import com.karelisio.kalisto.player.engine.PlayerEvent.SessionFinished
import com.karelisio.kalisto.player.engine.PlayerEvent.SetCompleted
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Comportement du moteur : étapes, décomptes sans dérive, actions et événements. */
class PlayerEngineTest {

    private var now = 1_000_000L
    private fun engine(vararg exos: SessionExo) = PlayerEngine(Session("s", "Test", exos = exos.toList())) { now }

    private fun reps(name: String = "Pompes", sets: Int = 2, value: Int = 10, rest: Int = 30) =
        SessionExo("pushup", name, "💪", ExoType.REPS, sets, value, rest)

    private fun timed(name: String = "Gainage", sets: Int = 2, value: Int = 20, rest: Int = 15) =
        SessionExo("plank", name, "🧘", ExoType.TIME, sets, value, rest)

    /** Avance l'horloge seconde par seconde (comme le service) en cumulant les événements. */
    private fun PlayerEngine.runFor(ms: Long): List<PlayerEvent> {
        val events = mutableListOf<PlayerEvent>()
        val end = now + ms
        while (true) {
            val wait = millisToNextTick() ?: break
            if (now + wait > end) break
            now += wait
            events += tick()
        }
        now = end
        events += tick()
        return events
    }

    @Test
    fun `etapes - une par serie, exercice apres exercice`() {
        val steps = PlayerSteps.flatten(Session("s", "S", exos = listOf(reps(sets = 2), timed(sets = 3))))
        assertEquals(listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1, 1 to 2), steps.map { it.exoIndex to it.setIndex })
        assertTrue(steps[1].isLastSet)
        assertTrue(steps[2].isFirstSet)
    }

    @Test
    fun `seance vide refusee`() {
        assertThrows(IllegalArgumentException::class.java) { engine() }
    }

    @Test
    fun `debut - nom du premier exercice, minuteur en attente si chronometre`() {
        val e = engine(timed())
        assertEquals(listOf(ExerciseStarted(0, "Gainage")), e.begin())
        val cd = e.state.countdown!!
        assertFalse(cd.running)
        assertTrue(e.state.notStarted)
        assertEquals(20, cd.secondsAt(now))
        now += 60_000
        assertEquals("le minuteur n'avance pas avant Démarrer", 20, e.state.countdown!!.secondsAt(now))
        assertEquals(emptyList<PlayerEvent>(), e.tick())
    }

    @Test
    fun `serie a repetitions - attente de Serie faite puis repos du meme exercice`() {
        val e = engine(reps(sets = 2, rest = 30))
        e.begin()
        assertTrue(e.state.awaitsSetDone)
        assertNull(e.state.countdown)
        assertEquals(listOf(SetCompleted, RestStarted(30)), e.completeSet())
        assertEquals(PlayerPhase.REST, e.state.phase)
        assertEquals(30, e.state.countdown!!.secondsAt(now))
        assertTrue(e.state.running)
    }

    @Test
    fun `Serie faite ignoree hors serie a repetitions`() {
        val e = engine(timed())
        e.begin()
        assertEquals(emptyList<PlayerEvent>(), e.completeSet())
        assertEquals(0, e.state.stepIndex)
    }

    @Test
    fun `bips 3-2-1 puis fin de decompte, une seule fois chacun`() {
        val e = engine(reps(sets = 2, rest = 10))
        e.begin()
        e.completeSet()
        val events = e.runFor(10_000)
        assertEquals(listOf(CountdownBeep(3), CountdownBeep(2), CountdownBeep(1), CountdownEnded, LastSet), events)
        assertEquals(PlayerPhase.WORK, e.state.phase)
        assertEquals(1, e.state.stepIndex)
    }

    @Test
    fun `decompte de 3 s ou moins - pas de bip sur la seconde de depart (comme la PWA)`() {
        val e = engine(reps(sets = 2, rest = 3))
        e.begin()
        e.completeSet()
        assertEquals(listOf(CountdownBeep(2), CountdownBeep(1), CountdownEnded, LastSet), e.runFor(3_000))
    }

    @Test
    fun `repos nul - fini au tick suivant avec signal de fin`() {
        val e = engine(reps(sets = 2, rest = 0))
        e.begin()
        assertEquals(listOf(SetCompleted, RestStarted(0)), e.completeSet())
        assertEquals(0L, e.millisToNextTick())
        assertEquals(listOf(CountdownEnded, LastSet), e.tick())
    }

    @Test
    fun `pause et reprise - aucune derive, meme apres plusieurs pauses`() {
        val e = engine(timed(value = 30))
        e.begin()
        e.resume()
        val start = now
        repeat(5) {
            now += 2_345
            e.pause()
            assertFalse(e.state.running)
            now += 60_000 // temps passé en pause : ne compte pas
            e.resume()
        }
        val cd = e.state.countdown!!
        // 5 × 2,345 s écoulées en marche : il reste exactement 30 - 11,725 s.
        assertEquals(30_000L - 5 * 2_345, cd.remainingAt(now))
        // La fin tombe pile 30 s de marche après le départ.
        val events = e.runFor(30_000L - 5 * 2_345)
        assertTrue(events.contains(CountdownEnded))
        assertEquals(start + 5 * 60_000 + 30_000, now)
        assertEquals(PlayerPhase.REST, e.state.phase)
    }

    @Test
    fun `pause sur un decompte deja echu - il se termine`() {
        val e = engine(timed(value = 5))
        e.begin()
        e.resume()
        now += 5_000
        assertEquals(listOf(CountdownEnded, RestStarted(15)), e.pause())
    }

    @Test
    fun `passer - travail vers repos, repos vers serie suivante, derniere serie vers fin, sans bip`() {
        val e = engine(reps(sets = 2, rest = 30), timed(name = "Planche", sets = 1))
        assertEquals(listOf(ExerciseStarted(0, "Pompes")), e.begin())
        assertEquals(listOf(RestStarted(30)), e.skip())
        assertEquals(listOf(LastSet), e.skip())
        assertEquals("repos entre exercices = repos de l'exercice qui finit", listOf(RestStarted(30)), e.skip())
        assertEquals("exercice à une série : pas de « dernière série »", listOf(ExerciseStarted(1, "Planche")), e.skip())
        assertTrue("minuteur lancé d'office après le premier", e.state.running)
        assertEquals("pas de repos après la toute dernière série", listOf(SessionFinished), e.skip())
        assertTrue(e.state.isFinished)
        assertEquals(emptyList<PlayerEvent>(), e.skip())
    }

    @Test
    fun `repos plus ou moins 15 s - arrondi a la seconde, plancher de 5 s, pause conservee`() {
        val e = engine(reps(sets = 2, rest = 45))
        e.begin()
        e.completeSet()
        now += 1_300 // reste 43,7 s → 44
        e.adjustRest(-15)
        assertEquals(29_000L, e.state.countdown!!.remainingAt(now))
        e.adjustRest(-15)
        e.adjustRest(-15)
        assertEquals(5, e.state.countdown!!.secondsAt(now))
        e.adjustRest(+15)
        assertEquals(20, e.state.countdown!!.secondsAt(now))
        assertEquals("l'anneau s'élargit au besoin", 45_000L, e.state.countdown!!.totalMs)
        e.pause()
        e.adjustRest(+15)
        assertFalse(e.state.running)
        assertEquals(35_000L, e.state.countdown!!.remainingAt(now + 99_000))
        e.adjustRest(+15)
        assertEquals(50_000L, e.state.countdown!!.totalMs)
    }

    @Test
    fun `repos plus ou moins sans effet pendant le travail`() {
        val e = engine(timed())
        e.begin()
        e.resume()
        val before = e.state
        e.adjustRest(15)
        assertEquals(before, e.state)
    }

    @Test
    fun `reglage du repos - les bips 3-2-1 sonnent de nouveau`() {
        val e = engine(reps(sets = 2, rest = 10))
        e.begin()
        e.completeSet()
        assertEquals(listOf(CountdownBeep(3), CountdownBeep(2)), e.runFor(8_000))
        e.adjustRest(15) // 2 s + 15 → 17 s
        assertEquals(listOf(CountdownBeep(3), CountdownBeep(2), CountdownBeep(1), CountdownEnded, LastSet), e.runFor(17_000))
    }

    @Test
    fun `recommencer - relance le minuteur du travail ou du repos d origine`() {
        val e = engine(timed(value = 20, rest = 15))
        e.begin()
        e.resume()
        now += 7_000
        e.restart()
        assertEquals(20_000L, e.state.countdown!!.remainingAt(now))
        e.skip()
        e.adjustRest(30)
        now += 4_000
        e.restart()
        assertEquals(15_000L, e.state.countdown!!.remainingAt(now))
        assertTrue(e.state.running)
    }

    @Test
    fun `derniere serie annoncee, fin de seance et duree totale`() {
        val e = engine(reps(sets = 3, rest = 5))
        val start = now
        e.begin()
        assertEquals(listOf(SetCompleted, RestStarted(5)), e.completeSet())
        assertEquals(listOf(CountdownBeep(3), CountdownBeep(2), CountdownBeep(1), CountdownEnded), e.runFor(5_000))
        assertEquals(1, e.state.stepIndex)
        e.completeSet()
        val toLast = e.runFor(5_000)
        assertEquals(LastSet, toLast.last())
        now += 20_000
        assertEquals("pas de repos après la dernière série", listOf(SetCompleted, SessionFinished), e.completeSet())
        assertTrue(e.state.isFinished)
        assertNull(e.state.countdown)
        assertEquals(now - start, e.state.elapsedMs)
    }

    @Test
    fun `fin du dernier decompte - fin d etape puis seance terminee`() {
        val e = engine(timed(sets = 1, value = 4))
        e.begin()
        e.resume()
        assertEquals(listOf(CountdownBeep(3), CountdownBeep(2), CountdownBeep(1), CountdownEnded, SessionFinished), e.runFor(4_000))
    }

    @Test
    fun `prochain tick cale sur le changement de seconde`() {
        val e = engine(timed(value = 10))
        e.begin()
        assertNull("pas de tick avant Démarrer", e.millisToNextTick())
        e.resume()
        assertEquals(1_000L, e.millisToNextTick())
        now += 250
        assertEquals(750L, e.millisToNextTick())
        e.pause()
        assertNull(e.millisToNextTick())
    }

    @Test
    fun `affichage - secondes arrondies au-dessus et format mm-ss`() {
        assertEquals(3, Countdown.ceilSeconds(2_001))
        assertEquals(2, Countdown.ceilSeconds(2_000))
        assertEquals(0, Countdown.ceilSeconds(-5))
        assertEquals("00:45", PlayerEngine.formatTime(45))
        assertEquals("01:30", PlayerEngine.formatTime(90))
        assertEquals("61:01", PlayerEngine.formatTime(3_661))
    }

    @Test
    fun `anneau - part restante continue entre deux secondes`() {
        val e = engine(timed(value = 10))
        e.begin()
        e.resume()
        now += 2_500
        assertEquals(0.75f, e.state.countdown!!.fractionAt(now), 0.0001f)
    }
}
