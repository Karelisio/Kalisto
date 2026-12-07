package com.karelisio.kalisto.domain.progression

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionTest {

    private val pompes = SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 3, 12, 60)
    private val gainage = SessionExo("plank", "Gainage", "🧱", ExoType.TIME, 3, 30, 30)
    private val session = Session("s1", "Full Body", exos = listOf(pompes, gainage))

    private fun logExo(e: SessionExo, completed: Boolean) =
        LogExo(e.name, e.icon, e.type, e.sets, e.value, completed, if (completed) e.sets else 1, e.value)

    private fun log(date: String, vararg exos: LogExo, name: String = "Full Body") = Log("log_$date", name, date, exos.toList())

    @Test
    fun `reussi deux fois de suite propose plus 1 rep et plus 5 s`() {
        val logs = listOf(log("2026-12-05T08:00:00.000Z", logExo(pompes, true), logExo(gainage, true)))
        val s = Progression.suggest(session, listOf(true, true), logs)
        assertEquals(2, s.size)
        assertEquals(ProgressionSuggestion(0, pompes, 13), s[0])
        assertEquals(1, s[0].delta)
        assertEquals(ProgressionSuggestion(1, gainage, 35), s[1])
        assertEquals(5, s[1].delta)
    }

    @Test
    fun `pas deux fois de suite`() {
        // Raté la fois précédente (plus ancienne réussie : seule la dernière compte).
        val logs = listOf(
            log("2026-12-01T08:00:00.000Z", logExo(pompes, true), logExo(gainage, true)),
            log("2026-12-05T08:00:00.000Z", logExo(pompes, false), logExo(gainage, true)),
        )
        val s = Progression.suggest(session, listOf(true, false), logs)
        assertTrue(s.isEmpty()) // pompes ratées avant, gainage raté maintenant
        // Première fois : rien à comparer.
        assertTrue(Progression.suggest(session, listOf(true, true), emptyList()).isEmpty())
    }

    @Test
    fun `autre seance ne compte pas`() {
        val logs = listOf(log("2026-12-05T08:00:00.000Z", logExo(pompes, true), name = "Haut du corps"))
        assertTrue(Progression.suggest(session, listOf(true, true), logs).isEmpty())
    }

    @Test
    fun `fois precedente = date la plus recente, pas l'ordre de la liste`() {
        val logs = listOf(
            log("2026-12-05T08:00:00.000Z", logExo(pompes, true)),
            log("2026-11-01T08:00:00.000Z", logExo(pompes, false)), // importée après, mais plus ancienne
        )
        assertEquals(listOf(0), Progression.suggest(session, listOf(true, false), logs).map { it.exoIndex })
        assertEquals("log_2026-12-05T08:00:00.000Z", Progression.previousLog("full body", logs)?.id)
        assertNull(Progression.previousLog("Autre", logs))
    }

    @Test
    fun `exercice en double retrouve par occurrence`() {
        val pompes2 = pompes.copy(value = 8)
        val twice = session.copy(exos = listOf(pompes, pompes2))
        val logs = listOf(log("2026-12-05T08:00:00.000Z", logExo(pompes, true), logExo(pompes2, false)))
        assertEquals(listOf(0), Progression.suggest(twice, listOf(true, true), logs).map { it.exoIndex })
    }

    @Test
    fun `bornes 1 a 9999`() {
        val max = pompes.copy(value = 9999)
        val near = gainage.copy(value = 9997)
        val s = session.copy(exos = listOf(max, near))
        val logs = listOf(log("2026-12-05T08:00:00.000Z", logExo(max, true), logExo(near, true)))
        val suggestions = Progression.suggest(s, listOf(true, true), logs)
        assertEquals(listOf(ProgressionSuggestion(1, near, 9999)), suggestions)
        assertEquals(9999, Progression.clamp(10_004))
        assertEquals(1, Progression.clamp(0))
    }

    @Test
    fun `type change entre les deux fois`() {
        val logs = listOf(log("2026-12-05T08:00:00.000Z", logExo(pompes.copy(type = ExoType.TIME), true)))
        assertTrue(Progression.suggest(session, listOf(true, true), logs).isEmpty())
    }
}
