package com.karelisio.kalisto.domain.stats

import java.time.LocalDate

/**
 * Jours d'affilée : [current] = série en cours (jours calendaires consécutifs avec au moins une
 * séance, se terminant aujourd'hui ou hier : aujourd'hui sans séance ne casse pas encore la
 * série) ; [best] = plus longue série jamais faite ; [activeToday] = séance faite aujourd'hui.
 */
data class Streak(val current: Int, val best: Int, val activeToday: Boolean)

object Streaks {

    fun compute(days: Set<LocalDate>, today: LocalDate): Streak {
        val activeToday = today in days
        var current = 0
        var day = if (activeToday) today else today.minusDays(1)
        while (day in days) {
            current++
            day = day.minusDays(1)
        }
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (d in days.sorted()) {
            run = if (previous != null && previous.plusDays(1) == d) run + 1 else 1
            best = maxOf(best, run)
            previous = d
        }
        return Streak(current = current, best = maxOf(best, current), activeToday = activeToday)
    }
}
