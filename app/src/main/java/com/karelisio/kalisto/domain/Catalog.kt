package com.karelisio.kalisto.domain

import java.text.Normalizer

/** Onglet de la bibliothèque et source du sélecteur (`LIB_TABS`, `PICK_SOURCES`), dans l'ordre MD. */
enum class LibTab { WARMUP, EXOS, STRETCH }

/** Raison pour laquelle un exercice n'est pas faisable : matériel non possédé, ou fente évitée. */
enum class Lock { EQUIPMENT, LUNGE }

/** Filtres et regroupements de la bibliothèque (pur, testé). */
object Catalog {

    /** Une catégorie et ses exercices, dans l'ordre de première apparition (`Object.keys`). */
    data class Group(val category: String, val exercises: List<Exercise>)

    /** Groupe du sélecteur : en recherche, les trois onglets se suivent (« 🔥 Échauffement · Élévation cardio »). */
    data class PickerGroup(val tab: LibTab, val category: String, val exercises: List<Exercise>)

    fun groupByCategory(exercises: List<Exercise>): List<Group> =
        exercises.groupBy { it.cat }.map { (cat, list) -> Group(cat, list) }

    /** Catégories dans l'ordre de première apparition. */
    fun categories(exercises: List<Exercise>): List<String> = exercises.map { it.cat }.distinct()

    /** Onglet d'un exercice : échauffement, étirement, sinon exercice (intégré ou perso). */
    fun tabOf(e: Exercise): LibTab = when (e.flex) {
        FlexKind.WARMUP -> LibTab.WARMUP
        FlexKind.STRETCH -> LibTab.STRETCH
        null -> LibTab.EXOS
    }

    fun forTab(exercises: List<Exercise>, tab: LibTab): List<Exercise> = exercises.filter { tabOf(it) == tab }

    /** `hasEquipment` puis `isLungeBlocked` (le matériel manquant l'emporte, comme `renderLibCard`). */
    fun lockOf(e: Exercise, equipment: Equipment, avoidLunges: Boolean): Lock? = when {
        !equipment.allows(e) -> Lock.EQUIPMENT
        avoidLunges && e.lunge -> Lock.LUNGE
        else -> null
    }

    /**
     * @param query recherche `matchesSearch` (chaque mot, sans accents ni casse).
     * @param onlyAvailable garde seulement ce qui est faisable (matériel, et fentes si [avoidLunges]).
     * @param category null = toutes.
     */
    fun filter(
        exercises: List<Exercise>,
        equipment: Equipment,
        query: String = "",
        onlyAvailable: Boolean = false,
        category: String? = null,
        avoidLunges: Boolean = false,
    ): List<Exercise> = exercises.filter { e ->
        (!onlyAvailable || lockOf(e, equipment, avoidLunges) == null) &&
            (category == null || e.cat == category) &&
            matches(e, query)
    }

    /**
     * Sélecteur (`renderSheet` `addExo`) : sans recherche, l'onglet [tab] seul ; avec une
     * recherche, les trois onglets à la fois, dans l'ordre de `LIB_TABS`. [category] ne
     * s'applique qu'à l'onglet affiché (pas en recherche).
     */
    fun pickerGroups(all: List<Exercise>, tab: LibTab, query: String, category: String? = null): List<PickerGroup> {
        val searching = query.isNotBlank()
        val tabs = if (searching) LibTab.entries else listOf(tab)
        return tabs.flatMap { t ->
            val list = forTab(all, t).filter { (searching || category == null || it.cat == category) && matches(it, query) }
            groupByCategory(list).map { PickerGroup(t, it.category, it.exercises) }
        }
    }

    /**
     * `matchesSearch` : chaque mot tapé doit figurer dans le nom, la catégorie, le niveau ou les
     * muscles (« pompes triceps » trouve les pompes qui travaillent les triceps).
     */
    fun matches(e: Exercise, query: String): Boolean {
        val q = normalize(query).trim()
        if (q.isEmpty()) return true
        val haystack = normalize(listOfNotNull(e.name, e.cat, e.level, e.muscles.joinToString(" ")).filter { it.isNotEmpty() }.joinToString(" "))
        return q.split(WHITESPACE).all { haystack.contains(it) }
    }

    fun normalize(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(DIACRITICS, "").lowercase()

    private val DIACRITICS = Regex("\\p{Mn}+")
    private val WHITESPACE = Regex("\\s+")
}
