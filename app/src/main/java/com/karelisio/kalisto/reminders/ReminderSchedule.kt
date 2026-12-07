package com.karelisio.kalisto.reminders

import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.stats.ExerciseResolver
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime

/** Rappels d'entraînement : jours de la semaine et heure locale. */
data class ReminderSettings(
    val enabled: Boolean = false,
    val days: Set<DayOfWeek> = emptySet(),
    val hour: Int = DEFAULT_HOUR,
    val minute: Int = 0,
) {
    val time: LocalTime get() = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    /** Rappels réellement programmés : activés et au moins un jour choisi. */
    val active: Boolean get() = enabled && days.isNotEmpty()

    companion object {
        const val DEFAULT_HOUR = 18

        /** Jours stockés « 1,3,5 » (ISO : 1 = lundi … 7 = dimanche) ; valeurs inconnues ignorées. */
        fun decodeDays(text: String?): Set<DayOfWeek> =
            text.orEmpty().split(',').mapNotNull { it.trim().toIntOrNull()?.takeIf { n -> n in 1..7 }?.let(DayOfWeek::of) }.toSet()

        fun encodeDays(days: Set<DayOfWeek>): String = days.map { it.value }.sorted().joinToString(",")
    }
}

/** Calculs purs des rappels. */
object ReminderSchedule {

    /**
     * Prochain rappel strictement après [now], dans le fuseau de [now], ou null si aucun.
     * Heure inexistante (passage à l'heure d'été) : décalée d'autant (02:30 → 03:30) ; heure
     * ambiguë (retour à l'heure d'hiver) : la première des deux (`ZonedDateTime.of`).
     */
    fun next(settings: ReminderSettings, now: ZonedDateTime): ZonedDateTime? {
        if (!settings.active) return null
        val today = now.toLocalDate()
        for (offset in 0L..7L) {
            val date = today.plusDays(offset)
            if (date.dayOfWeek !in settings.days) continue
            val candidate = ZonedDateTime.of(date, settings.time, now.zone)
            if (candidate.isAfter(now)) return candidate
        }
        return null
    }

    /**
     * Séance proposée par « Démarrer » : celle qui suit, dans la liste, la dernière séance
     * enregistrée (par nom, comme le suivi), en boucle ; la première s'il n'y a pas d'historique
     * ou si la dernière n'existe plus.
     */
    fun nextSession(sessions: List<Session>, logs: List<Log>): Session? {
        if (sessions.isEmpty()) return null
        val lastName = logs.lastOrNull()?.sessionName?.let(ExerciseResolver::key) ?: return sessions.first()
        val index = sessions.indexOfFirst { ExerciseResolver.key(it.name) == lastName }
        return if (index < 0) sessions.first() else sessions[(index + 1) % sessions.size]
    }
}
