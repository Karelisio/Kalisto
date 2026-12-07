package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.domain.ExoType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/** Import d'un VRAI export de la PWA (tools/gen_pwa_fixture.mjs, Chromium + Playwright). */
class PwaFixtureTest {

    private val format = TestSupport.format()
    private val text = TestSupport.resource("/fixtures/pwa_export.json")
    private val fixture = JsonText.parse(text).jsonObject

    @Test
    fun `import strict accepte et conserve chaque champ`() {
        val preview = format.parseImport(text)
        val data = preview.data
        assertEquals("9 séances, 3 exercices perso, 42 entrées de suivi", preview.summary)
        assertEquals(9, data.sessions!!.size)
        assertEquals(3, data.customExos!!.size)
        assertEquals(42, data.logs!!.size)

        // Ordre et ids d'origine, y compris l'id régénéré par la PWA au chargement.
        val fixtureSessionIds = fixture.getValue("sessions").jsonArray.map { it.jsonObject.getValue("id").jsonPrimitive.content }
        assertEquals(fixtureSessionIds, data.sessions.map { it.id })
        assertEquals(listOf("s_full", "s_push", "s_pull", "s_legs", "s_hiit", "s_abs", "s_legacy01"), fixtureSessionIds.take(7))
        val legacy = data.sessions.first { it.id == "s_legacy01" }
        assertEquals(30.0, legacy.restBetween)
        assertEquals("Étirements", legacy.exos[2].name) // nettoyé par la PWA à la relecture
        assertEquals(1.5, data.sessions.first { it.id == "s_maison" }.restBetween)
        assertNull(data.sessions[0].restBetween)

        val archer = data.customExos[0]
        assertEquals("custom_1700000000000", archer.id)
        assertEquals("pullupBar", archer.equip)
        assertEquals("Avancé", archer.level)
        assertEquals(listOf("Pectoraux", "Triceps", "Épaules"), archer.muscles)
        assertEquals(ExoType.TIME, data.customExos[2].type) // créé par l'interface de la PWA

        // Suivi : dateISO brut, id vide et id dupliqué conservés, ordre d'origine.
        val fixtureLogs = fixture.getValue("logs").jsonArray.map { it.jsonObject }
        data.logs.forEachIndexed { i, log ->
            assertEquals(fixtureLogs[i].getValue("id").jsonPrimitive.content, log.id)
            assertEquals(fixtureLogs[i].getValue("dateISO").jsonPrimitive.content, log.dateISO)
        }
        assertEquals("", data.logs[3].id)
        assertEquals(data.logs[6].id, data.logs[7].id)
        assertEquals("2026-02-14T07:30:00Z", data.logs[12].dateISO)
        assertTrue(data.logs[20].exercises.isEmpty())
        assertEquals(false, data.logs.last().exercises[0].completed) // bilan saisi dans le lecteur

        assertEquals(false, data.settings!!.sound)
        assertEquals(true, data.equipment!!.pullupBar && data.equipment.bands)
    }

    @Test
    fun `cleanData Kotlin sur l export PWA ne change rien`() {
        val cleaned = TestSupport.clean().cleanData(fixture, strict = true)
        cleaned.forEach { (section, value) -> TestSupport.assertJsonEquals(fixture.getValue(section), value, section) }
        assertEquals(5, cleaned.size)
    }

    @Test
    fun `export PWA puis import Kotlin puis export Kotlin donne les memes sections`() {
        val data = format.parseImport(text).data
        // Réglages material-design absents de l'export main : marqués pour garder les valeurs actuelles.
        assertEquals(Clean.MD_SETTINGS.toSet(), data.absentSettings)
        val reExport = format.exportJson(data, Instant.parse("2026-12-07T00:00:00Z"))
        listOf("sessions", "customExos", "equipment", "logs").forEach { section ->
            TestSupport.assertJsonEquals(fixture.getValue(section), reExport.getValue(section), section)
        }
        // Réglages : sur-ensemble (sound, vibrate inchangés, puis ceux de material-design).
        TestSupport.assertJsonContains(fixture.getValue("settings"), reExport.getValue("settings"), "settings")
        assertEquals(listOf("sound", "vibrate") + Clean.MD_SETTINGS, reExport.getValue("settings").jsonObject.keys.toList())
        assertEquals(fixture.keys.toList(), reExport.keys.toList())
        // Et la PWA main relit cet export comme son propre export.
        TestSupport.assertJsonEquals(
            JsonObject(fixture.filterKeys { it in TestSupport.mainPwaView(reExport).keys }),
            JsonObject(TestSupport.mainPwaView(reExport).let { v -> fixture.keys.filter { it in v }.associateWith { v.getValue(it) } }),
        )
    }

    @Test
    fun `charge base64url gzip produite par la PWA`() {
        val packed = TestSupport.resource("/fixtures/pwa_export.b64gz.txt")
        assertTrue(packed.trim().none { it == '=' || it == '+' || it == '/' })
        val decoded = format.decode(packed)
        TestSupport.assertJsonEquals(fixture, decoded)
        assertEquals(42, format.parseImport(packed).data.logs!!.size)

        // Avec padding, retours à la ligne (copier-coller) ou alphabet base64 standard.
        val body = packed.trim()
        val padded = body + "=".repeat((4 - body.length % 4) % 4)
        TestSupport.assertJsonEquals(fixture, format.decode(padded.chunked(76).joinToString("\n")))
        TestSupport.assertJsonEquals(fixture, format.decode(body.replace('-', '+').replace('_', '/')))
    }
}
