package com.karelisio.kalisto.player.engine

import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.flex.Flex
import com.karelisio.kalisto.domain.flex.Mulberry32
import com.karelisio.kalisto.exchange.TestSupport
import com.karelisio.kalisto.player.engine.PlayerEvent.CountdownBeep
import com.karelisio.kalisto.player.engine.PlayerEvent.CountdownEnded
import com.karelisio.kalisto.player.engine.PlayerEvent.ExerciseStarted
import com.karelisio.kalisto.player.engine.PlayerEvent.FlexStarted
import com.karelisio.kalisto.player.engine.PlayerEvent.LastSet
import com.karelisio.kalisto.player.engine.PlayerEvent.RestStarted
import com.karelisio.kalisto.player.engine.PlayerEvent.ResumeBeep
import com.karelisio.kalisto.player.engine.PlayerEvent.SessionFinished
import com.karelisio.kalisto.player.engine.PlayerEvent.SetCompleted
import com.karelisio.kalisto.player.engine.PlayerEvent.SideBreakBeep
import com.karelisio.kalisto.player.engine.PlayerEvent.SideBreakEnded
import com.karelisio.kalisto.player.engine.PlayerEvent.SideSwitch
import com.karelisio.kalisto.player.review.ReviewAnswer
import com.karelisio.kalisto.player.review.SessionReview
import com.karelisio.kalisto.ui.sessions.exerciseIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * Lecteur de la version material-design : pause « Changez de côté » (durée et répétitions),
 * « Rep max », étapes d'échauffement / étirement hors bilan, reprise différée après les conseils.
 */
class PlayerEngineMdTest {

    private var now = 5_000_000L
    private fun engine(vararg exos: SessionExo) = PlayerEngine(Session("s", "Test", exos = exos.toList())) { now }

    private fun timedSides(value: Int = 30, sets: Int = 1, rest: Int = 20) =
        SessionExo("side_plank", "Gainage latéral", "🧘", ExoType.TIME, sets, value, rest, sides = true)

    private fun repsSides(value: Int = 12, sets: Int = 2, rest: Int = 30) =
        SessionExo("hip_abduction", "Abduction", "🦵", ExoType.REPS, sets, value, rest, sides = true)

    private fun reps(value: Int = 10, sets: Int = 2, rest: Int = 30) = SessionExo("pushup", "Pompes", "💪", ExoType.REPS, sets, value, rest)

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

    // ---------- Côtés : exercice chronométré ----------

    @Test
    fun `duree sides - pause de 5 s a mi-temps, bips, puis reprise de la 2e moitie`() {
        val e = engine(timedSides(value = 30), reps(sets = 1))
        e.begin()
        e.resume()
        // 15 s : la seconde affichée passe à 15 = floor(30 / 2) → pause de côté.
        val first = e.runFor(15_000)
        assertEquals(listOf(SideSwitch), first)
        val brk = e.state.sideBreak!!
        assertEquals(15_000L, brk.work.remainingMs)
        assertTrue(e.state.sideSwitchDone)
        assertEquals(PlayerEngine.SIDE_SWITCH_SEC, e.state.countdown!!.secondsAt(now))
        assertTrue(e.state.running)
        // 5 s de pause : bips à 2 et 1, puis reprise (son 1000 Hz).
        assertEquals(listOf(SideBreakBeep(2), SideBreakBeep(1), SideBreakEnded), e.runFor(5_000))
        assertNull(e.state.sideBreak)
        assertEquals(15, e.state.countdown!!.secondsAt(now))
        // 2e moitié : plus de pause, bips 3-2-1 et fin → repos.
        assertEquals(listOf(CountdownBeep(3), CountdownBeep(2), CountdownBeep(1), CountdownEnded, RestStarted(20)), e.runFor(15_000))
        assertEquals(PlayerPhase.REST, e.state.phase)
    }

    @Test
    fun `duree sides - Reprendre passe la pause, en pause elle reste en pause`() {
        val e = engine(timedSides(value = 20), reps(sets = 1))
        e.begin()
        e.resume()
        e.runFor(10_000)
        assertTrue(e.state.sideBreak != null)
        now += 1_500
        e.pause()
        assertFalse(e.state.running)
        assertEquals(3_500L, e.state.countdown!!.remainingMs)
        e.resume()
        now += 500
        // « Reprendre » : travail relancé tout de suite avec la 2e moitié intacte.
        assertEquals(emptyList<PlayerEvent>(), e.skip())
        assertNull(e.state.sideBreak)
        assertEquals(10_000L, e.state.countdown!!.remainingAt(now))
        assertTrue(e.state.running)
        // Passer la pause en pause : le travail reste en pause.
        val p = engine(timedSides(value = 20), reps(sets = 1))
        p.begin()
        p.resume()
        p.runFor(10_000)
        p.pause()
        p.skipSideBreak()
        assertFalse(p.state.running)
        assertEquals(10_000L, p.state.countdown!!.remainingMs)
    }

