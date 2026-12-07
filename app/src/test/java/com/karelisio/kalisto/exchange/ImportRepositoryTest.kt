package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.data.InMemoryBackup
import com.karelisio.kalisto.data.InMemoryStorage
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.domain.ThemeMode
import com.karelisio.kalisto.domain.WarmupMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/** Semis, export, import (remplacement / fusion) et annulation sur un stockage en mémoire. */
class ImportRepositoryTest {

    private val library = TestSupport.library
    private val now = Instant.parse("2026-12-07T09:15:30.042Z")

    private fun repo(storage: InMemoryStorage, backup: InMemoryBackup = InMemoryBackup()) =
        KalistoRepository(storage, backup, library, now = { now })

    private fun exo(name: String) = SessionExo("", name, "💪", ExoType.REPS, 3, 12, 45)
    private fun session(id: String, name: String = "Séance $id") = Session(id, name, exos = listOf(exo("Pompes")))
    private fun custom(id: String, name: String = "Perso $id") = CustomExo(id, name, "Personnalisé", ExoType.REPS, "⭐", 3, 12, 45)
    private fun log(id: String, name: String = "Séance", date: String = "2026-01-01T00:00:00.000Z") =
        Log(id, name, date, listOf(LogExo("Pompes", "💪", ExoType.REPS, 3, 12, true, 3, 12)))

    private suspend fun seeded(): Pair<InMemoryStorage, KalistoRepository> {
        val storage = InMemoryStorage()
        val repo = repo(storage)
        repo.ensureInitialized()
        return storage to repo
    }

    @Test
    fun `semis des seances par defaut une seule fois`() = runBlocking<Unit> {
        val (storage, repo) = seeded()
        assertEquals(library.defaultSessions, storage.snapshot().sessions)
        assertTrue(storage.initialized)
        // Liste vidée par l'utilisateur : pas de nouveau semis (comme la PWA).
        storage.replace(AppData(sessions = emptyList()))
        repo.ensureInitialized()
        assertEquals(emptyList<Session>(), storage.snapshot().sessions)
    }

    @Test
    fun `indicateur perdu mais seances presentes - rien n est ecrase`() = runBlocking<Unit> {
        val mine = listOf(session("s_mine"))
        val storage = InMemoryStorage(AppData(sessions = mine))
        repo(storage).ensureInitialized()
        assertEquals(mine, storage.snapshot().sessions)
        assertTrue(storage.initialized)
    }

    @Test
    fun `remplacement silencieux seulement sans rien a perdre`() = runBlocking<Unit> {
        val (storage, repo) = seeded()
        assertTrue(repo.canReplaceSilently())
        storage.replace(AppData(sessions = library.defaultSessions.mapIndexed { i, s -> if (i == 0) s.copy(name = "Renommée") else s }))
        assertFalse(repo.canReplaceSilently())
        storage.replace(AppData(sessions = library.defaultSessions, logs = listOf(log("l1"))))
        assertFalse(repo.canReplaceSilently())
        storage.replace(AppData(logs = emptyList(), customExos = listOf(custom("custom_1"))))
        assertFalse(repo.canReplaceSilently())
        storage.replace(AppData(sessions = emptyList(), customExos = emptyList()))
        assertTrue(repo.canReplaceSilently())
    }

    @Test
    fun `export au format gatherAllData`() = runBlocking<Unit> {
        val (storage, repo) = seeded()
        storage.replace(AppData(settings = Settings(sound = false, vibrate = true, tts = false)))
        val export = JsonText.parse(repo.export()).jsonObject
        assertEquals(
            listOf("app", "version", "exportedAt", "sessions", "customExos", "settings", "equipment", "logs"),
            export.keys.toList(),
        )
        assertEquals("\"2026-12-07T09:15:30.042Z\"", export.getValue("exportedAt").toString())
        // Réglages main puis material-design (tts, natif, n'est pas exporté).
        assertEquals(
            """{"sound":false,"vibrate":true,"soundProfile":"classic","theme":"system","warmup":true,"warmupMode":"short","avoidLunges":false}""",
            export.getValue("settings").toString(),
        )
        // Relu par l'import strict sans perte.
        val back = repo.parseImport(repo.export()).data
        assertEquals(library.defaultSessions, back.sessions)
    }

