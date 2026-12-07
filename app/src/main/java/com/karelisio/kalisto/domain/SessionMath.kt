package com.karelisio.kalisto.domain

import kotlin.math.floor
import kotlin.math.max

/** Calculs de la carte de séance, identiques à `renderHome` de la PWA. */
object SessionMath {

    /** Durée estimée d'une répétition (≈ 2,5 s), comme la PWA. */
    const val SECONDS_PER_REP = 2.5

    fun totalSets(session: Session): Int = session.exos.sumOf { it.sets }

    /**
     * Secondes estimées : Σ séries × (travail + repos), moins le repos du dernier exercice
     * (aucun repos après la fin). Travail = `val` secondes (durée) ou `val` × 2,5 s (reps).
     */
    fun estimatedSeconds(session: Session): Double {
        val lastRest = session.exos.lastOrNull()?.rest ?: 0
        val total = session.exos.sumOf { e ->
            val work = if (e.type == ExoType.TIME) e.value.toDouble() else e.value * SECONDS_PER_REP
            e.sets * (work + e.rest)
        }
        return max(0.0, total - lastRest)
    }

    /** `Math.round(secondes / 60)` (arrondi JS : demi vers le haut). */
    fun estimatedMinutes(session: Session): Int = jsRound(estimatedSeconds(session) / 60).toInt()

    /**
     * `getSessionMuscles` : union ordonnée (première apparition) des muscles des exercices
     * retrouvés par `libId` dans la bibliothèque et les exercices perso.
     */
    fun muscles(session: Session, lookup: (libId: String) -> Exercise?): List<String> {
        val seen = LinkedHashSet<String>()
        session.exos.forEach { e -> lookup(e.libId)?.muscles?.let(seen::addAll) }
        return seen.toList()
    }

    private fun jsRound(x: Double): Double {
        val f = floor(x)
        return if (x - f >= 0.5) f + 1 else f
    }
}
