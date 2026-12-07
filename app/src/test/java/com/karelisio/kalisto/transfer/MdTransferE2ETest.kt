package com.karelisio.kalisto.transfer

import android.content.Intent
import com.karelisio.kalisto.data.InMemoryBackup
import com.karelisio.kalisto.data.InMemoryStorage
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.exchange.ImportMode
import com.karelisio.kalisto.exchange.JsonText
import com.karelisio.kalisto.exchange.TestSupport
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * Preuve « appli material-design → lien kalisto:// → import Kalisto », sans perte : le lien est
 * écrit par tools/e2e_md_transfer.mjs, qui clique « Transférer mes données » dans le vrai
 * index.html de material-design (Chromium, pont Capacitor factice, user agent de WebView
 * Android) après y avoir injecté fixtures/md_export.json. La WebView de Capacitor ouvre ce lien
 * par un simple `Intent(ACTION_VIEW, uri)` : la charge est dans l'URI, sans extra.
 */
class MdTransferE2ETest {

    private val sections = listOf("sessions", "customExos", "settings", "equipment", "logs")

    /** Comme MdFixtureTest : seuls les états internes de la mise à jour de MD ne sont pas repris. */
    private val updateKeys = setOf("lastSeenBuild", "updateAvailable", "updateCheckedAt")
    private val ignored = updateKeys.map { "$.settings.$it" }.toSet()

    @Test
    fun `lien kalisto de material-design - URI seule - import puis export sans perte`() = runBlocking<Unit> {
        val link = TestSupport.resource("/fixtures/md_transfer_link.txt").trim()
        val prefix = "kalisto://import?payload="
        assertTrue("lien kalisto://import?payload=… : ${link.take(60)}", link.startsWith(prefix))
        val payload = link.removePrefix(prefix)
        assertTrue("base64url sans padding", payload.matches(Regex("^[A-Za-z0-9_-]+$")))

        // Intent reçu par MainActivity : ACTION_VIEW, data = le lien, aucun extra.
        val incoming = IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import", dataString = link)
        val source = ImportIntents.parse(incoming)
        assertEquals(ImportSource.Payload(payload), source)
        val text = (source as ImportSource.Payload).text

        // Charge = gatherAllData complet (en-tête compris), au moment du clic.
        val decoded = TestSupport.format().decode(text).jsonObject
        assertEquals(listOf("app", "version", "exportedAt") + sections, decoded.keys.toList())
        assertEquals("calisthenie-maison", decoded.getValue("app").jsonPrimitive.content)
        assertEquals("2026-12-07T09:15:05.000Z", decoded.getValue("exportedAt").jsonPrimitive.content)

        // Import dans une appli neuve (stockage en mémoire), puis réexport natif.
        val storage = InMemoryStorage()
        val repo = KalistoRepository(storage, InMemoryBackup(), TestSupport.library, now = { Instant.parse("2026-12-07T12:00:00Z") })
        repo.ensureInitialized()
        assertTrue("appli neuve : remplacement sans question", repo.canReplaceSilently())
        val preview = repo.parseImport(text)
        assertEquals("7 séances, 3 exercices perso, 15 entrées de suivi", preview.summary)
        repo.applyImport(preview.data, ImportMode.REPLACE)
        assertEquals(preview.data.logs, storage.snapshot().logs)

        // Aucune perte par rapport à l'export réel de material-design (même comparaison que MdFixtureTest).
        val fixture = JsonText.parse(TestSupport.resource("/fixtures/md_export.json")).jsonObject
        val fixtureSections = JsonObject(fixture.filterKeys { it in sections })
        val reExport = JsonText.parse(repo.export()).jsonObject
        TestSupport.assertJsonContains(fixtureSections, reExport, ignored = ignored)
        sections.filter { it != "settings" }.forEach { TestSupport.assertJsonEquals(fixture.getValue(it), reExport.getValue(it), it) }
        TestSupport.assertJsonEquals(
            JsonObject(fixture.getValue("settings").jsonObject.filterKeys { it !in updateKeys }),
            JsonObject(reExport.getValue("settings").jsonObject.filterKeys { it in fixture.getValue("settings").jsonObject.keys }),
            "settings",
        )
        // Et la charge elle-même = md_export.json hors ces états internes (écrits par MD à son lancement).
        sections.filter { it != "settings" }.forEach { TestSupport.assertJsonEquals(fixture.getValue(it), decoded.getValue(it), "charge.$it") }
        TestSupport.assertJsonContains(fixtureSections, JsonObject(decoded.filterKeys { it in sections }), ignored = ignored)
    }
}
