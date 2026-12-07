package com.karelisio.kalisto.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

/** Lecture des `dateISO` du suivi (gardées brutes, telles que la PWA ou l'import les ont écrites). */
object LogDates {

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

    private inline fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (_: DateTimeParseException) {
        null
    }
}
