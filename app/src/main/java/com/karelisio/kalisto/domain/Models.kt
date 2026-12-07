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

/**
 * Exercice d'une séance. [value] = champ `val` (répétitions ou secondes).
 * [sides] (version material-design) : exercice unilatéral, un côté puis l'autre ; null =
 * clé absente (séances de la PWA web et séances par défaut), réexportée telle quelle.
 * [meta] : mouvement d'échauffement / étirement ajouté automatiquement au démarrage (copie de
 * séance du lecteur seulement, jamais enregistré ni exporté) ; [libId] = id `w_…` / `s_…`.
 */
data class SessionExo(
    val libId: String,
    val name: String,
    val icon: String,
    val type: ExoType,
    val sets: Int,
    val value: Int,
    val rest: Int,
    val sides: Boolean? = null,
    val meta: FlexKind? = null,
)

/** Échauffement ou étirement automatique (`meta` des exercices ajoutés par `startSession`). */
enum class FlexKind(val code: String) {
    WARMUP("warmup"),
    STRETCH("stretch"),
}

/**
 * Exercice personnalisé (exporté avec `custom: true`). [equip] : clé de [Equipment].
 * [sides] : unilatéral (material-design), null = clé absente.
 */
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
    val sides: Boolean? = null,
)

/** Ressenti du bilan (`feeling` de la version material-design). */
enum class Feeling(val code: String) {
    EASY("easy"),
    GOOD("good"),
    HARD("hard"),
    ;

    companion object {
        fun fromCode(code: String?): Feeling? = entries.firstOrNull { it.code == code }
    }
}

/**
 * Bilan de la version material-design : ressenti (null = non renseigné) et note libre
 * (vide = aucune). Absent ([Log.review] null) pour une entrée au format de la PWA web.
 */
data class LogReview(val feeling: Feeling? = null, val note: String = "")

/**
 * Entrée du suivi. [id] peut être vide ou dupliqué (données PWA) : jamais une clé.
 * [dateISO] est conservé brut, tel que la PWA l'a écrit. [review] : clés `feeling` et `note`
 * (material-design), null si absentes.
 */
data class Log(
    val id: String,
    val sessionName: String,
    val dateISO: String,
    val exercises: List<LogExo>,
    val review: LogReview? = null,
)

/**
 * Exercice d'une entrée du suivi, aux deux formats :
 * - PWA web (et anciennes entrées material-design) : [actualSets] / [actualVal] réalisés ;
 * - material-design : [reps] = réalisé série par série (répétitions ou secondes) si le bilan a
 *   été détaillé, sinon `null` (fait comme prévu) ; pas d'actualSets/actualVal.
 *
 * [hasReps] distingue `reps: null` (format material-design) de l'absence de la clé (format
 * web) : les deux sont réexportés tels quels. [actualSets]/[actualVal] null = clés absentes.
 */
data class LogExo(
    val name: String,
    val icon: String,
    val type: ExoType,
    val plannedSets: Int,
    val plannedVal: Int,
    val completed: Boolean,
    val actualSets: Int? = null,
    val actualVal: Int? = null,
    val reps: List<Int>? = null,
    val hasReps: Boolean = reps != null,
) {
    /** Séries réalisées : détail par série (séries non nulles), sinon réel, sinon objectif si fait. */
    val doneSets: Int
        get() = when {
            reps != null -> reps.count { it > 0 }
            actualSets != null -> actualSets
            completed -> plannedSets
            else -> 0
        }

    /** Meilleure série (répétitions ou secondes), selon la même priorité que [doneSets]. */
    val bestValue: Int
        get() = when {
            reps != null -> reps.maxOrNull() ?: 0
            actualVal != null -> actualVal
            completed -> plannedVal
            else -> 0
        }
}

/** Sonorité des bips (`soundProfile` de la version material-design). */
enum class SoundProfile(val code: String) {
    CLASSIC("classic"),
    LOW("low"),
    HIGH("high"),
    SOFT("soft"),
    SHARP("sharp"),
    ;

    companion object {
        fun fromCode(code: String?): SoundProfile = entries.firstOrNull { it.code == code } ?: CLASSIC
    }
}

/** Thème choisi (`theme` de la version material-design). */
enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    /** `resolvedTheme` : thème sombre ou non, selon le choix et le réglage du système. */
    fun isDark(systemDark: Boolean): Boolean = when (this) {
        LIGHT -> false
        DARK -> true
        SYSTEM -> systemDark
    }

    companion object {
        fun fromCode(code: String?): ThemeMode = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

/** Durée de l'échauffement et des étirements automatiques (`warmupMode`). */
enum class WarmupMode(val code: String) {
    SHORT("short"),
    LONG("long"),
    ;

    companion object {
        fun fromCode(code: String?): WarmupMode = entries.firstOrNull { it.code == code } ?: SHORT
    }
}

/**
 * Réglages. [sound] et [vibrate] viennent de la PWA web ; [soundProfile] à [avoidLunges] de la
 * version material-design (valeurs par défaut identiques aux siennes) ; [tts] est propre à
 * l'appli native.
 */
data class Settings(
    val sound: Boolean = true,
    val vibrate: Boolean = true,
    val soundProfile: SoundProfile = SoundProfile.CLASSIC,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val warmup: Boolean = true,
    val warmupMode: WarmupMode = WarmupMode.SHORT,
    val avoidLunges: Boolean = false,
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
 *
 * [absentSettings] : réglages material-design (`soundProfile`…) absents d'un import — un
 * export de la PWA web ne porte que sound/vibrate — dont la valeur actuelle est gardée.
 */
data class AppData(
    val sessions: List<Session>? = null,
    val customExos: List<CustomExo>? = null,
    val settings: Settings? = null,
    val equipment: Equipment? = null,
    val logs: List<Log>? = null,
    val absentSettings: Set<String> = emptySet(),
)
