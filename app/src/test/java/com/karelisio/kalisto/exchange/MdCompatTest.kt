package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.data.db.EntityMapper
import com.karelisio.kalisto.domain.Feeling
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Compatibilité dans les deux sens avec la version material-design :
 * - l'export Kotlin (golden/native_export.json) passé au VRAI `isValidImportData` + `doImport`
 *   de l'appli (tools/gen_md_golden.mjs) est accepté et repris à l'identique ;
 * - ce que l'appli réexporte ensuite revient dans Kalisto sans perte ;
 * - un même export peut mêler anciennes entrées (actualSets/actualVal) et nouvelles (reps).
 */
class MdCompatTest {

    private val format = TestSupport.format()
    private val golden = TestSupport.resourceJson("/golden/md_golden.json").jsonObject.getValue("import").jsonObject
    private val native = JsonText.parse(TestSupport.resource("/golden/native_export.json")).jsonObject
    private val mdExport = golden.getValue("export").jsonObject

    @Test
    fun `export Kotlin accepte par material-design et repris a l identique (golden node)`() {
        assertTrue(golden.getValue("valid").jsonPrimitive.boolean)
        assertEquals("\"home\"", golden.getValue("view").toString())
        assertEquals(listOf("Données importées ✓"), golden.getValue("toasts").jsonArray.map { it.jsonPrimitive.content })
        assertEquals(1, golden.getValue("confirms").jsonPrimitive.int)
        assertEquals(native.keys.toList(), mdExport.keys.toList())
        listOf("sessions", "customExos", "equipment", "logs").forEach {
            TestSupport.assertJsonEquals(native.getValue(it), mdExport.getValue(it), it)
        }
        // Réglages : ceux de Kalisto à l'identique, puis les états de mise à jour ajoutés par l'appli.
        val settings = mdExport.getValue("settings").jsonObject
        TestSupport.assertJsonContains(native.getValue("settings"), settings, "settings")
        assertEquals(
            JsonObject(mapOf("lastSeenBuild" to JsonNull, "updateAvailable" to JsonPrimitive(false), "updateCheckedAt" to JsonPrimitive(0))),
            JsonObject(settings.filterKeys { it !in native.getValue("settings").jsonObject }),
        )
        // L'export Kotlin porte bien des données propres à material-design.
        assertTrue(mdExport.toString().let { "\"sides\":true" in it && "\"reps\":[" in it && "\"feeling\":\"hard\"" in it && "\"soundProfile\":\"sharp\"" in it })
    }

    @Test
    fun `Kalisto vers material-design puis retour - aucune perte`() {
        val back = format.parseImport(mdExport.toString()).data
        assertEquals(NativeDataset.data.copy(settings = NativeDataset.data.settings!!.copy(tts = true)), back)
        assertEquals(emptySet<String>(), back.absentSettings)
    }

    @Test
    fun `anciennes et nouvelles entrees du suivi melangees dans un meme export`() {
        val logs = """[
            {"id":"log_1","sessionName":"Full Body","dateISO":"2025-03-01T10:00:00.000Z","exercises":[
              {"name":"Pompes","icon":"💪","type":"reps","plannedSets":3,"plannedVal":12,"completed":false,"actualSets":2,"actualVal":9}]},
            {"id":"log_2","sessionName":"Full Body","dateISO":"2026-11-01T10:00:00.000Z","exercises":[
              {"name":"Pompes","icon":"💪","type":"reps","plannedSets":3,"plannedVal":12,"completed":false,"reps":[12,9,0]},
              {"name":"Gainage","icon":"🧘","type":"time","plannedSets":3,"plannedVal":30,"completed":true,"reps":null}],"feeling":"hard","note":"Dur"},
            {"id":"log_3","sessionName":"Mixte","dateISO":"2026-11-02T10:00:00Z","exercises":[
              {"name":"Pompes","icon":"💪","type":"reps","plannedSets":3,"plannedVal":12,"completed":true,"actualSets":3,"actualVal":12},
              {"name":"Squats","icon":"🦵","type":"reps","plannedSets":3,"plannedVal":20,"completed":false,"reps":[20,18,15]},
              {"name":"Dips","icon":"💺","type":"reps","plannedSets":2,"plannedVal":8,"completed":false,"actualSets":1,"actualVal":8,"reps":[8,0]}]},
            {"id":"log_4","sessionName":"Bilan sans ressenti","dateISO":"2026-11-03T10:00:00.000Z","exercises":[],"note":""}
        ]"""
        val export = """{"app":"calisthenie-maison","version":1,"exportedAt":"2026-12-01T00:00:00.000Z","logs":$logs}"""
        val data = format.parseImport(export).data
        val l = data.logs!!
        assertEquals(listOf("log_1", "log_2", "log_3", "log_4"), l.map { it.id })
        assertFalse(l[0].exercises[0].hasReps)
        assertEquals(2, l[0].exercises[0].actualSets)
        assertNull(l[0].review)
        assertEquals(listOf(listOf(12, 9, 0), null), l[1].exercises.map { it.reps })
        assertTrue(l[1].exercises.all { it.hasReps && it.actualSets == null })
        assertEquals(Feeling.HARD, l[1].review!!.feeling)
        assertEquals(listOf(false, true, true), l[2].exercises.map { it.hasReps })
        assertEquals(listOf(3, null, 1), l[2].exercises.map { it.actualSets })
        assertNull(l[2].review)
        assertNull(l[3].review!!.feeling) // une seule des deux clés : l'autre est complétée
        // Séries et meilleure valeur lues selon le format de chaque ligne.
        assertEquals(listOf(2, 2, 3, 3, 3, 1), l.flatMap { it.exercises }.map { it.doneSets })

        // Réexport : chaque ligne garde son format ; seule la clé manquante du bilan est ajoutée.
        val reExport = format.exportJson(data, java.time.Instant.parse("2026-12-07T00:00:00Z")).getValue("logs").jsonArray
        val original = JsonText.parse(logs).jsonArray
        (0..2).forEach { TestSupport.assertJsonEquals(original[it], reExport[it], "logs[$it]") }
        assertEquals("""{"feeling":null,"note":""}""", JsonObject(reExport[3].jsonObject.filterKeys { it == "feeling" || it == "note" }).toString())
        // Room : relu à l'identique.
        val (rows, exoRows) = EntityMapper.logRows(l)
        assertEquals(l, EntityMapper.logs(rows, exoRows))
        // PWA web : lignes ramenées à son format (reps, ressenti et note ignorés, 0 par défaut).
        val main = TestSupport.mainPwaView(JsonObject(mapOf("logs" to reExport))).getValue("logs").jsonArray
        assertEquals("""{"name":"Squats","icon":"🦵","type":"reps","plannedSets":3,"plannedVal":20,"completed":false,"actualSets":0,"actualVal":0}""",
            main[2].jsonObject.getValue("exercises").jsonArray[1].toString())
    }
}
