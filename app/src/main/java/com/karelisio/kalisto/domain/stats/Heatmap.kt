package com.karelisio.kalisto.domain.stats

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/** Case du calendrier : [count] séances ce jour-là ; [future] = après aujourd'hui (case vide). */
data class HeatmapDay(val date: LocalDate, val count: Int, val future: Boolean)

/** Libellé de mois (« janv. ») au-dessus de la colonne [week]. */
data class MonthLabel(val week: Int, val label: String)

/**
 * Calendrier des séances : une colonne par semaine (la plus ancienne d'abord), 7 lignes du
 * lundi au dimanche.
 */
data class Heatmap(val weeks: List<List<HeatmapDay>>, val months: List<MonthLabel>, val maxCount: Int) {

    /** Intensité 0 (aucune séance) à [LEVELS] (jour le plus chargé de la période). */
    fun level(count: Int): Int = when {
        count <= 0 || maxCount <= 0 -> 0
        else -> ((count * LEVELS + maxCount - 1) / maxCount).coerceIn(1, LEVELS)
    }

    companion object {
        const val LEVELS = 4
    }
}

/** Séances de la semaine commençant le lundi [weekStart]. */
data class WeekCount(val weekStart: LocalDate, val count: Int)

object Heatmaps {

    private fun mondayOf(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Mois abrégé en français : « janv. », « févr. », « mars »… */
    fun monthLabel(date: LocalDate): String = date.month.getDisplayName(TextStyle.SHORT, Locale.FRENCH)

    /**
     * Les [weeks] dernières semaines jusqu'à celle d'aujourd'hui incluse. Un libellé de mois
     * est posé sur la première colonne de chaque mois (celle dont le lundi est dans le mois) ;
     * celui de la toute première colonne est omis s'il chevaucherait le suivant.
     */
    fun build(counts: Map<LocalDate, Int>, today: LocalDate, weeks: Int): Heatmap {
        val start = mondayOf(today).minusWeeks((weeks - 1).toLong())
        val columns = (0 until weeks).map { w ->
            (0 until 7).map { d ->
                val date = start.plusDays(w * 7L + d)
                HeatmapDay(date, counts[date] ?: 0, date.isAfter(today))
            }
        }
        val months = mutableListOf<MonthLabel>()
        columns.forEachIndexed { w, days ->
            val monday = days.first().date
            if (w == 0 || monday.month != columns[w - 1].first().date.month) months += MonthLabel(w, monthLabel(monday))
        }
        if (months.size > 1 && months[0].week == 0 && months[1].week <= MIN_LABEL_GAP) months.removeAt(0)
        val max = columns.flatten().filterNot { it.future }.maxOfOrNull { it.count } ?: 0
        return Heatmap(columns, months, max)
    }

    /** Séances par semaine (lundi → dimanche), les [weeks] dernières jusqu'à celle d'aujourd'hui. */
    fun weekly(counts: Map<LocalDate, Int>, today: LocalDate, weeks: Int): List<WeekCount> {
        val current = mondayOf(today)
        return (weeks - 1 downTo 0).map { back ->
            val monday = current.minusWeeks(back.toLong())
            WeekCount(monday, (0L until 7L).sumOf { counts[monday.plusDays(it)] ?: 0 })
        }
    }

    private const val MIN_LABEL_GAP = 2
}
