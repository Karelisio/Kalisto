package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.data.InMemoryBackup
import com.karelisio.kalisto.data.InMemoryStorage
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.data.db.EntityMapper
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.domain.ThemeMode
import com.karelisio.kalisto.domain.WarmupMode
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * Import d'un VRAI export de la version material-design (tools/gen_md_fixture.mjs : son
 * index.html piloté dans Chromium, séances jouées jusqu'au bilan, export par son bouton).
 * Seuls lastSeenBuild, updateAvailable et updateCheckedAt (états internes de son programme de
 * mise à jour) ne sont pas repris.
 */
class MdFixtureTest {

    private val format = TestSupport.format()
    private val text = TestSupport.resource("/fixtures/md_export.json")
    private val fixture = JsonText.parse(text).jsonObject
    private val sections = listOf("sessions", "customExos", "settings", "equipment", "logs")
    private val updateKeys = setOf("lastSeenBuild", "updateAvailable", "updateCheckedAt")
    private val ignored = updateKeys.map { "$.settings.$it" }.toSet()
    private val fixtureSections = JsonObject(fixture.filterKeys { it in sections })

    @Test
    fun `import strict accepte l export material-design`() {
        val preview = format.parseImport(text)
        assertEquals("7 séances, 3 exercices perso, 15 entrées de suivi", preview.summary)
        val data = preview.data

        // Séance unilatérale avec échauffement et étirement : libIds w_/s_ résolus par la bibliothèque.
        val uni = data.sessions!!.first { it.id == "s_md_uni01" }
        assertEquals(listOf(true, true, false, true, true), uni.exos.map { it.sides })
        val lookup = TestSupport.library.lookup(data.customExos!!).associateBy { it.id }
        uni.exos.forEach { assertNotNull("${it.libId} doit être résolu", lookup[it.libId]) }
        assertEquals("Rotations de chevilles", lookup.getValue("w_ankles").name)
        assertTrue(lookup.getValue("s_quads").tips.isNotEmpty())

        // Exercices perso : 14 muscles choisis gardés (la PWA web en garde 12), sides.
        val gainage = data.customExos.first { it.id == "custom_1796000500000" }
        assertEquals(14, gainage.muscles.size)
        assertEquals(true, gainage.sides)
        val chaise = data.customExos.last() // créé par l'interface de l'appli
        assertEquals(listOf("Quadriceps", "Fessiers", "Mollets"), chaise.muscles)
        assertEquals(ExoType.TIME, chaise.type)
        assertEquals(true, chaise.sides)

        // Suivi : séance jouée avec bilan détaillé, ressenti et note (rognée par l'appli).
        val played = data.logs!![data.logs.size - 2]
        assertEquals(Feeling.HARD, played.review!!.feeling)
        assertEquals("Genou gauche sensible 🦵\nÀ refaire avec plus de repos.", played.review.note)
        assertEquals(listOf(null, listOf(6, 3), listOf(15, 12, 0), listOf(25, 20), null), played.exercises.map { it.reps })
        assertTrue(played.exercises.all { it.hasReps && it.actualSets == null && it.actualVal == null })
        assertEquals(Feeling.GOOD, data.logs.last().review!!.feeling)

        assertEquals(
            Settings(false, false, SoundProfile.SOFT, ThemeMode.DARK, warmup = false, warmupMode = WarmupMode.LONG, avoidLunges = true),
            data.settings,
        )
        assertEquals(emptySet<String>(), data.absentSettings)
        assertEquals(true, data.equipment!!.chair && data.equipment.bands)
    }

    @Test
    fun `cleanData Kotlin - aucun champ perdu, cle par cle`() {
        val cleaned = TestSupport.clean().cleanData(fixture, strict = true)
        // Sections dans l'ordre de cleanData (celui de la PWA), chacune comparée clé par clé.
        assertEquals(sections.toSet(), cleaned.keys)
        val leaves = sections.sumOf { TestSupport.assertJsonContains(fixture.getValue(it), cleaned.getValue(it), "$.$it", ignored) }
        assertTrue("valeurs comparées : $leaves", leaves > 900)
        // Rien n'est modifié non plus (ni borné ni réordonné) : égalité stricte hors réglages.
        sections.filter { it != "settings" }.forEach { TestSupport.assertJsonEquals(fixture.getValue(it), cleaned.getValue(it), it) }
        assertEquals(updateKeys, fixture.getValue("settings").jsonObject.keys - cleaned.getValue("settings").jsonObject.keys)
    }

    @Test
    fun `import puis export Kotlin - memes donnees, meme ordre, dateISO brut`() {
        val data = format.parseImport(text).data
        val reExport = format.exportJson(data, Instant.parse("2026-12-07T00:00:00Z"))
        TestSupport.assertJsonContains(fixtureSections, reExport, ignored = ignored)
        sections.filter { it != "settings" }.forEach { TestSupport.assertJsonEquals(fixture.getValue(it), reExport.getValue(it), it) }
        TestSupport.assertJsonEquals(
            JsonObject(fixture.getValue("settings").jsonObject.filterKeys { it !in updateKeys }),
            reExport.getValue("settings"),
        )
        assertEquals(fixture.keys.toList(), reExport.keys.toList())
        val fixtureLogs = fixture.getValue("logs").jsonArray.map { it.jsonObject }
        assertEquals(fixtureLogs.map { it.getValue("id").jsonPrimitive.content }, data.logs!!.map { it.id })
        assertEquals(fixtureLogs.map { it.getValue("dateISO").jsonPrimitive.content }, data.logs.map { it.dateISO })
        assertEquals("", data.logs[2].id)
        assertEquals(data.logs[4].id, data.logs[5].id)
        assertEquals("2026-10-20T07:15:00Z", data.logs[7].dateISO)
        // Idempotent : réimporter l'export Kotlin redonne les mêmes données.
        assertEquals(data, format.parseImport(reExport.toString()).data)
    }

    @Test
    fun `suivi - anciennes et nouvelles entrees distinguees, aussi apres Room`() {
        val logs = format.parseImport(text).data.logs!!
        val old = logs.take(10)
        assertTrue(old.all { l -> l.review == null && l.exercises.all { !it.hasReps && it.reps == null && it.actualSets != null && it.actualVal != null } })
        val recent = logs.drop(10)
        assertTrue(recent.all { l -> l.review != null && l.exercises.all { it.hasReps && it.actualSets == null } })
        assertNull(recent[1].review!!.feeling)
        assertEquals("", recent[1].review!!.note)
        val (rows, exoRows) = EntityMapper.logRows(logs)
        assertEquals(logs, EntityMapper.logs(rows, exoRows))
    }

    @Test
    fun `import par le depot puis export - rien de perdu, reglages material-design appliques, tts garde`() = runBlocking<Unit> {
        val storage = InMemoryStorage()
        val repo = KalistoRepository(storage, InMemoryBackup(), TestSupport.library, now = { Instant.parse("2026-12-07T08:00:00Z") })
        repo.ensureInitialized()
        repo.applyImport(repo.parseImport(text).data, ImportMode.REPLACE)
        assertEquals(
            Settings(false, false, SoundProfile.SOFT, ThemeMode.DARK, warmup = false, warmupMode = WarmupMode.LONG, avoidLunges = true, tts = true),
            storage.snapshot().settings,
        )
        val reExport = JsonText.parse(repo.export()).jsonObject
        TestSupport.assertJsonContains(fixtureSections, reExport, ignored = ignored)
        sections.filter { it != "settings" }.forEach { TestSupport.assertJsonEquals(fixture.getValue(it), reExport.getValue(it), it) }
    }
}
