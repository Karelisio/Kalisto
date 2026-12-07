package com.karelisio.kalisto.domain.progression

import com.karelisio.kalisto.domain.ExoBounds
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogDates
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.stats.ExerciseResolver
import java.time.Instant
import java.time.ZoneOffset

/** Progression proposée pour l'exercice [exoIndex] de la séance : [exo].value → [newValue]. */
data class ProgressionSuggestion(val exoIndex: Int, val exo: SessionExo, val newValue: Int) {
    val delta: Int get() = newValue - exo.value
}

/**
 * Progression suggérée dans le bilan : un exercice validé « fait » les deux dernières fois que
 * la séance a été enregistrée (celle qu'on termine comprise) gagne +1 répétition ou +5 s.
 *
 * Le suivi ne porte pas l'id de séance (format PWA : `sessionName` seulement) : la « fois
 * précédente » est la dernière entrée du suivi au même nom de séance, et l'exercice y est
 * retrouvé par son nom (n-ième occurrence du nom si la séance le contient plusieurs fois).
 * Une séance renommée repart donc de zéro ; deux séances homonymes partagent leur historique.
 */
object Progression {

    /** Pas de progression : +5 s (durée) ou +1 répétition (même pas que le stepper). */
    fun step(type: ExoType): Int = ExoBounds.valueStep(type)

    /** Dernière entrée enregistrée pour [sessionName] : date la plus récente, puis la plus tard ajoutée. */
    fun previousLog(sessionName: String, logs: List<Log>): Log? {
        val name = ExerciseResolver.key(sessionName)
        return logs.withIndex()
            .filter { ExerciseResolver.key(it.value.sessionName) == name }
            .maxWithOrNull(
                compareBy<IndexedValue<Log>> { LogDates.parse(it.value.dateISO, ZoneOffset.UTC)?.toInstant() ?: Instant.MIN }
                    .thenBy { it.index },
            )?.value
    }

    /**
     * @param completedNow « Fait » coché dans le bilan, un booléen par exercice de [session].
     * @param logs le suivi AVANT l'enregistrement de cette séance.
     */
    fun suggest(session: Session, completedNow: List<Boolean>, logs: List<Log>): List<ProgressionSuggestion> {
        val previous = previousLog(session.name, logs) ?: return emptyList()
        // Occurrences successives de chaque nom dans l'entrée précédente.
        val previousByName = previous.exercises.groupBy { ExerciseResolver.key(it.name) }
        val seen = HashMap<String, Int>()
        return session.exos.mapIndexedNotNull { i, exo ->
            val key = ExerciseResolver.key(exo.name)
            val occurrence = seen.getOrDefault(key, 0).also { seen[key] = it + 1 }
            val before = previousByName[key]?.getOrNull(occurrence)
            val newValue = (exo.value + step(exo.type)).coerceIn(ExoBounds.VALUE)
            when {
                completedNow.getOrNull(i) != true -> null
                before == null || !before.completed || before.type != exo.type -> null
                newValue <= exo.value -> null // déjà au maximum
                else -> ProgressionSuggestion(i, exo, newValue)
            }
        }
    }

    /** Valeur appliquée, bornée comme `cleanExo` (1–9999). */
    fun clamp(value: Int): Int = value.coerceIn(ExoBounds.VALUE)
}
