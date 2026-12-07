package com.karelisio.kalisto.library

import android.content.Context
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.Session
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
) {
    fun toExercise() = Exercise(
        id = id, name = name, cat = cat, icon = icon, type = ExoType.fromCode(type), sets = sets, value = value,
        rest = rest, muscles = muscles, tips = tips, equip = equip, level = level, bandTip = bandTip,
    )
}

/** Contenu brut de `assets/library.json`. */
@Serializable
private data class LibraryFile(
    val exoLib: List<LibraryExo>,
    val genericTips: List<String>,
    val equipmentLabels: Map<String, String>,
    val equipmentNotes: Map<String, String>,
    val defaultSessions: JsonArray,
)

/**
 * Bibliothèque intégrée : exercices, conseils génériques, libellés d'équipement et
 * séances semées au premier lancement (identiques à `defaultSessions()` de la PWA).
 */
class ExerciseLibrary(
    val exercises: List<LibraryExo>,
    val genericTips: List<String>,
    /** Clé d'équipement → libellé, dans l'ordre de la PWA. */
    val equipmentLabels: Map<String, String>,
    val equipmentNotes: Map<String, String>,
    val defaultSessions: List<Session>,
) {
    val exerciseIds: List<String> = exercises.map { it.id }

    fun exercise(id: String): LibraryExo? = exercises.firstOrNull { it.id == id }

    /** Exercices intégrés au format d'affichage. */
    val builtIn: List<Exercise> = exercises.map { it.toExercise() }

    /** `allExoLibrary()` : intégrés puis exercices perso, dans cet ordre. */
    fun catalog(customExos: List<CustomExo>): List<Exercise> = builtIn + customExos.map { it.toExercise() }

    companion object {
        const val ASSET = "library.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): ExerciseLibrary {
            val file = json.decodeFromString<LibraryFile>(text)
            return ExerciseLibrary(
                exercises = file.exoLib,
                genericTips = file.genericTips,
                equipmentLabels = file.equipmentLabels,
                equipmentNotes = file.equipmentNotes,
                defaultSessions = file.defaultSessions.map { ExchangeMapper.sessionFromJson(it.jsonObject) },
            )
        }

        fun fromAssets(context: Context): ExerciseLibrary =
            context.assets.open(ASSET).bufferedReader().use { parse(it.readText()) }
    }
}
