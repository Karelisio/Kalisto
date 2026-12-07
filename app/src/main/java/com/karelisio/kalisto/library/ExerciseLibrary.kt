package com.karelisio.kalisto.library

import android.content.Context
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.flex.FlexCatalog
import com.karelisio.kalisto.domain.flex.FlexCounts
import com.karelisio.kalisto.domain.flex.FlexEntry
import com.karelisio.kalisto.domain.toExercise
import com.karelisio.kalisto.exchange.ExchangeMapper
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonObject

/** Exercice intégré, extrait de `EXO_LIB` de la PWA (tools/extract_library.mjs). */
@Serializable
data class LibraryExo(
    val id: String,
    val name: String,
    val cat: String,
    val icon: String,
    val type: String,
    val sets: Int,
    @SerialName("val") val value: Int,
    val rest: Int,
    val muscles: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val equip: String? = null,
    val level: String? = null,
    val bandTip: String? = null,
    val sides: Boolean = false,
    val lunge: Boolean = false,
) {
    fun toExercise() = Exercise(
        id = id, name = name, cat = cat, icon = icon, type = ExoType.fromCode(type), sets = sets, value = value,
        rest = rest, muscles = muscles, tips = tips, equip = equip, level = level, bandTip = bandTip,
        sides = sides, lunge = lunge,
    )
}

/**
 * Mouvement d'échauffement (`WARMUP_LIB`, ids `w_…`) ou étirement (`STRETCH_LIB`, ids `s_…`)
 * de la version material-design : une durée de référence ([value] secondes), sans séries.
 * [cat] : clé de catégorie (`raise`, `upper`…), libellée par `warmupCats` / `stretchCats`.
 */
@Serializable
data class FlexExo(
    val id: String,
    val name: String,
    val icon: String,
    val cat: String,
    @SerialName("val") val value: Int,
    val muscles: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val sides: Boolean = false,
    val lunge: Boolean = false,
    val equip: String? = null,
) {
    fun toEntry() = FlexEntry(
        id = id, name = name, icon = icon, cat = cat, value = value, muscles = muscles, sides = sides, lunge = lunge, equip = equip,
    )
}

/** Nombre de mouvements retenus par l'échauffement / les étirements automatiques (`FLEX_PLAN`). */
@Serializable
data class FlexPlan(val raise: Int, val mobilise: Int, val potentiate: Int, val stretches: Int) {
    fun toCounts() = FlexCounts(raise = raise, mobilise = mobilise, potentiate = potentiate, stretches = stretches)
}

/** Séries et repos d'un échauffement / étirement ajouté à une séance (`FLEX_SESSION_DEFAULTS`). */
@Serializable
data class FlexDefaults(val sets: Int, val rest: Int)

/** Sonorité des bips (`SOUND_PROFILES`) : transposition, forme d'onde et gain. */
@Serializable
data class SoundProfileSpec(val label: String, val ratio: Double, val wave: String, val gain: Double)

/** Contenu brut de `assets/library.json` (champs material-design facultatifs). */
@Serializable
private data class LibraryFile(
    val exoLib: List<LibraryExo>,
    val warmupCats: Map<String, String> = emptyMap(),
    val warmupLib: List<FlexExo> = emptyList(),
    val stretchCats: Map<String, String> = emptyMap(),
    val stretchLib: List<FlexExo> = emptyList(),
    val flexPlan: Map<String, FlexPlan> = emptyMap(),
    val flexRest: Map<String, Int> = emptyMap(),
    val sideSwitchSec: Int = 5,
    val flexSessionDefaults: Map<String, FlexDefaults> = emptyMap(),
    val flexDefaultReps: Int = 10,
    val muscleOptions: List<String> = emptyList(),
    val customCatOptions: List<String> = emptyList(),
    val feelingLabels: Map<String, String> = emptyMap(),
    val soundProfiles: Map<String, SoundProfileSpec> = emptyMap(),
    val genericTips: List<String>,
    val equipmentLabels: Map<String, String>,
    val equipmentNotes: Map<String, String>,
    val defaultSessions: JsonArray,
)

/**
 * Bibliothèque intégrée de la version material-design : exercices (43), échauffement (30) et
 * étirements (20), conseils génériques, libellés, réglages de référence et séances semées au
 * premier lancement (identiques à `defaultSessions()` de la PWA).
 */
class ExerciseLibrary private constructor(private val file: LibraryFile, val defaultSessions: List<Session>) {

    val exercises: List<LibraryExo> get() = file.exoLib
    val warmup: List<FlexExo> get() = file.warmupLib
    val stretches: List<FlexExo> get() = file.stretchLib

