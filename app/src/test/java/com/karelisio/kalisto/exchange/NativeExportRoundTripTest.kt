package com.karelisio.kalisto.exchange

import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Aller-retour export natif → import PWA main : l'export Kotlin (golden/native_export.json,
 * sur-ensemble material-design) repasse dans le cleanData strict de la PWA main
 * (tools/gen_golden.mjs), qui l'accepte et n'en retire que les champs material-design.
 */
class NativeExportRoundTripTest {

    private val format = TestSupport.format()
    private val exported = format.exportText(NativeDataset.data, NativeDataset.EXPORTED_AT)

    @Test
    fun `export natif fige identique au fichier golden`() {
        val file = TestSupport.sourceFile("golden/native_export.json")
        if (TestSupport.updateGolden) file.writeText(exported + "\n")
        assertEquals(
            "golden/native_export.json périmé : ./gradlew testDebugUnitTest -Pkalisto.updateGolden=true puis node tools/gen_golden.mjs",
            file.readText().trimEnd('\n'), exported,
        )
    }

    @Test
    fun `la PWA main accepte l export natif et n en ignore que les champs material-design`() {
        val afterPwa = TestSupport.resourceJson("/golden/native_export_after_pwa_clean.json").jsonObject
        val export = JsonText.parse(exported).jsonObject
        assertEquals(listOf("sessions", "customExos", "logs", "settings", "equipment"), afterPwa.keys.toList())
        val expected = TestSupport.mainPwaView(export)
        afterPwa.forEach { (section, value) -> TestSupport.assertJsonEquals(expected.getValue(section), value, section) }
        // L'export porte bien des champs material-design (sinon ce test ne prouverait rien).
        assertEquals(true, exported.contains("\"sides\": true") && exported.contains("\"reps\": [") && exported.contains("\"feeling\": \"hard\""))
    }

    @Test
    fun `format de l export comme gatherAllData`() {
        val export = JsonText.parse(exported).jsonObject
        assertEquals(
            listOf("app", "version", "exportedAt", "sessions", "customExos", "settings", "equipment", "logs"),
            export.keys.toList(),
        )
        assertEquals("\"calisthenie-maison\"", export.getValue("app").toString())
        assertEquals("1", export.getValue("version").toString())
        assertEquals("\"2026-12-01T08:30:00.000Z\"", export.getValue("exportedAt").toString())
        // Réglages de main puis de material-design, dans son ordre (tts est natif) ; restBetween entier sans « .0 ».
        assertEquals(
            """{"sound":false,"vibrate":true,"soundProfile":"sharp","theme":"dark","warmup":false,"warmupMode":"long","avoidLunges":true}""",
            export.getValue("settings").toString(),
        )
        assertEquals(true, exported.contains("\"restBetween\": 30,"))
        assertEquals(true, exported.contains("\"restBetween\": 1.5,"))
    }

    @Test
    fun `cleanData Kotlin puis domaine redonnent le meme jeu de donnees`() {
        val cleaned = format.parseImport(exported).data
        assertEquals(NativeDataset.data.copy(settings = NativeDataset.data.settings!!.copy(tts = true)), cleaned)
        val again = ExchangeMapper.toCleanJson(cleaned)
        val export = JsonText.parse(exported).jsonObject
        again.forEach { (section, value) -> TestSupport.assertJsonEquals(export.getValue(section), value, section) }
    }
}