    @Test
    fun `duree sides - Recommencer annule la pause et la rearme`() {
        val e = engine(timedSides(value = 10), reps(sets = 1))
        e.begin()
        e.resume()
        e.runFor(5_000)
        assertTrue(e.state.sideSwitchDone)
        e.restart()
        assertNull(e.state.sideBreak)
        assertFalse(e.state.sideSwitchDone)
        assertEquals(listOf(SideSwitch), e.runFor(5_000))
    }

    @Test
    fun `duree sans sides ou trop courte - aucune pause`() {
        val plain = engine(timedSides(value = 30).copy(sides = null), reps(sets = 1))
        plain.begin()
        plain.resume()
        assertFalse(plain.runFor(30_000).contains(SideSwitch))
        val tiny = engine(timedSides(value = 1), reps(sets = 1))
        tiny.begin()
        tiny.resume()
        assertFalse(tiny.runFor(1_000).contains(SideSwitch))
    }

    // ---------- Côtés : répétitions ----------

    @Test
    fun `reps sides - Serie faite sur le 1er cote demande Changez de cote, puis 2e cote`() {
        val e = engine(repsSides(sets = 2))
        e.begin()
        assertEquals(1, e.state.sideHalf)
        assertEquals(listOf(SideSwitch), e.completeSet())
        assertTrue(e.state.awaitingSideSwitch)
        assertFalse(e.state.awaitsSetDone)
        assertEquals(emptyList<PlayerEvent>(), e.completeSet()) // action périmée
        e.confirmSideSwitch()
        assertEquals(2, e.state.sideHalf)
        assertTrue(e.state.awaitsSetDone)
        assertEquals(listOf(SetCompleted, RestStarted(30)), e.completeSet())
        // Série suivante : on repart du 1er côté.
        e.skip()
        assertEquals(1, e.state.sideHalf)
        assertFalse(e.state.awaitingSideSwitch)
    }

    @Test
    fun `reps sides - Passer depuis la notification pendant le changement de cote passe la serie`() {
        val e = engine(repsSides(sets = 2))
        e.begin()
        e.completeSet()
        assertEquals(listOf(RestStarted(30)), e.skip())
    }

    // ---------- Rep max ----------

    @Test
    fun `Rep max - ecrit la serie dans le bilan, detaille, puis repos sans bip`() {
        val e = engine(reps(value = 10, sets = 3))
        e.begin()
        e.askRepCount()
        assertTrue(e.state.enteringRepCount)
        assertFalse(e.state.awaitsSetDone)
        e.cancelRepCount()
        assertTrue(e.state.awaitsSetDone)
        e.askRepCount()
        assertEquals(listOf(RestStarted(30)), e.confirmRepCount(7))
        assertEquals(ReviewAnswer(true, listOf("7", "10", "10")), e.state.answers[0])
        assertFalse(e.state.enteringRepCount)
        // Valider sans saisie en cours : sans effet.
        assertEquals(emptyList<PlayerEvent>(), e.confirmRepCount(3))
    }

    @Test
    fun `Rep max sur le 1er cote - changement de cote ensuite`() {
        val e = engine(repsSides(value = 12, sets = 1), reps(sets = 1))
        e.begin()
        e.askRepCount()
        assertEquals(listOf(SideSwitch), e.confirmRepCount(9))
        assertTrue(e.state.awaitingSideSwitch)
        assertEquals(listOf("9"), e.state.answers[0].reps)
    }

    @Test
    fun `Rep max puis bilan - enregistre au format material-design`() {
        val e = engine(reps(value = 10, sets = 2, rest = 5))
        e.begin()
        e.askRepCount()
        e.confirmRepCount(4)
        e.skip()
        e.completeSet()
        assertTrue(e.state.isFinished)
        val log = SessionReview.buildLog(e.state.session, e.state.answers, Instant.parse("2026-12-07T10:00:00Z"))
        assertEquals(listOf(4, 10), log.exercises.single().reps)
        assertFalse(log.exercises.single().completed)
    }

    // ---------- Échauffement / étirements ----------