    /** Clé de catégorie → libellé, dans l'ordre de la PWA. */
    val warmupCats: Map<String, String> get() = file.warmupCats
    val stretchCats: Map<String, String> get() = file.stretchCats
    val flexPlan: Map<String, FlexPlan> get() = file.flexPlan
    val flexRest: Map<String, Int> get() = file.flexRest
    val sideSwitchSec: Int get() = file.sideSwitchSec
    val flexSessionDefaults: Map<String, FlexDefaults> get() = file.flexSessionDefaults
    val flexDefaultReps: Int get() = file.flexDefaultReps
    val muscleOptions: List<String> get() = file.muscleOptions
    val customCatOptions: List<String> get() = file.customCatOptions
    val feelingLabels: Map<String, String> get() = file.feelingLabels
    val soundProfiles: Map<String, SoundProfileSpec> get() = file.soundProfiles
    val genericTips: List<String> get() = file.genericTips

    /** Clé d'équipement → libellé, dans l'ordre de la PWA. */
    val equipmentLabels: Map<String, String> get() = file.equipmentLabels
    val equipmentNotes: Map<String, String> get() = file.equipmentNotes

    val exerciseIds: List<String> = exercises.map { it.id }

    /** Échauffement et étirements automatiques (`FLEX_PLAN`, `FLEX_REST`), valeurs de la PWA par défaut. */
    val flexCatalog: FlexCatalog by lazy {
        val d = FlexCatalog(emptyList(), emptyList())
        FlexCatalog(
            warmup = warmup.map { it.toEntry() },
            stretches = stretches.map { it.toEntry() },
            short = flexPlan["short"]?.toCounts() ?: d.short,
            long = flexPlan["long"]?.toCounts() ?: d.long,
            warmupRest = flexRest[WARMUP] ?: d.warmupRest,
            stretchRest = flexRest[STRETCH] ?: d.stretchRest,
        )
    }

    /**
     * Ids interdits aux exercices perso (`uniqueIds`) : EXO_LIB, échauffement et étirements,
     * pour qu'un `libId` de séance désigne toujours un seul exercice.
     */
    val reservedIds: List<String> = exerciseIds + warmup.map { it.id } + stretches.map { it.id }

    fun exercise(id: String): LibraryExo? = exercises.firstOrNull { it.id == id }

    /** Exercices intégrés au format d'affichage. */
    val builtIn: List<Exercise> = exercises.map { it.toExercise() }

    /**
     * Échauffement puis étirements au format d'affichage, avec les séries et le repos d'un
     * ajout à une séance (`toSessionExo` : durée, FLEX_SESSION_DEFAULTS). Catégorie = libellé.
     */
    val flexExercises: List<Exercise> =
        warmup.map { flexExercise(it, warmupCats, WARMUP) } + stretches.map { flexExercise(it, stretchCats, STRETCH) }

    private fun flexExercise(e: FlexExo, cats: Map<String, String>, kind: String): Exercise {
        val d = flexSessionDefaults[kind] ?: FlexDefaults(sets = 1, rest = 0)
        return Exercise(
            id = e.id, name = e.name, cat = cats[e.cat] ?: e.cat, icon = e.icon, type = ExoType.TIME,
            sets = d.sets, value = e.value, rest = d.rest, muscles = e.muscles, tips = e.tips, equip = e.equip,
            sides = e.sides, lunge = e.lunge, flex = if (kind == WARMUP) FlexKind.WARMUP else FlexKind.STRETCH,
        )
    }

    /** `allExoLibrary()` : intégrés puis exercices perso, dans cet ordre (listes, filtres). */
    fun catalog(customExos: List<CustomExo>): List<Exercise> = builtIn + customExos.map { it.toExercise() }

    /**
     * Tout ce qu'un `libId` peut désigner (`getExoById`) : [catalog] puis échauffement et
     * étirements, pour retrouver nom, emoji, muscles et conseils d'un `w_…` / `s_…`.
     */
    fun lookup(customExos: List<CustomExo>): List<Exercise> = catalog(customExos) + flexExercises

    companion object {
        const val ASSET = "library.json"
        private const val WARMUP = "warmup"
        private const val STRETCH = "stretch"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): ExerciseLibrary {
            val file = json.decodeFromString<LibraryFile>(text)
            return ExerciseLibrary(file, file.defaultSessions.map { ExchangeMapper.sessionFromJson(it.jsonObject) })
        }

        fun fromAssets(context: Context): ExerciseLibrary =
            context.assets.open(ASSET).bufferedReader().use { parse(it.readText()) }
    }
}
