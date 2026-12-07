package com.karelisio.kalisto.exchange

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Tests différentiels JS ↔ Kotlin : les goldens sont les sorties du VRAI cleanData de la PWA
 * (tools/gen_golden.mjs), comparées ici à celles du port Kotlin.
 */
class GoldenCleanTest {

    @Test
    fun `cleanData strict et non strict identiques a la PWA`() {
        val cases = TestSupport.resourceJson("/golden/clean_cases.json").jsonObject.getValue("cases").jsonArray
        assertTrue(cases.size > 50)
        val failures = mutableListOf<String>()
        cases.forEach { c ->
            val case = c.jsonObject
            val name = case.getValue("name").jsonPrimitive.content
            val input = case.getValue("input").jsonPrimitive.content
            for (mode in listOf("strict", "lenient")) {
                val expected = case[mode] as? JsonObject ?: continue
                try {
                    check(input, mode == "strict", expected)
                } catch (e: AssertionError) {
                    failures += "$name ($mode) : ${e.message}"
                }
            }
        }
        if (failures.isNotEmpty()) fail(failures.joinToString("\n"))
    }

    private fun check(input: String, strict: Boolean, expected: JsonObject) {
        val parsed: JsonElement = try {
            JsonText.parse(input)
        } catch (e: ImportException) {
            assertEquals("refus de lecture attendu", true, expected["parseError"]?.jsonPrimitive?.booleanOrNull)
            assertEquals(JsonText.UNREADABLE, e.message)
            return
        }
        if (expected["parseError"] != null) fail("JSON.parse refuse ce texte, Kotlin l'accepte")
        val actual = try {
            TestSupport.clean().cleanData(parsed, strict)
        } catch (e: ImportException) {
            assertEquals("message d'erreur", expected["error"]?.jsonPrimitive?.content, e.message)
            return
        }
        val ok = expected["ok"] ?: throw AssertionError("erreur attendue : ${expected["error"]}, Kotlin accepte")
        TestSupport.assertJsonEquals(ok, actual)
        TestSupport.assertIdsUnique(actual)
    }

    @Test
    fun `primitives cleanInt cleanText cleanIcon identiques a la PWA`() {
        val cases = TestSupport.resourceJson("/golden/primitives.json").jsonObject.getValue("cases").jsonArray
        val failures = mutableListOf<String>()
        cases.forEach { c ->
            val case = c.jsonObject
            val fn = case.getValue("fn").jsonPrimitive.content
            val input = case.getValue("input").jsonPrimitive.content
            val v = JsonText.parse(input)
            val expected = case.getValue("result").jsonPrimitive
            val actual: String = when (fn) {
                "cleanInt" -> Clean.cleanInt(
                    v, case.getValue("def").jsonPrimitive.int, case.getValue("min").jsonPrimitive.int,
                    case.getValue("max").jsonPrimitive.int,
                ).toString()
                "cleanText" -> Clean.cleanText(v, case.getValue("max").jsonPrimitive.int)
                "cleanIcon" -> Clean.cleanIcon(v)
                else -> error(fn)
            }
            val same = if (fn == "cleanInt") expected.content.toDouble() == actual.toDouble() else expected.content == actual
            if (!same) failures += "$fn($input) : attendu « ${expected.content} », obtenu « $actual »"
        }
        if (failures.isNotEmpty()) fail(failures.joinToString("\n"))
    }
}
