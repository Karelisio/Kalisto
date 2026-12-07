package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.domain.ExoType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Règles de validation à l'import (strict) et à la relecture (non strict). */
class CleanRulesTest {

    private val format = TestSupport.format()

    private fun cleanStrict(json: String): JsonObject = TestSupport.clean().cleanData(JsonText.parse(json), strict = true)
    private fun cleanLenient(json: String): JsonObject = TestSupport.clean().cleanData(JsonText.parse(json), strict = false)

    private fun refused(json: String): String = try {
        format.parseImport(json)
        fail("import accepté à tort")
        ""
    } catch (e: ImportException) {
        e.message.orEmpty()
    }

    // ---------- b. Vieux format ----------

    @Test
    fun `vieux format avec restBetween conserve et reexporte`() {
        val old = """{"sessions":[{"id":"s_1","name":"Ma séance","restBetween":30,"exos":[{"name":"Pompes","sets":3,"val":10,"rest":60}]},
            {"id":"s_2","name":"Autre","restBetween":12.5,"exos":[{"name":"Squats"}]}]}"""
        val data = format.parseImport(old).data
        assertEquals(30.0, data.sessions!![0].restBetween)
        assertEquals(12.5, data.sessions[1].restBetween)
        val export = format.exportJson(data.copy(customExos = emptyList(), logs = emptyList()), NativeDataset.EXPORTED_AT)
        val sessions = export.getValue("sessions").jsonArray
        assertEquals("30", sessions[0].jsonObject.getValue("restBetween").toString())
        assertEquals("12.5", sessions[1].jsonObject.getValue("restBetween").toString())
        assertEquals(listOf("id", "name", "restBetween", "exos"), sessions[0].jsonObject.keys.toList())
    }

    // ---------- c. Champs manquants ou invalides ----------

    @Test
    fun `strict refuse tout en nommant le premier element fautif`() {
        val ok = """{"id":"s_a","exos":[{"name":"A"}]}"""
        assertEquals("séance n°2 : aucun exercice", refused("""{"sessions":[$ok,{"id":"s_b","exos":[]}]}"""))
        assertEquals("séance n°2 : liste d'exercices manquante", refused("""{"sessions":[$ok,{"name":"B"}]}"""))
        assertEquals("séance n°1 : exercice n°2 : nom manquant", refused("""{"sessions":[{"exos":[{"name":"A"},{"sets":3}]}]}"""))
        assertEquals("entrée du suivi n°1 : liste d'exercices manquante", refused("""{"logs":[{"id":"l"}]}"""))
        assertEquals("exercice personnalisé n°1 : format illisible", refused("""{"customExos":[null]}"""))
        assertEquals("« sessions » doit être une liste", refused("""{"sessions":{}}"""))
        assertEquals("« settings » doit être un objet", refused("""{"settings":true}"""))
        assertEquals(Clean.NO_DATA, refused("""{"app":"calisthenie-maison"}"""))
        assertEquals(JsonText.UNREADABLE, refused("""{"sessions":[}"""))
        assertEquals(JsonText.UNREADABLE, refused("pas du json"))
        assertEquals(ExchangeFormat.EMPTY, refused("  \n "))
    }

    @Test
    fun `non strict ignore l element fautif`() {
        val out = cleanLenient(
            """{"sessions":[{"id":"s_a","exos":[{"name":"A"}]},{"id":"s_b","exos":[]},null,{"id":"s_c","exos":[null,{"name":"C"}]}],
               "logs":[{"id":"l1","exercises":[]},{"id":"l2"},7]}""",
        )
        val sessions = out.getValue("sessions").jsonArray.map { it.jsonObject }
        assertEquals(listOf("s_a", "s_c"), sessions.map { it.getValue("id").jsonPrimitive.content })
        assertEquals(1, sessions[1].getValue("exos").jsonArray.size)
        assertEquals(1, out.getValue("logs").jsonArray.size)
    }

    @Test
    fun `bornes appliquees`() {
        val exos = listOf(
            """{"name":"a","sets":0}""", """{"name":"b","sets":150}""", """{"name":"c","val":"12"}""",
            """{"name":"d","rest":-5}""", """{"name":"e","rest":2.5}""", """{"name":"f","sets":"abc","val":0,"rest":99999}""",
            """{"name":"g","type":"time"}""", """{"name":"h","sets":2.5,"val":-2.5}""",
        )
        val s = format.parseImport("""{"sessions":[{"id":"s_b","exos":[${exos.joinToString(",")}]}]}""").data.sessions!![0].exos
        assertEquals(1, s[0].sets)
        assertEquals(99, s[1].sets)
        assertEquals(12, s[2].value)
        assertEquals(0, s[3].rest)
        assertEquals(3, s[4].rest)
        assertEquals(3, s[5].sets)
        assertEquals(1, s[5].value)
        assertEquals(3600, s[5].rest)
        assertEquals(ExoType.TIME, s[6].type)
        assertEquals(30, s[6].value)
        assertEquals(45, s[6].rest)
        assertEquals("⭐", s[6].icon)
        assertEquals(3, s[7].sets) // Math.round(2.5) = 3
        assertEquals(1, s[7].value) // Math.round(-2.5) = -2, borné à 1
    }

