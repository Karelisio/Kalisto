package com.karelisio.kalisto.domain.stats

import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogDates
import com.karelisio.kalisto.domain.Session
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Entrée du suivi dont la date est lisible, ramenée au fuseau local ; [index] = position stockée. */
data class DatedLog(val index: Int, val log: Log, val at: ZonedDateTime) {
    val date: LocalDate get() = at.toLocalDate()
}

/** Tout ce qu'affiche l'onglet Stats, calculé d'un bloc. */
data class StatsSnapshot(
    val today: LocalDate,
    /** Entrées datées, de la plus ancienne à la plus récente. */
    val logs: List<DatedLog>,
    val streak: Streak,
    val heatmap: Heatmap,
    val weekly: List<WeekCount>,
    val muscles: List<MuscleVolume>,
    val records: List<PersonalRecord>,
) {
    val isEmpty: Boolean get() = logs.isEmpty()

    /** Séances d'un jour (détail du calendrier), dans l'ordre de la journée. */
    fun logsOn(date: LocalDate): List<DatedLog> = logs.filter { it.date == date }
}

/** Point d'entrée des statistiques (calculs purs, fuseau [zone] = fuseau local du téléphone). */
object Stats {

    const val HEATMAP_WEEKS = 17
    const val WEEKLY_WEEKS = 12
    const val MUSCLE_DAYS = 28

    /** Entrées à date lisible, triées par instant (à instant égal, ordre d'enregistrement). */
    fun dated(logs: List<Log>, zone: ZoneId): List<DatedLog> =
        logs.mapIndexedNotNull { i, log -> LogDates.parse(log.dateISO, zone)?.let { DatedLog(i, log, it) } }
            .sortedWith(compareBy<DatedLog> { it.at.toInstant() }.thenBy { it.index })

    /** Nombre de séances par jour calendaire local. */
    fun countsByDay(logs: List<DatedLog>): Map<LocalDate, Int> = logs.groupingBy { it.date }.eachCount()

    fun compute(
        logs: List<Log>,
        sessions: List<Session>,
        catalog: List<Exercise>,
        now: ZonedDateTime,
    ): StatsSnapshot {
        val zone = now.zone
        val today = now.toLocalDate()
        val dated = dated(logs, zone)
        val counts = countsByDay(dated)
        return StatsSnapshot(
            today = today,
            logs = dated,
            streak = Streaks.compute(counts.keys, today),
            heatmap = Heatmaps.build(counts, today, HEATMAP_WEEKS),
            weekly = Heatmaps.weekly(counts, today, WEEKLY_WEEKS),
            muscles = MuscleVolumes.compute(dated, ExerciseResolver(sessions, catalog), today, MUSCLE_DAYS),
            records = PersonalRecords.compute(dated),
        )
    }
}
