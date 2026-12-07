package com.karelisio.kalisto.domain.stats

import com.karelisio.kalisto.domain.ExoType
import java.time.LocalDate

/** Meilleure valeur réelle sur une série ([best] répétitions ou secondes) et date du record. */
data class PersonalRecord(
    val name: String,
    val icon: String,
    val type: ExoType,
    val best: Int,
    val date: LocalDate,
)

object PersonalRecords {

    /**
     * Records par exercice (même nom, sans casse, et même type) : maximum de `actualVal` parmi
     * les lignes où au moins une série a été faite. Date = première fois où ce maximum a été
     * atteint. Les plus récents d'abord (à date égale, par nom).
     */
    fun compute(logs: List<DatedLog>): List<PersonalRecord> {
        val best = LinkedHashMap<Pair<String, ExoType>, PersonalRecord>()
        logs.forEach { d ->
            d.log.exercises.forEach { exo ->
                if (exo.actualSets <= 0 || exo.actualVal <= 0) return@forEach
                val key = ExerciseResolver.key(exo.name) to exo.type
                val current = best[key]
                if (current == null || exo.actualVal > current.best) {
                    best[key] = PersonalRecord(exo.name.trim(), exo.icon, exo.type, exo.actualVal, d.date)
                }
            }
        }
        return best.values.sortedWith(compareByDescending<PersonalRecord> { it.date }.thenBy { it.name.lowercase() })
    }
}
