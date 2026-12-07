package com.karelisio.kalisto.domain

import java.text.Normalizer

/** Filtres et regroupements de la bibliothèque (pur, testé). */
object Catalog {

    /** Une catégorie et ses exercices, dans l'ordre de première apparition (`Object.keys`). */
    data class Group(val category: String, val exercises: List<Exercise>)

    fun groupByCategory(exercises: List<Exercise>): List<Group> =
        exercises.groupBy { it.cat }.map { (cat, list) -> Group(cat, list) }

    /** Catégories dans l'ordre de première apparition. */
    fun categories(exercises: List<Exercise>): List<String> = exercises.map { it.cat }.distinct()

    /**
     * @param query recherche insensible à la casse et aux accents (nom, catégorie, muscles).
     * @param onlyAvailable garde seulement ce que l'équipement permet (`availableExoLibrary`).
     * @param category null = toutes.
     */
    fun filter(
        exercises: List<Exercise>,
        equipment: Equipment,
        query: String = "",
        onlyAvailable: Boolean = false,
        category: String? = null,
    ): List<Exercise> {
        val q = normalize(query.trim())
        return exercises.filter { e ->
            (!onlyAvailable || equipment.allows(e)) &&
                (category == null || e.cat == category) &&
                (q.isEmpty() || matches(e, q))
        }
    }

    private fun matches(e: Exercise, q: String): Boolean =
        normalize(e.name).contains(q) || normalize(e.cat).contains(q) || e.muscles.any { normalize(it).contains(q) }

    fun normalize(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(DIACRITICS, "").lowercase()

    private val DIACRITICS = Regex("\\p{Mn}+")
}
