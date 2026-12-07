package com.karelisio.kalisto.widget

import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionMath
import com.karelisio.kalisto.domain.stats.Stats
import com.karelisio.kalisto.domain.stats.Streaks
import com.karelisio.kalisto.reminders.ReminderSchedule
import java.time.ZonedDateTime

/** Séance proposée par le widget (même règle que l'action « Démarrer » des rappels). */
data class WidgetSession(val id: String, val name: String, val icon: String, val exercises: Int, val minutes: Int)

/** Ce qu'affiche le widget : jours d'affilée et prochaine séance. */
data class WidgetData(val streak: Int, val activeToday: Boolean, val next: WidgetSession?) {

    companion object {
        const val DEFAULT_ICON = "💪"

        /** Calcul pur, fuseau de [now] = fuseau local du téléphone. */
        fun compute(sessions: List<Session>, logs: List<Log>, now: ZonedDateTime): WidgetData {
            val days = Stats.countsByDay(Stats.dated(logs, now.zone)).keys
            val streak = Streaks.compute(days, now.toLocalDate())
            val next = ReminderSchedule.nextSession(sessions, logs)?.let { s ->
                WidgetSession(
                    id = s.id,
                    name = s.name,
                    icon = s.exos.firstOrNull()?.icon?.takeIf { it.isNotBlank() } ?: DEFAULT_ICON,
                    exercises = s.exos.size,
                    minutes = SessionMath.estimatedMinutes(s),
                )
            }
            return WidgetData(streak = streak.current, activeToday = streak.activeToday, next = next)
        }
    }
}

/** Disposition du widget selon sa taille (dp) : petit = série seule ; moyen et grand = série + séance. */
enum class WidgetLayout {
    SMALL,
    MEDIUM,
    LARGE,
    ;

    companion object {
        const val MEDIUM_MIN_WIDTH = 180f
        const val MEDIUM_MIN_HEIGHT = 100f
        const val LARGE_MIN_HEIGHT = 180f

        fun of(widthDp: Float, heightDp: Float): WidgetLayout = when {
            widthDp < MEDIUM_MIN_WIDTH || heightDp < MEDIUM_MIN_HEIGHT -> SMALL
            heightDp >= LARGE_MIN_HEIGHT -> LARGE
            else -> MEDIUM
        }
    }
}
