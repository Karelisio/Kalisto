package com.karelisio.kalisto.reminders

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

class ReminderScheduleTest {

    private val paris = ZoneId.of("Europe/Paris")
    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0) = ZonedDateTime.of(y, m, d, h, min, 0, 0, paris)
    private val mwf = ReminderSettings(enabled = true, days = setOf(MONDAY, WEDNESDAY, FRIDAY), hour = 18, minute = 30)

    @Test
    fun `jour choisi, heure pas encore passee aujourd'hui`() {
        // Lundi 7 décembre 2026, 10:00 → aujourd'hui 18:30.
        assertEquals(at(2026, 12, 7, 18, 30), ReminderSchedule.next(mwf, at(2026, 12, 7, 10)))
    }

    @Test
    fun `heure passee aujourd'hui, prochain jour choisi`() {
        assertEquals(at(2026, 12, 9, 18, 30), ReminderSchedule.next(mwf, at(2026, 12, 7, 18, 30))) // pile : strictement après
        assertEquals(at(2026, 12, 9, 18, 30), ReminderSchedule.next(mwf, at(2026, 12, 7, 20)))
        // Vendredi soir → lundi suivant.
        assertEquals(at(2026, 12, 14, 18, 30), ReminderSchedule.next(mwf, at(2026, 12, 11, 19)))
    }

    @Test
    fun `un seul jour, deja passe aujourd'hui = dans 7 jours`() {
        val monday = mwf.copy(days = setOf(MONDAY))
        assertEquals(at(2026, 12, 14, 18, 30), ReminderSchedule.next(monday, at(2026, 12, 7, 19)))
    }

    @Test
    fun `desactive ou sans jour = aucun rappel`() {
        assertNull(ReminderSchedule.next(mwf.copy(enabled = false), at(2026, 12, 7, 10)))
        assertNull(ReminderSchedule.next(mwf.copy(days = emptySet()), at(2026, 12, 7, 10)))
    }

    @Test
    fun `passage a l'heure d'ete Europe Paris`() {
        // Dimanche 29 mars 2026 : 02:00 → 03:00. Un rappel à 02:30 tombe à 03:30 (+02:00).
        val sunday = ReminderSettings(enabled = true, days = setOf(SUNDAY), hour = 2, minute = 30)
        val next = ReminderSchedule.next(sunday, at(2026, 3, 28, 12))!!
        assertEquals(3, next.hour)
        assertEquals(30, next.minute)
        assertEquals(ZoneOffset.ofHours(2), next.offset)
        // 18:30 le même jour reste 18:30 heure locale, soit 16:30 UTC (et non 17:30).
        val evening = ReminderSchedule.next(mwf.copy(days = setOf(SUNDAY)), at(2026, 3, 29, 1))!!
        assertEquals(18, evening.hour)
        assertEquals(16, evening.withZoneSameInstant(ZoneOffset.UTC).hour)
    }

    @Test
    fun `retour a l'heure d'hiver Europe Paris`() {
        // Dimanche 25 octobre 2026 : 03:00 → 02:00. 02:30 ambigu → première occurrence (+02:00).
        val sunday = ReminderSettings(enabled = true, days = setOf(SUNDAY), hour = 2, minute = 30)
        val next = ReminderSchedule.next(sunday, at(2026, 10, 24, 12))!!
        assertEquals(ZoneOffset.ofHours(2), next.offset)
        assertEquals(2, next.hour)
        // Le lendemain du changement, 18:30 = 17:30 UTC.
        val monday = ReminderSchedule.next(mwf, at(2026, 10, 25, 12))!!
        assertEquals(at(2026, 10, 26, 18, 30), monday)
        assertEquals(17, monday.withZoneSameInstant(ZoneOffset.UTC).hour)
    }

    @Test
    fun `jours encodes et decodes`() {
        assertEquals("1,3,5", ReminderSettings.encodeDays(setOf(FRIDAY, MONDAY, WEDNESDAY)))
        assertEquals(setOf(MONDAY, WEDNESDAY, FRIDAY), ReminderSettings.decodeDays("5, 1,3,9,x,"))
        assertEquals(emptySet<Any>(), ReminderSettings.decodeDays(null))
    }

    @Test
    fun `prochaine seance proposee`() {
        val exo = SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 3, 12, 60)
        val a = Session("a", "A", exos = listOf(exo))
        val b = Session("b", "B", exos = listOf(exo))
        val c = Session("c", "C", exos = listOf(exo))
        val sessions = listOf(a, b, c)
        fun log(name: String) = Log("log_1", name, "2026-12-07T08:00:00.000Z", emptyList())
        assertEquals(a, ReminderSchedule.nextSession(sessions, emptyList()))
        assertEquals(c, ReminderSchedule.nextSession(sessions, listOf(log("C"), log("B"))))
        assertEquals(a, ReminderSchedule.nextSession(sessions, listOf(log("c"))))
        assertEquals(a, ReminderSchedule.nextSession(sessions, listOf(log("Supprimée"))))
        assertNull(ReminderSchedule.nextSession(emptyList(), listOf(log("A"))))
    }
}
