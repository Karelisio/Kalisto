package com.karelisio.kalisto.domain

/** Mesure d'un exercice : répétitions ou durée en secondes (`type` du format d'échange). */
enum class ExoType(val code: String) {
    REPS("reps"),
    TIME("time"),
    ;

    companion object {
        /** Comme la PWA : seul "time" donne [TIME], tout le reste [REPS]. */
        fun fromCode(code: String): ExoType = if (code == TIME.code) TIME else REPS
    }
}

/**
 * Séance. [restBetween] : repos entre exercices des toutes premières versions de la PWA,
 * inutilisé mais conservé (et réexporté) pour ne rien perdre.
 */
data class Session(
    val id: String,
    val name: String,
    val restBetween: Double? = null,
    val exos: List<SessionExo>,
)

/** Exercice d'une séance. [value] = champ `val` (répétitions ou secondes). */
data class SessionExo(
    val libId: String,
    val name: String,
    val icon: String,
    val type: ExoType,
    val sets: Int,
    val value: Int,
    val rest: Int,
)

/** Exercice personnalisé (exporté avec `custom: true`). [equip] : clé de [Equipment]. */
data class CustomExo(
    val id: String,
    val name: String,
    val cat: String,
    val type: ExoType,
    val icon: String,
    val sets: Int,
    val value: Int,
    val rest: Int,
    val equip: String? = null,
    val level: String? = null,
    val bandTip: String? = null,
    val muscles: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
)

/**
 * Entrée du suivi. [id] peut être vide ou dupliqué (données PWA) : jamais une clé.
 * [dateISO] est conservé brut, tel que la PWA l'a écrit.
 */
data class Log(
    val id: String,
    val sessionName: String,
    val dateISO: String,
    val exercises: List<LogExo>,
)

data class LogExo(
    val name: String,
    val icon: String,
    val type: ExoType,
    val plannedSets: Int,
    val plannedVal: Int,
    val completed: Boolean,
    val actualSets: Int,
    val actualVal: Int,
)

/** Réglages. [sound] et [vibrate] viennent de la PWA ; [tts] est propre à l'appli native. */
data class Settings(
    val sound: Boolean = true,
    val vibrate: Boolean = true,
    val tts: Boolean = true,
)

data class Equipment(
    val pullupBar: Boolean = false,
    val dipBar: Boolean = false,
    val chair: Boolean = false,
    val bench: Boolean = false,
    val bands: Boolean = false,
)

/**
 * Données de l'appli. Une section `null` est absente (import partiel : comme `applyData`,
 * seules les sections présentes remplacent les données actuelles).
 */
data class AppData(
    val sessions: List<Session>? = null,
    val customExos: List<CustomExo>? = null,
    val settings: Settings? = null,
    val equipment: Equipment? = null,
    val logs: List<Log>? = null,
)
