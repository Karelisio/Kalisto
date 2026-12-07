package com.karelisio.kalisto.ui.tracking

import com.karelisio.kalisto.domain.Log
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Entrée du suivi prête à afficher ; [index] = position dans la liste stockée. */
data class LogEntryUi(val index: Int, val log: Log, val dateLabel: String)

/** Mois de l'historique ; [title] nul pour les dates illisibles. */
data class LogMonthGroup(val key: String, val title: String?, val entries: List<LogEntryUi>)

/** Dates du suivi (`formatLogDate` de la PWA) et regroupement par mois. */
object LogHistory {

    private val DAY = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH:mm", Locale.FRANCE)
    private val MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRANCE)
    private const val UNKNOWN_KEY = "?"

    /**
     * Lit `dateISO` comme `new Date(iso)` pour les formes ISO : avec fuseau (Z ou ±hh:mm),
     * sans fuseau (heure locale) ou date seule (minuit UTC). Null si illisible.
     */
    fun parse(raw: String, zone: ZoneId): ZonedDateTime? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        return attempt { OffsetDateTime.parse(text).atZoneSameInstant(zone) }
            ?: attempt { LocalDateTime.parse(text).atZone(zone) }
            ?: attempt { LocalDate.parse(text).atStartOfDay(ZoneOffset.UTC).withZoneSameInstant(zone) }
    }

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

    private inline fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (_: DateTimeParseException) {
        null
    }
}
