package com.karelisio.kalisto.domain.stats

import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.Session
import java.time.LocalDate
import java.util.Locale

/** Séries réalisées sollicitant [muscle] ; [share] = part du total des séries-muscles (0..1). */
data class MuscleVolume(val muscle: String, val sets: Int, val share: Float)

/**
 * Retrouve l'exercice (et donc ses muscles) d'une ligne du suivi. Le suivi ne porte que le nom
 * (format PWA) : on cherche d'abord la séance de même nom et son exercice de même nom, dont le
 * `libId` désigne l'exercice de la bibliothèque ou l'exercice perso ; sinon l'exercice de même
 * nom dans le catalogue (intégrés puis perso). Noms comparés sans casse ni espaces de bord.
 */
class ExerciseResolver(sessions: List<Session>, catalog: List<Exercise>) {

    private val byId: Map<String, Exercise> = LinkedHashMap<String, Exercise>().apply { catalog.forEach { putIfAbsent(it.id, it) } }
    private val byName: Map<String, Exercise> = LinkedHashMap<String, Exercise>().apply { catalog.forEach { putIfAbsent(key(it.name), it) } }
    private val sessionLibIds: Map<String, Map<String, String>> = LinkedHashMap<String, Map<String, String>>().apply {
        sessions.forEach { s ->
            putIfAbsent(key(s.name), LinkedHashMap<String, String>().apply { s.exos.forEach { putIfAbsent(key(it.name), it.libId) } })
        }
    }

    fun resolve(log: Log, exo: LogExo): Exercise? {
        val libId = sessionLibIds[key(log.sessionName)]?.get(key(exo.name))
        return libId?.let(byId::get) ?: byName[key(exo.name)]
    }

    companion object {
        fun key(name: String): String = name.trim().lowercase(Locale.ROOT)
    }
}

object MuscleVolumes {

    /**
     * Volume par muscle sur les [days] derniers jours (aujourd'hui compris) : chaque série
     * réalisée ([LogExo.doneSets] : `reps` non nuls, `actualSets` ou objectif si réussi) compte
     * pour chacun des muscles de l'exercice. Exercices sans
     * muscle connu ignorés. Du plus sollicité au moins sollicité (à égalité, ordre alphabétique).
     */
    fun compute(logs: List<DatedLog>, resolver: ExerciseResolver, today: LocalDate, days: Int): List<MuscleVolume> {
        val from = today.minusDays((days - 1).toLong())
        val sets = LinkedHashMap<String, Int>()
        logs.filter { !it.date.isBefore(from) && !it.date.isAfter(today) }.forEach { d ->
            d.log.exercises.forEach { exo ->
                val done = exo.doneSets
                if (done <= 0) return@forEach
                resolver.resolve(d.log, exo)?.muscles.orEmpty().distinct().forEach { m ->
                    sets[m] = (sets[m] ?: 0) + done
                }
            }
        }
        val total = sets.values.sum()
        if (total == 0) return emptyList()
        return sets.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { (m, n) -> MuscleVolume(m, n, n.toFloat() / total) }
    }
}
