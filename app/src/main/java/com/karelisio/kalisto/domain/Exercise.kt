package com.karelisio.kalisto.domain

/**
 * Exercice tel que l'affichent la bibliothèque, le sélecteur et la fiche conseils :
 * intégré (EXO_LIB) ou personnalisé ([custom]). [value] = champ `val` par défaut.
 */
data class Exercise(
    val id: String,
    val name: String,
    val cat: String,
    val icon: String,
    val type: ExoType,
    val sets: Int,
    val value: Int,
    val rest: Int,
    val muscles: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val equip: String? = null,
    val level: String? = null,
    val bandTip: String? = null,
    val custom: Boolean = false,
) {
    /** Exercice de séance avec les valeurs par défaut (`data-pick-exo` de la PWA). */
    fun toSessionExo() = SessionExo(libId = id, name = name, icon = icon, type = type, sets = sets, value = value, rest = rest)
}

fun CustomExo.toExercise() = Exercise(
    id = id, name = name, cat = cat, icon = icon, type = type, sets = sets, value = value, rest = rest,
    muscles = muscles, tips = tips, equip = equip, level = level, bandTip = bandTip, custom = true,
)
