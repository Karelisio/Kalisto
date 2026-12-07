package com.karelisio.kalisto.domain

/**
 * Exercice tel que l'affichent la bibliothèque, le sélecteur et la fiche conseils :
 * intégré (EXO_LIB, échauffement ou étirement) ou personnalisé ([custom]). [value] = champ
 * `val` par défaut. [sides] : unilatéral ; [lunge] : fente (option « éviter les fentes »).
 * [flex] : mouvement d'échauffement ou étirement de la version material-design (onglets 🔥 / 🧘
 * de la bibliothèque), null pour un exercice (EXO_LIB ou perso).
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
    val sides: Boolean = false,
    val lunge: Boolean = false,
    val flex: FlexKind? = null,
) {
    /** Exercice de séance avec les valeurs par défaut (`toSessionExo` de la version material-design). */
    fun toSessionExo() = SessionExo(
        libId = id, name = name, icon = icon, type = type, sets = sets, value = value, rest = rest, sides = sides,
    )
}

/**
 * Choix « ⏱ Durée / 🔁 Reps » d'un échauffement ajouté à une séance (`data-set-exo-type` de la
 * version material-design) : la durée reprend celle de référence de [source], les répétitions
 * valent [defaultReps] (`FLEX_DEFAULT_REPS`). Même type : inchangé.
 */
fun SessionExo.withFlexType(type: ExoType, source: Exercise?, defaultReps: Int): SessionExo =
    if (this.type == type) {
        this
    } else {
        copy(type = type, value = if (type == ExoType.TIME) source?.value ?: ExoBounds.defaultValue(type) else defaultReps)
    }

fun CustomExo.toExercise() = Exercise(
    id = id, name = name, cat = cat, icon = icon, type = type, sets = sets, value = value, rest = rest,
    muscles = muscles, tips = tips, equip = equip, level = level, bandTip = bandTip, custom = true, sides = sides == true,
)
