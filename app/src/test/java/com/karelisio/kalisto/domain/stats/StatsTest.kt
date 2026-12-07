package com.karelisio.kalisto.domain.stats

import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class StatsTest {

    private val paris = ZoneId.of("Europe/Paris")
    private val today = LocalDate.of(2026, 12, 7) // lundi

    private fun exo(name: String, sets: Int = 3, value: Int = 10, completed: Boolean = true, type: ExoType = ExoType.REPS) =
        LogExo(name, "💪", type, sets, value, completed, sets, value)

    private fun log(dateISO: String, vararg exos: LogExo, session: String = "Full Body") = Log("log_$dateISO", session, dateISO, exos.toList())

    private fun days(vararg offsets: Long) = offsets.map { today.minusDays(it) }.toSet()

    // ---------------------------------------------------------------- Jours d'affilée

    @Test
    fun `serie en cours avec trous et record`() {
        // Aujourd'hui, hier, avant-hier ; trou ; 5 jours d'affilée plus tôt.
        val s = Streaks.compute(days(0, 1, 2, 4, 5, 6, 7, 8), today)
        assertEquals(3, s.current)
        assertEquals(5, s.best)
        assertTrue(s.activeToday)
    }

    @Test
    fun `aujourd'hui sans seance ne casse pas encore la serie`() {
        val s = Streaks.compute(days(1, 2, 3), today)
        assertEquals(3, s.current)
        assertFalse(s.activeToday)
        assertEquals(3, s.best)
    }

    @Test
    fun `serie cassee si ni aujourd'hui ni hier`() {
        val s = Streaks.compute(days(2, 3), today)
        assertEquals(0, s.current)
        assertEquals(2, s.best)
        assertEquals(Streak(0, 0, false), Streaks.compute(emptySet(), today))
    }

    @Test
    fun `jours calendaires dans le fuseau local`() {
        // 23:30 UTC le 6 = 00:30 le 7 à Paris : la séance compte pour aujourd'hui (le 7).
        val logs = listOf(log("2026-12-06T23:30:00.000Z"), log("2026-12-05T12:00:00.000Z"))
        val now = ZonedDateTime.of(2026, 12, 7, 9, 0, 0, 0, paris)
        val stats = Stats.compute(logs, emptyList(), emptyList(), now)
        assertTrue(stats.streak.activeToday)
        assertEquals(1, stats.streak.current) // le 6 (Paris) est vide
        // Même données vues de New York : séances le 6 (18:30) et le 5.
        val ny = ZoneId.of("America/New_York")
        val fromNy = Stats.compute(logs, emptyList(), emptyList(), ZonedDateTime.of(2026, 12, 6, 20, 0, 0, 0, ny))
        assertEquals(2, fromNy.streak.current)
    }

    @Test
    fun `dates illisibles ignorees`() {
        val logs = listOf(log("pas une date"), log(""), log("2026-12-07T08:00:00.000Z"))
        val stats = Stats.compute(logs, emptyList(), emptyList(), ZonedDateTime.of(2026, 12, 7, 12, 0, 0, 0, paris))
        assertEquals(1, stats.logs.size)
        assertFalse(stats.isEmpty)
        assertTrue(Stats.compute(logs.take(2), emptyList(), emptyList(), ZonedDateTime.now(paris)).isEmpty)
    }

    // ---------------------------------------------------------------- Calendrier

    @Test
    fun `heatmap 17 semaines lundi a dimanche, futur et intensite`() {
        val counts = mapOf(today to 2, today.minusDays(1) to 1, today.minusDays(30) to 4)
        val h = Heatmaps.build(counts, today, 17)
        assertEquals(17, h.weeks.size)
        h.weeks.forEach { w ->
            assertEquals(7, w.size)
            assertEquals(DayOfWeek.MONDAY, w.first().date.dayOfWeek)
            assertEquals(DayOfWeek.SUNDAY, w.last().date.dayOfWeek)
        }
        val last = h.weeks.last()
        assertEquals(today, last.first().date)
        assertEquals(2, last.first().count)
        assertTrue(last.drop(1).all { it.future })
        assertEquals(1, h.weeks[16 - 1].last().count) // dimanche 6
        assertEquals(4, h.maxCount)
        assertEquals(0, h.level(0))
        assertEquals(1, h.level(1))
        assertEquals(2, h.level(2))
        assertEquals(4, h.level(4))
        assertEquals(today.minusWeeks(16), h.weeks.first().first().date)
    }

    @Test
    fun `libelles de mois en francais sur la premiere semaine du mois`() {
        val h = Heatmaps.build(emptyMap(), today, 17)
        val labels = h.months.map { it.label }
        // Du 17 août au 7 décembre 2026.
        assertEquals(listOf("sept.", "oct.", "nov.", "déc."), labels.takeLast(4))
        val dec = h.months.last()
        assertEquals(12, h.weeks[dec.week].first().date.monthValue)
        assertEquals(11, h.weeks[dec.week - 1].first().date.monthValue)
        assertEquals("janv.", Heatmaps.monthLabel(LocalDate.of(2027, 1, 4)))
    }

    @Test
    fun `seances par semaine`() {
        val counts = mapOf(today to 1, today.minusDays(1) to 2, today.minusDays(6) to 1, today.minusDays(7) to 1)
        val w = Heatmaps.weekly(counts, today, 12)
        assertEquals(12, w.size)
        assertEquals(1, w.last().count) // semaine du lundi 7
        assertEquals(4, w[10].count) // semaine du 30 nov. : 6, 1er et 30
        assertEquals(LocalDate.of(2026, 11, 30), w[10].weekStart)
    }

    // ---------------------------------------------------------------- Volume par muscle

    private val catalog = listOf(
        Exercise("pushup", "Pompes", "Push", "💪", ExoType.REPS, 3, 12, 60, muscles = listOf("Pectoraux", "Triceps")),
        Exercise("squat", "Squats", "Jambes", "🦵", ExoType.REPS, 3, 20, 45, muscles = listOf("Quadriceps", "Fessiers")),
        Exercise("c_1", "Mon gainage", "Perso", "⭐", ExoType.TIME, 3, 30, 30, muscles = listOf("Abdominaux"), custom = true),
    )

    @Test
    fun `volume par muscle sur 4 semaines via libId puis nom`() {
        val sessions = listOf(
            Session("s1", "Full Body", exos = listOf(SessionExo("pushup", "Pompes renommées", "💪", ExoType.REPS, 3, 10, 60))),
        )
        val logs = listOf(
            log("2026-12-07T08:00:00.000Z", exo("Pompes renommées", sets = 3), exo("Squats", sets = 4)),
            log("2026-12-01T08:00:00.000Z", exo("mon gainage ", sets = 2, type = ExoType.TIME), exo("Inconnu", sets = 9)),
            // Partiellement fait : 1 série réelle.
            log("2026-11-20T08:00:00.000Z", LogExo("Squats", "🦵", ExoType.REPS, 3, 20, false, 1, 12)),
            // Hors fenêtre (29 jours).
            log("2026-11-08T08:00:00.000Z", exo("Squats", sets = 50)),
        )
        val now = ZonedDateTime.of(2026, 12, 7, 12, 0, 0, 0, paris)
        val volumes = Stats.compute(logs, sessions, catalog, now).muscles
        assertEquals(listOf("Fessiers", "Quadriceps", "Pectoraux", "Triceps", "Abdominaux"), volumes.map { it.muscle })
        assertEquals(listOf(5, 5, 3, 3, 2), volumes.map { it.sets })
        assertEquals(5f / 18f, volumes.first().share, 1e-6f)
        assertEquals(1f, volumes.sumOf { it.share.toDouble() }.toFloat(), 1e-5f)
    }

    @Test
    fun `aucune serie recente`() {
        val logs = listOf(log("2026-10-01T08:00:00.000Z", exo("Pompes")))
        assertTrue(Stats.compute(logs, emptyList(), catalog, ZonedDateTime.of(2026, 12, 7, 12, 0, 0, 0, paris)).muscles.isEmpty())
    }

    // ---------------------------------------------------------------- Records

    @Test
    fun `records par exercice, premiere date du maximum`() {
        val logs = listOf(
            log("2026-12-01T08:00:00.000Z", exo("Pompes", value = 12)),
            log("2026-12-03T08:00:00.000Z", exo("pompes", value = 15)),
            log("2026-12-05T08:00:00.000Z", exo("Pompes", value = 15), exo("Gainage", value = 45, type = ExoType.TIME)),
            // Non fait : 0 série réelle, ignoré malgré la grosse valeur.
            log("2026-12-06T08:00:00.000Z", LogExo("Pompes", "💪", ExoType.REPS, 3, 99, false, 0, 99)),
            // Partiel : 1 série à 20 → nouveau record.
            log("2026-12-07T08:00:00.000Z", LogExo("Gainage", "🧱", ExoType.TIME, 3, 60, false, 1, 50)),
        )
        val records = Stats.compute(logs, emptyList(), emptyList(), ZonedDateTime.of(2026, 12, 7, 12, 0, 0, 0, paris)).records
        assertEquals(2, records.size)
        val gainage = records[0]
        assertEquals("Gainage", gainage.name)
        assertEquals(50, gainage.best)
        assertEquals(ExoType.TIME, gainage.type)
        assertEquals(today, gainage.date)
        val pompes = records[1]
        assertEquals(15, pompes.best)
        assertEquals(LocalDate.of(2026, 12, 3), pompes.date)
    }

    @Test
    fun `format material-design - series et meilleure valeur lues dans reps, sinon objectif si reussi`() {
        val detailed = LogExo("Pompes", "💪", ExoType.REPS, 3, 10, false, reps = listOf(12, 9, 0))
        assertEquals(2, detailed.doneSets)
        assertEquals(12, detailed.bestValue)
        val planned = LogExo("Squats", "🦵", ExoType.REPS, 3, 20, true, hasReps = true)
        assertEquals(3, planned.doneSets)
        assertEquals(20, planned.bestValue)
        val missed = LogExo("Gainage", "🧘", ExoType.TIME, 3, 30, false, hasReps = true)
        assertEquals(0, missed.doneSets)
        assertEquals(0, missed.bestValue)
        val zeros = LogExo("Dips", "💺", ExoType.REPS, 3, 8, false, reps = listOf(0, 0, 0))
        assertEquals(0, zeros.doneSets)

        val logs = listOf(
            log("2026-12-05T08:00:00.000Z", exo("Pompes", value = 11)),
            log("2026-12-07T08:00:00.000Z", detailed, planned, missed, zeros),
        )
        val stats = Stats.compute(logs, emptyList(), catalog, ZonedDateTime.of(2026, 12, 7, 12, 0, 0, 0, paris))
        assertEquals(listOf("Pompes" to 12, "Squats" to 20), stats.records.map { it.name to it.best })
        // Volume : 3 (ancien format) + 2 séries non nulles pour les pompes, 3 pour les squats.
        assertEquals(listOf(5, 5, 3, 3), stats.muscles.map { it.sets })
    }

    @Test
    fun `detail d'un jour`() {
        val logs = listOf(log("2026-12-07T18:00:00.000Z", session = "Soir"), log("2026-12-07T07:00:00.000Z", session = "Matin"))
        val stats = Stats.compute(logs, emptyList(), emptyList(), ZonedDateTime.of(2026, 12, 7, 20, 0, 0, 0, paris))
        assertEquals(listOf("Matin", "Soir"), stats.logsOn(today).map { it.log.sessionName })
        assertTrue(stats.logsOn(today.minusDays(1)).isEmpty())
    }
}
