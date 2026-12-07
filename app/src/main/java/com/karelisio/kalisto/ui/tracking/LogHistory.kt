package com.karelisio.kalisto.ui.tracking

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogDates
import com.karelisio.kalisto.domain.LogExo
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Entrée du suivi prête à afficher ; [index] = position dans la liste stockée. */
data class LogEntryUi(val index: Int, val log: Log, val dateLabel: String)

/**
 * Résultat d'une ligne du suivi, dans l'ordre d'affichage de la version material-design
 * (`renderTracking`) : détail par série, sinon réussi, sinon réel (format web), sinon raté.
 */
sealed interface LogExoStatus {
    /** `reps` détaillé : « 12 · 10 · 8 » (ou « 30s · 25s »), coché si [completed]. */
    data class Detailed(val text: String, val completed: Boolean) : LogExoStatus
    data object Done : LogExoStatus
    data class Actual(val sets: Int, val value: Int) : LogExoStatus
    data object Missed : LogExoStatus

    companion object {
        fun of(ex: LogExo): LogExoStatus = when {
            !ex.reps.isNullOrEmpty() -> Detailed(formatReps(ex.type, ex.reps), ex.completed)
            ex.completed -> Done
            ex.actualSets != null || ex.actualVal != null -> Actual(ex.actualSets ?: 0, ex.actualVal ?: 0)
            else -> Missed
        }

        /** `ex.reps.map(r => r + unit).join(' · ')`. */
        fun formatReps(type: ExoType, reps: List<Int>): String {
            val unit = if (type == ExoType.TIME) "s" else ""
            return reps.joinToString(" · ") { "$it$unit" }
        }
    }
}

/** Mois de l'historique ; [title] nul pour les dates illisibles. */
data class LogMonthGroup(val key: String, val title: String?, val entries: List<LogEntryUi>)

/** Dates du suivi (`formatLogDate` de la PWA) et regroupement par mois. */
object LogHistory {

    private val DAY = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH:mm", Locale.FRANCE)
    private val MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRANCE)
    private const val UNKNOWN_KEY = "?"

    /** Voir [LogDates.parse]. */
    fun parse(raw: String, zone: ZoneId): ZonedDateTime? = LogDates.parse(raw, zone)

    /** « Lundi 7 décembre 2026 à 10:00 » ; le texte brut si la date est illisible. */
    fun label(raw: String, zone: ZoneId): String = parse(raw, zone)?.let { capitalize(DAY.format(it)) } ?: raw

    /**
     * Du plus récent au plus ancien, groupé par mois ; à date égale, la dernière enregistrée
     * d'abord (ordre de la PWA). Les dates illisibles ferment la liste.
     */
    fun group(logs: List<Log>, zone: ZoneId): List<LogMonthGroup> {
        val dated = logs.mapIndexed { i, log -> Triple(i, log, parse(log.dateISO, zone)) }
        val sorted = dated.sortedWith(
            compareBy<Triple<Int, Log, ZonedDateTime?>> { it.third == null }
                .thenByDescending { it.third?.toInstant() }
                .thenByDescending { it.first },
        )
        val groups = LinkedHashMap<String, MutableList<LogEntryUi>>()
        val titles = HashMap<String, String?>()
        sorted.forEach { (i, log, date) ->
            val key = date?.let { "%04d-%02d".format(Locale.ROOT, it.year, it.monthValue) } ?: UNKNOWN_KEY
            if (key !in titles) titles[key] = date?.let { capitalize(MONTH.format(it)) }
            groups.getOrPut(key) { mutableListOf() } += LogEntryUi(i, log, date?.let { capitalize(DAY.format(it)) } ?: log.dateISO)
        }
        return groups.map { (key, entries) -> LogMonthGroup(key, titles[key], entries) }
    }

    private fun capitalize(s: String): String = s.replaceFirstChar { it.titlecase(Locale.FRANCE) }
}
