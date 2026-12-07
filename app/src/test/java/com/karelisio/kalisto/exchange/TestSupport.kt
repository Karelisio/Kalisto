package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.library.ExerciseLibrary
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import java.io.File

/** Outils communs des tests d'échange (ressources, comparaison de JSON). */
object TestSupport {

    /** Répertoire du module : dossier de travail des tests unitaires Gradle. */
    private val moduleDir = File(".").absoluteFile

    val library: ExerciseLibrary by lazy {
        ExerciseLibrary.parse(File(moduleDir, "src/main/assets/library.json").readText())
    }

    fun clean(newId: (String) -> String = Clean::uid) = Clean(library.reservedIds, library.muscleOptions, newId)

    fun format() = ExchangeFormat(clean())

    fun resource(path: String): String =
        requireNotNull(TestSupport::class.java.getResource(path)) { "ressource absente : $path" }.readText()

    fun resourceJson(path: String): JsonElement = Json.parseToJsonElement(resource(path))

    fun sourceFile(path: String) = File(moduleDir, "src/test/resources/$path")

    /** Mise à jour des goldens produits par Kotlin : `-Pkalisto.updateGolden=true`. */
    val updateGolden: Boolean get() = System.getProperty("kalisto.updateGolden") == "true"

    /**
     * Égalité stricte de deux arbres JSON : même ordre des clés, mêmes types, nombres comparés
     * par valeur (30 et 30.0). Dans [expected], un id « @@regen:<préfixe> » (golden JS) accepte
     * tout id régénéré de ce préfixe.
     */
    fun assertJsonEquals(expected: JsonElement, actual: JsonElement, path: String = "$") {
        when (expected) {
            is JsonObject -> {
                if (actual !is JsonObject) fail("$path : objet attendu, reçu $actual")
                actual as JsonObject
                assertEquals("$path : clés (ordre compris)", expected.keys.toList(), actual.keys.toList())
                expected.forEach { (k, v) -> assertJsonEquals(v, actual.getValue(k), "$path.$k") }
            }
            is JsonArray -> {
                if (actual !is JsonArray) fail("$path : liste attendue, reçu $actual")
                actual as JsonArray
                assertEquals("$path : taille", expected.size, actual.size)
                expected.forEachIndexed { i, v -> assertJsonEquals(v, actual[i], "$path[$i]") }
            }
            is JsonNull -> assertEquals(path, JsonNull, actual)
            is JsonPrimitive -> {
                if (actual !is JsonPrimitive || actual is JsonNull) fail("$path : primitive attendue, reçu $actual")
                actual as JsonPrimitive
                val regen = expected.isString && expected.content.startsWith(REGEN)
                when {
                    regen -> {
                        val prefix = expected.content.removePrefix(REGEN)
                        assertTrue("$path : id régénéré « ${actual.content} » sans préfixe $prefix",
                            actual.isString && actual.content.startsWith(prefix) && actual.content.length > prefix.length)
                    }
                    expected.isString -> {
                        assertTrue("$path : chaîne attendue, reçu $actual", actual.isString)
                        assertEquals(path, expected.content, actual.content)
                    }
                    JsonText.isBoolean(expected) -> assertEquals(path, expected.content, actual.content)
                    else -> {
                        assertTrue("$path : nombre attendu, reçu $actual", JsonText.isNumber(actual))
                        assertEquals(path, expected.content.toDouble(), actual.content.toDouble(), 0.0)
                    }
                }
            }
        }
    }

