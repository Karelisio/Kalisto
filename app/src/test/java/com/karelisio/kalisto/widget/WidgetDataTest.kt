package com.karelisio.kalisto.widget

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.SessionMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class WidgetDataTest {

    private val paris = ZoneId.of("Europe/Paris")
    private val now = ZonedDateTime.of(2026, 12, 7, 9, 0, 0, 0, paris)
    private val pushup = SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 3, 12, 60)
    private val plank = SessionExo("plank", "Gainage", "🧱", ExoType.TIME, 2, 30, 45)
    private val a = Session("a", "Haut du corps", exos = listOf(plank, pushup))
    private val b = Session("b", "Jambes", exos = listOf(pushup))

    private fun log(name: String, iso: String) = Log("log_1", name, iso, emptyList())

    @Test
    fun `sans donnees`() {
        assertEquals(WidgetData(0, false, null), WidgetData.compute(emptyList(), emptyList(), now))
    }

    @Test
    fun `premiere seance proposee sans historique`() {
        val data = WidgetData.compute(listOf(a, b), emptyList(), now)
        assertEquals(0, data.streak)
        assertEquals(WidgetSession("a", "Haut du corps", "🧱", 2, SessionMath.estimatedMinutes(a)), data.next)
    }

    @Test
    fun `serie en cours et seance suivante comme le rappel`() {
        val logs = listOf(
            log("Jambes", "2026-12-04T18:00:00.000Z"),
            log("Jambes", "2026-12-05T18:00:00.000Z"),
            log("Haut du corps", "2026-12-06T18:00:00.000Z"),
        )
        val data = WidgetData.compute(listOf(a, b), logs, now)
        assertEquals(3, data.streak)
        assertFalse(data.activeToday)
        assertEquals("b", data.next?.id)
    }

    @Test
    fun `seance du jour comptee dans le fuseau local`() {
        // 23 h 30 UTC le 6 = 0 h 30 le 7 à Paris.
        val data = WidgetData.compute(listOf(b), listOf(log("Jambes", "2026-12-06T23:30:00.000Z")), now)
        assertEquals(1, data.streak)
        assertTrue(data.activeToday)
    }

    @Test
    fun `serie cassee avant hier et dates illisibles ignorees`() {
        val logs = listOf(log("Jambes", "2026-12-04T18:00:00.000Z"), log("Jambes", "pas une date"))
        assertEquals(0, WidgetData.compute(listOf(b), logs, now).streak)
    }

    @Test
    fun `icone par defaut`() {
        val empty = Session("e", "Vide", exos = emptyList())
        val data = WidgetData.compute(listOf(empty), emptyList(), now)
        assertEquals(WidgetData.DEFAULT_ICON, data.next?.icon)
        assertEquals(0, data.next?.exercises)
    }

    @Test
    fun `disposition selon la taille`() {
        assertEquals(WidgetLayout.SMALL, WidgetLayout.of(110f, 110f))
        assertEquals(WidgetLayout.SMALL, WidgetLayout.of(170f, 60f))
        assertEquals(WidgetLayout.MEDIUM, WidgetLayout.of(250f, 110f))
        assertEquals(WidgetLayout.LARGE, WidgetLayout.of(250f, 200f))
        assertEquals(WidgetLayout.SMALL, WidgetLayout.of(120f, 250f))
    }
}