    @Test
    fun `echauffement - annonce du bloc, etapes meta exclues du bilan et du log`() {
        val lib = TestSupport.library
        val byId = exerciseIndex(lib.lookup(emptyList()))
        val base = lib.defaultSessions.first { it.id == "s_full" }
        val played = Flex.withFlex(base, lib.flexCatalog, Settings(), Equipment(), byId::get, Mulberry32(7))
        val warm = played.exos.takeWhile { it.meta == FlexKind.WARMUP }
        val cool = played.exos.takeLastWhile { it.meta == FlexKind.STRETCH }
        assertEquals(5, warm.size) // court : 1 élévation + 4 mobilité / activation
        assertEquals(4, cool.size)
        val e = PlayerEngine(played) { now }
        assertEquals(listOf(FlexStarted(FlexKind.WARMUP), ExerciseStarted(0, warm[0].name)), e.begin())
        assertEquals(FlexKind.WARMUP, e.state.flexKind)
        assertTrue(e.state.notStarted)
        // Deuxième mouvement : pas de nouvelle annonce de bloc.
        e.skip()
        assertEquals(listOf(ExerciseStarted(1, warm[1].name)), e.skip().filterNot { it is CountdownEnded })
        // Fin de l'échauffement → séance (sans annonce de bloc) puis étirements annoncés.
        val events = mutableListOf<PlayerEvent>()
        while (!e.state.isFinished) {
            events += if (e.state.awaitsSetDone) e.completeSet() else e.skip()
        }
        assertEquals(1, events.count { it == FlexStarted(FlexKind.STRETCH) })
        assertEquals(0, events.count { it == FlexStarted(FlexKind.WARMUP) })
        assertEquals(SessionFinished, events.last())
        assertEquals(played.exos.size, e.state.answers.size)
        val log = SessionReview.buildLog(e.state.session, e.state.answers, Instant.parse("2026-12-07T10:00:00Z"))
        assertEquals(base.exos.map { it.name }, log.exercises.map { it.name })
        assertEquals(base.exos.sumOf { it.sets }, SessionReview.setsDone(e.state.session, e.state.answers))
        val (main, answers) = SessionReview.withoutFlex(e.state.session, e.state.answers)
        assertEquals(base.exos, main.exos)
        assertEquals(base.exos.size, answers.size)
    }

    @Test
    fun `sans echauffement ni sides - aucune etape ni evenement material-design`() {
        TestSupport.library.defaultSessions.forEach { s ->
            val played = Flex.withFlex(s, TestSupport.library.flexCatalog, Settings(warmup = false), Equipment(), { null }, Mulberry32(1))
            val e = PlayerEngine(played) { now }
            val events = e.begin().toMutableList()
            while (!e.state.isFinished) {
                events += when {
                    e.state.awaitsSetDone -> e.completeSet()
                    !e.state.running -> e.resume()
                    else -> {
                        now += e.millisToNextTick()!!
                        e.tick()
                    }
                }
            }
            assertEquals(PlayerSteps.flatten(s), e.state.steps)
            assertTrue(events.none { it is FlexStarted || it == SideSwitch || it is SideBreakBeep || it == SideBreakEnded || it is ResumeBeep })
        }
    }

    // ---------- Conseils : pause puis reprise après 3 s ----------

    @Test
    fun `conseils - pause pendant la lecture, reprise apres 3 s avec bips`() {
        val e = engine(reps(sets = 2, rest = 30))
        e.begin()
        e.completeSet()
        now += 4_000
        assertTrue(e.pauseForTips())
        assertFalse(e.state.running)
        val left = e.state.countdown!!.remainingMs
        now += 60_000 // lecture des conseils
        e.startResumeDelay()
        assertEquals(PlayerEngine.RESUME_DELAY_SEC, e.state.resumeDelay!!.secondsAt(now))
        assertEquals(listOf(ResumeBeep(2), ResumeBeep(1)), e.runFor(2_999))
        assertFalse(e.state.running)
        e.runFor(1)
        assertNull(e.state.resumeDelay)
        assertTrue(e.state.running)
        assertEquals(left, e.state.countdown!!.remainingAt(now))
    }

    @Test
    fun `conseils - chrono arrete, rien a relancer, puis Reprendre maintenant`() {
        val e = engine(reps(sets = 2, rest = 30))
        e.begin()
        assertFalse(e.pauseForTips()) // série à répétitions : pas de chrono
        e.completeSet()
        assertTrue(e.pauseForTips())
        e.startResumeDelay()
        // Conseils rouverts pendant le décompte : il repartira à la fermeture.
        assertTrue(e.pauseForTips())
        assertNull(e.state.resumeDelay)
        e.startResumeDelay()
        e.resume() // « Reprendre maintenant »
        assertNull(e.state.resumeDelay)
        assertTrue(e.state.running)
        assertEquals(listOf(LastSet), e.runFor(30_000).filterNot { it is CountdownBeep || it == CountdownEnded })
    }
}
