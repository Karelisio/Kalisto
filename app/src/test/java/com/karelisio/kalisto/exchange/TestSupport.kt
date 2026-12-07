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

    fun clean(newId: (String) -> String = Clean::uid) = Clean(library.exerciseIds, newId)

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

    /** Ids des séances et exercices perso : uniques, et jamais ceux d'EXO_LIB pour les perso. */
    fun assertIdsUnique(clean: JsonObject) {
        clean[Clean.SESSIONS]?.jsonArray?.let { list ->
            val ids = list.map { it.jsonObject.getValue("id").jsonPrimitive.content }
            assertEquals("ids de séances uniques", ids.size, ids.toSet().size)
        }
        clean[Clean.CUSTOM_EXOS]?.jsonArray?.let { list ->
            val ids = list.map { it.jsonObject.getValue("id").jsonPrimitive.content }
            assertEquals("ids d'exercices perso uniques", ids.size, ids.toSet().size)
            ids.forEach { assertFalse("id perso $it pris par EXO_LIB", it in library.exerciseIds) }
        }
    }

    const val REGEN = "@@regen:"
}
