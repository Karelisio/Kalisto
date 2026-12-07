package com.karelisio.kalisto.domain

import com.karelisio.kalisto.exchange.TestSupport
import com.karelisio.kalisto.ui.sessions.exerciseIndex
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Carte de séance comparée à `renderHome` / `getSessionMuscles` de la PWA. Valeurs attendues
 * calculées par la formule JS exécutée sous Node sur `defaultSessions()` :
 * `Math.round(max(0, Σ sets×(work+rest) − lastRest) / 60)`, work = val (time) ou val×2,5.
 */
class SessionMathTest {

    private val library = TestSupport.library
    private val index = exerciseIndex(library.catalog(emptyList()))

    private data class Expected(val exos: Int, val sets: Int, val minutes: Int, val muscles: List<String>)

    private val pwa = mapOf(
        "s_full" to Expected(
            6, 18, 21,
            listOf("Quadriceps", "Fessiers", "Ischio-jambiers", "Pectoraux", "Triceps", "Épaules", "Trapèzes", "Dos", "Lombaires", "Abdominaux", "Mollets"),
        ),
        "s_push" to Expected(5, 15, 20, listOf("Pectoraux", "Triceps", "Épaules", "Trapèzes")),
        "s_pull" to Expected(4, 12, 16, listOf("Dos", "Biceps", "Avant-bras", "Trapèzes", "Épaules")),
        "s_legs" to Expected(6, 18, 23, listOf("Quadriceps", "Fessiers", "Ischio-jambiers", "Lombaires", "Fessiers (moyen)", "Hanches", "Mollets")),
        "s_hiit" to Expected(5, 15, 16, listOf("Mollets", "Épaules", "Quadriceps", "Abdominaux", "Pectoraux", "Fessiers")),
        "s_abs" to Expected(5, 14, 16, listOf("Abdominaux", "Fléchisseurs de hanche", "Lombaires", "Épaules", "Obliques", "Fessiers")),
    )

    @Test
    fun `six seances par defaut identiques a la PWA`() {
        assertEquals(pwa.keys, library.defaultSessions.map { it.id }.toSet())
        library.defaultSessions.forEach { s ->
            val e = pwa.getValue(s.id)
            assertEquals(s.id, e.exos, s.exos.size)
            assertEquals(s.id, e.sets, SessionMath.totalSets(s))
            assertEquals(s.id, e.minutes, SessionMath.estimatedMinutes(s))
            assertEquals(s.id, e.muscles, SessionMath.muscles(s, index::get))
        }
    }

    private fun exo(type: ExoType, sets: Int, value: Int, rest: Int, libId: String = "x") =
        SessionExo(libId, "E", "⭐", type, sets, value, rest)

    @Test
    fun `formule - repos du dernier exercice retire, arrondi JS demi vers le haut`() {
        // 2 × (10×2,5 + 60) = 170 ; − 60 = 110 s → 1,83 → 2 min.
        assertEquals(2, SessionMath.estimatedMinutes(Session("a", "A", exos = listOf(exo(ExoType.REPS, 2, 10, 60)))))
        // 1 × (30 + 60) − 60 = 30 s → 0,5 min → Math.round = 1.
        assertEquals(1, SessionMath.estimatedMinutes(Session("b", "B", exos = listOf(exo(ExoType.TIME, 1, 30, 60)))))
        // Durée négative bornée à 0 ; séance vide = 0.
        assertEquals(0.0, SessionMath.estimatedSeconds(Session("c", "C", exos = emptyList())), 0.0)
        // val impair en reps : 3 × 2,5 = 7,5 s exactement (pas d'arrondi intermédiaire).
        assertEquals(7.5, SessionMath.estimatedSeconds(Session("d", "D", exos = listOf(exo(ExoType.REPS, 1, 3, 0)))), 0.0)
    }

    @Test
    fun `muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`() {
        val custom = CustomExo("custom_1", "Perso", "Cardio", ExoType.REPS, "⭐", 3, 12, 45, muscles = listOf("Biceps", "Pectoraux", "Cou"))
        val idx = exerciseIndex(library.catalog(listOf(custom)))
        val s = Session(
            "s", "S",
            exos = listOf(exo(ExoType.REPS, 1, 1, 0, "pushup"), exo(ExoType.REPS, 1, 1, 0, "inconnu"), exo(ExoType.REPS, 1, 1, 0, "custom_1")),
        )
        assertEquals(listOf("Pectoraux", "Triceps", "Épaules", "Biceps", "Cou"), SessionMath.muscles(s, idx::get))
    }
}