    @Test
    fun `remplacement - sauvegarde puis sections presentes seulement`() = runBlocking<Unit> {
        val backup = InMemoryBackup()
        val storage = InMemoryStorage()
        val repo = repo(storage, backup)
        repo.ensureInitialized()
        storage.replace(AppData(logs = listOf(log("l_old")), settings = Settings(sound = true, vibrate = true, tts = false)))
        val before = storage.snapshot()
        val beforeExport = repo.export()

        val preview = repo.parseImport("""{"sessions":[{"id":"s_new","name":"Nouvelle","exos":[{"name":"A"}]}],"settings":{"sound":false}}""")
        repo.applyImport(preview.data, ImportMode.REPLACE)

        assertEquals(beforeExport, backup.text) // état d'avant, au format d'échange
        assertTrue(storage.undoVisible.value)
        val after = storage.snapshot()
        assertEquals(listOf("s_new"), after.sessions!!.map { it.id })
        assertEquals(before.logs, after.logs) // section absente de l'import : intacte
        assertEquals(Settings(sound = false, vibrate = true, tts = false), after.settings) // tts natif gardé
    }

    @Test
    fun `fusion - dedoublonnage par id, existants puis nouveaux, suivi complete`() = runBlocking<Unit> {
        val storage = InMemoryStorage(
            AppData(
                sessions = listOf(session("s_a", "A locale"), session("s_b", "B locale")),
                customExos = listOf(custom("custom_1", "Un local")),
                logs = listOf(log("log_1"), log("", "Sans id"), log("log_2")),
                equipment = Equipment(chair = true),
            ),
        )
        storage.initialized = true
        val repo = repo(storage)
        val imported = AppData(
            sessions = listOf(session("s_b", "B importée"), session("s_c", "C importée")),
            customExos = listOf(custom("custom_2", "Deux"), custom("custom_1", "Un importé")),
            logs = listOf(
                log("log_2", "Déjà là (même id)"), log("log_3", "Nouveau"), log("", "Sans id"), log("", "Sans id", "2026-05-05"),
                log("log_4", "Doublon importé"), log("log_4", "Doublon importé bis"),
            ),
        )
        repo.applyImport(imported, ImportMode.MERGE)
        val after = storage.snapshot()
        assertEquals(listOf("s_a" to "A locale", "s_b" to "B importée", "s_c" to "C importée"), after.sessions!!.map { it.id to it.name })
        assertEquals(listOf("custom_1" to "Un importé", "custom_2" to "Deux"), after.customExos!!.map { it.id to it.name })
        assertEquals(
            listOf("log_1", "", "log_2", "log_3", "", "log_4", "log_4"),
            after.logs!!.map { it.id },
        )
        assertEquals("2026-05-05", after.logs[4].dateISO) // sans id mais différent : ajouté
        assertEquals(Equipment(chair = true), after.equipment) // absent de l'import : inchangé
        assertTrue(storage.undoVisible.value)
    }

    @Test
    fun `fusion - ids rendus uniques et prefixes`() {
        val merged = ImportMerge(TestSupport.clean(), library.exerciseIds)
        val result = merged.mergeCustomExos(listOf(custom("custom_1")), listOf(custom("custom_9"), custom("custom_9", "Doublon")))
        assertEquals(3, result.size)
        assertEquals(3, result.map { it.id }.toSet().size)
        assertTrue(result.all { it.id.startsWith("custom_") })
        assertEquals("Doublon", result[2].name)
    }

    @Test
    fun `annulation - retour exact a l etat d avant import`() = runBlocking<Unit> {
        val backup = InMemoryBackup()
        val storage = InMemoryStorage()
        val repo = repo(storage, backup)
        repo.ensureInitialized()
        storage.replace(
            AppData(
                customExos = listOf(custom("custom_1").copy(muscles = listOf("Dos"), equip = "bands", bandTip = "Astuce")),
                logs = listOf(log("log_1"), log("", "Vide")),
                settings = Settings(sound = false, vibrate = false, tts = false),
                equipment = Equipment(bench = true),
                sessions = library.defaultSessions + session("s_old").copy(restBetween = 30.0),
            ),
        )
        val before = storage.snapshot()

        val fixture = TestSupport.resource("/fixtures/pwa_export.json")
        repo.applyImport(repo.parseImport(fixture).data, ImportMode.REPLACE)
        assertEquals(42, storage.snapshot().logs!!.size)
        assertTrue(repo.importUndoVisible.first())

        assertTrue(repo.undoImport())
        assertEquals(before, storage.snapshot())
        assertFalse(repo.importUndoVisible.first())
    }