    /**
     * Rien de perdu : chaque clé de [expected] existe dans [actual] avec la même valeur
     * (récursivement : listes de même taille, objets inclus), et les clés communes y sont dans
     * le même ordre relatif ; [actual] peut porter des clés en plus. Les chemins de [ignored]
     * (ex. `$.settings.lastSeenBuild`) ne sont pas exigés.
     * @return le nombre de valeurs feuilles comparées.
     */
    fun assertJsonContains(expected: JsonElement, actual: JsonElement, path: String = "$", ignored: Set<String> = emptySet()): Int {
        return when (expected) {
            is JsonObject -> {
                if (actual !is JsonObject) fail("$path : objet attendu, reçu $actual")
                actual as JsonObject
                val keys = expected.keys.filter { "$path.$it" !in ignored }
                keys.forEach { k -> assertTrue("$path.$k : clé perdue", k in actual) }
                assertEquals("$path : ordre relatif des clés", keys, actual.keys.filter { it in keys })
                keys.sumOf { k -> assertJsonContains(expected.getValue(k), actual.getValue(k), "$path.$k", ignored) }
            }
            is JsonArray -> {
                if (actual !is JsonArray) fail("$path : liste attendue, reçu $actual")
                actual as JsonArray
                assertEquals("$path : taille", expected.size, actual.size)
                expected.indices.sumOf { i -> assertJsonContains(expected[i], actual[i], "$path[$i]", ignored) }
            }
            else -> {
                assertJsonEquals(expected, actual, path)
                1
            }
        }
    }

    /**
     * Ce que le cleanData de la PWA main garde d'un export déjà propre (sur-ensemble
     * material-design) : sans `sides`, `reps`, `feeling`, `note` ni réglages material-design ;
     * `actualSets`/`actualVal` à 0 quand absents ; muscles des exercices perso limités à 12.
     */
    fun mainPwaView(export: JsonObject): JsonObject {
        fun JsonElement.objects(f: (JsonObject) -> JsonObject) = JsonArray(jsonArray.map { f(it.jsonObject) })
        fun JsonObject.without(vararg keys: String) = JsonObject(filterKeys { it !in keys })
        val out = linkedMapOf<String, JsonElement>()
        export["sessions"]?.let { v ->
            out["sessions"] = v.objects { s -> JsonObject(s + ("exos" to s.getValue("exos").objects { it.without(Clean.SIDES) })) }
        }
        export["customExos"]?.let { v ->
            out["customExos"] = v.objects { e ->
                val muscles = e["muscles"]?.jsonArray
                val x = e.without(Clean.SIDES)
                if (muscles == null || muscles.size <= 12) x else JsonObject(x + ("muscles" to JsonArray(muscles.take(12))))
            }
        }
        export["logs"]?.let { v ->
            out["logs"] = v.objects { l ->
                val exercises = l.getValue("exercises").objects { e ->
                    val base = e.without(Clean.REPS, Clean.ACTUAL_SETS, Clean.ACTUAL_VAL)
                    JsonObject(base + (Clean.ACTUAL_SETS to (e[Clean.ACTUAL_SETS] ?: JsonPrimitive(0))) + (Clean.ACTUAL_VAL to (e[Clean.ACTUAL_VAL] ?: JsonPrimitive(0))))
                }
                JsonObject(l.without(Clean.FEELING, Clean.NOTE) + ("exercises" to exercises))
            }
        }
        export["settings"]?.let { v -> out["settings"] = JsonObject(v.jsonObject.filterKeys { it == "sound" || it == "vibrate" }) }
        export["equipment"]?.let { out["equipment"] = it }
        return JsonObject(out)
    }

    /** Ids des séances et exercices perso : uniques, et jamais un id réservé pour les perso. */
    fun assertIdsUnique(clean: JsonObject) {
        clean[Clean.SESSIONS]?.jsonArray?.let { list ->
            val ids = list.map { it.jsonObject.getValue("id").jsonPrimitive.content }
            assertEquals("ids de séances uniques", ids.size, ids.toSet().size)
        }
        clean[Clean.CUSTOM_EXOS]?.jsonArray?.let { list ->
            val ids = list.map { it.jsonObject.getValue("id").jsonPrimitive.content }
            assertEquals("ids d'exercices perso uniques", ids.size, ids.toSet().size)
            ids.forEach { assertFalse("id perso $it réservé (EXO_LIB, échauffement, étirements)", it in library.reservedIds) }
        }
    }

    const val REGEN = "@@regen:"
}