    // ---------- d. Doublons d'ids ----------

    @Test
    fun `ids en double regeneres avec le bon prefixe sans rien perdre`() {
        val out = cleanStrict(
            """{"sessions":[{"id":"s_x","name":"Un","exos":[{"name":"A"}]},{"id":"s_x","name":"Deux","exos":[{"name":"A"}]},
               {"name":"Trois","exos":[{"name":"A"}]}],
               "customExos":[{"id":"pushup","name":"Collision"},{"id":"custom_1","name":"Un"},{"id":"custom_1","name":"Deux"},{"name":"Sans id"}]}""",
        )
        val sessions = out.getValue("sessions").jsonArray.map { it.jsonObject }
        assertEquals(listOf("Un", "Deux", "Trois"), sessions.map { it.getValue("name").jsonPrimitive.content })
        val sIds = sessions.map { it.getValue("id").jsonPrimitive.content }
        assertEquals("s_x", sIds[0])
        assertTrue(sIds.drop(1).all { it.startsWith("s_") && it != "s_x" })
        assertEquals(3, sIds.toSet().size)

        val customs = out.getValue("customExos").jsonArray.map { it.jsonObject }
        assertEquals(listOf("Collision", "Un", "Deux", "Sans id"), customs.map { it.getValue("name").jsonPrimitive.content })
        val cIds = customs.map { it.getValue("id").jsonPrimitive.content }
        assertTrue(cIds[0].startsWith("custom_"))
        assertEquals("custom_1", cIds[1])
        assertTrue(cIds[2].startsWith("custom_") && cIds[2] != "custom_1")
        assertTrue(cIds[3].startsWith("custom_"))
        assertEquals(4, cIds.toSet().size)
        cIds.forEach { assertFalse(it in TestSupport.library.exerciseIds) }
        TestSupport.assertIdsUnique(out)
    }

    @Test
    fun `uid au format de la PWA`() {
        val id = Clean.uid("s_")
        assertTrue(id, Regex("s_[0-9a-z]{8,}[0-9a-z]{6}").matches(id))
        // Générateur injecté qui renvoie d'abord un id déjà pris : retiré au sort à nouveau.
        val ids = ArrayDeque(listOf("s_a", "s_b"))
        val clean = Clean(emptyList()) { ids.removeFirst() }
        assertEquals(listOf("s_a", "s_b"), clean.uniqueIdStrings(listOf("s_a", ""), "s_", emptyList()))
    }

    // ---------- e. Volumes ----------

    @Test
    fun `5000 entrees de suivi importees dans l ordre en un temps raisonnable`() {
        val logs = (0 until 5000).joinToString(",") { i ->
            """{"id":"log_$i","sessionName":"Séance $i","dateISO":"2026-01-01T00:00:00.000Z",
               "exercises":[{"name":"Pompes","icon":"💪","type":"reps","plannedSets":3,"plannedVal":12,"completed":true,"actualSets":3,"actualVal":12}]}"""
        }
        val start = System.nanoTime()
        val preview = format.parseImport("""{"logs":[$logs]}""")
        val ms = (System.nanoTime() - start) / 1_000_000
        assertEquals((0 until 5000).map { "log_$it" }, preview.data.logs!!.map { it.id })
        assertEquals("5000 entrées de suivi", preview.summary)
        assertTrue("import trop lent : $ms ms", ms < 10_000)
    }

    @Test
    fun `20001 entrees de suivi refusees`() {
        val logs = (0 until 20001).joinToString(",") { """{"exercises":[]}""" }
        assertEquals("trop d'éléments dans « logs » (20001, maximum 20000)", refused("""{"logs":[$logs]}"""))
        // La limite ne s'applique qu'à l'import : la relecture garde tout.
        assertEquals(20001, cleanLenient("""{"logs":[$logs]}""").getValue("logs").jsonArray.size)
    }

    // ---------- Résumé ----------

    @Test
    fun `resume en francais avec accords`() {
        assertEquals(
            "1 séance, 1 exercice perso, 1 entrée de suivi",
            format.parseImport(
                """{"sessions":[{"exos":[{"name":"A"}]}],"customExos":[{"name":"B"}],"logs":[{"exercises":[]}]}""",
            ).summary,
        )
        assertEquals("0 séance, 2 entrées de suivi", format.parseImport("""{"sessions":[],"logs":[{"exercises":[]},{"exercises":[]}]}""").summary)
        assertEquals("réglages, équipement", format.parseImport("""{"settings":{},"equipment":{}}""").summary)
        assertEquals("3 exercices perso", format.parseImport("""{"customExos":[{"name":"a"},{"name":"b"},{"name":"c"}],"settings":{}}""").summary)
    }
}