    @Test
    fun `annulation avec copie illisible - rien ne change`() = runBlocking<Unit> {
        val backup = InMemoryBackup("{ pas du json")
        val storage = InMemoryStorage(AppData(sessions = listOf(session("s_a"))))
        storage.undoVisible.value = true
        val repo = repo(storage, backup)
        val before = storage.snapshot()
        assertFalse(repo.undoImport())
        assertEquals(before, storage.snapshot())
        assertFalse(storage.undoVisible.value)

        // Garder l'import : l'annulation disparaît, la copie reste sur disque.
        backup.text = "{}"
        storage.undoVisible.value = true
        repo.hideUndo()
        assertFalse(storage.undoVisible.value)
        assertEquals("{}", backup.text)
    }

    @Test
    fun `import de la fixture PWA sur une installation neuve puis reexport identique`() = runBlocking<Unit> {
        val (storage, repo) = seeded()
        assertTrue(repo.canReplaceSilently())
        val fixture = TestSupport.resource("/fixtures/pwa_export.json")
        repo.applyImport(repo.parseImport(fixture).data, ImportMode.REPLACE)
        val original = JsonText.parse(fixture).jsonObject
        val reExport = JsonText.parse(repo.export()).jsonObject
        listOf("sessions", "customExos", "equipment", "logs").forEach {
            TestSupport.assertJsonEquals(original.getValue(it), reExport.getValue(it), it)
        }
        TestSupport.assertJsonContains(original.getValue("settings"), reExport.getValue("settings"), "settings")
        assertEquals(2, storage.replaceCount) // semis + une seule écriture pour l'import
    }

    private val mdSettings = Settings(
        sound = true, vibrate = false, soundProfile = SoundProfile.SOFT, theme = ThemeMode.LIGHT, warmup = false,
        warmupMode = WarmupMode.LONG, avoidLunges = true, tts = false,
    )

    @Test
    fun `reglages - un import main garde les reglages material-design actuels et tts`() = runBlocking<Unit> {
        val (storage, repo) = seeded()
        storage.replace(AppData(settings = mdSettings))
        val preview = repo.parseImport("""{"settings":{"sound":false,"vibrate":true}}""")
        assertEquals(Clean.MD_SETTINGS.toSet(), preview.data.absentSettings)
        repo.applyImport(preview.data, ImportMode.REPLACE)
        assertEquals(mdSettings.copy(sound = false, vibrate = true), storage.snapshot().settings)
        assertEquals(emptySet<String>(), storage.snapshot().absentSettings)
        // Fusion : même règle.
        repo.applyImport(repo.parseImport("""{"settings":{"sound":true,"vibrate":false,"theme":"dark"}}""").data, ImportMode.MERGE)
        assertEquals(mdSettings.copy(theme = ThemeMode.DARK), storage.snapshot().settings)
    }

    @Test
    fun `reglages - un import material-design remplace ses reglages, ignore ceux de mise a jour, garde tts`() = runBlocking<Unit> {
        val (storage, repo) = seeded()
        storage.replace(AppData(settings = mdSettings))
        val preview = repo.parseImport(
            """{"settings":{"sound":false,"vibrate":true,"soundProfile":"high","theme":"system","warmup":true,"warmupMode":"short",
               "avoidLunges":false,"lastSeenBuild":"b42","updateAvailable":true,"updateCheckedAt":1796000000000}}""",
        )
        repo.applyImport(preview.data, ImportMode.REPLACE)
        assertEquals(Settings(sound = false, vibrate = true, soundProfile = SoundProfile.HIGH, tts = false), storage.snapshot().settings)
        // Annulation : retour exact aux réglages d'avant.
        repo.undoImport()
        assertEquals(mdSettings, storage.snapshot().settings)
    }
}
