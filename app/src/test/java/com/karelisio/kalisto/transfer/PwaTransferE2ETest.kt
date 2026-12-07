package com.karelisio.kalisto.transfer

import android.content.Intent
import com.karelisio.kalisto.data.InMemoryBackup
import com.karelisio.kalisto.data.InMemoryStorage
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.exchange.ImportMode
import com.karelisio.kalisto.exchange.TestSupport
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder
import java.time.Instant

/**
 * Preuve « export PWA → lien (ou fichier) → import Kalisto » : les fixtures sont écrites par
 * tools/e2e_transfer.mjs, qui clique « Transférer mes données » dans la vraie PWA (Chromium,
 * user agent Android) après y avoir injecté fixtures/pwa_export.json.
 */
class PwaTransferE2ETest {

    private val sections = listOf("sessions", "customExos", "settings", "equipment", "logs")

    /** Ce que Chrome tire d'un lien `intent://` (comme `Intent.parseUri(…, URI_INTENT_SCHEME)`). */
    private data class ChromeIntent(val scheme: String?, val host: String, val pkg: String?, val extras: Map<String, String>)

    private fun parseIntentUri(uri: String): ChromeIntent {
        require(uri.startsWith("intent://")) { "pas un lien intent:// : $uri" }
        val hash = uri.indexOf("#Intent;")
        require(hash > 0 && uri.endsWith(";end")) { "lien intent:// mal formé" }
        val host = uri.substring("intent://".length, hash)
        var scheme: String? = null
        var pkg: String? = null
        val extras = mutableMapOf<String, String>()
        uri.substring(hash + "#Intent;".length, uri.length - "end".length).split(';').filter { it.isNotEmpty() }.forEach { part ->
            val eq = part.indexOf('=')
            require(eq > 0) { "élément sans valeur : $part" }
            // Uri.decode : %XX décodés, « + » gardé tel quel.
            val key = part.substring(0, eq)
            val value = URLDecoder.decode(part.substring(eq + 1).replace("+", "%2B"), Charsets.UTF_8)
            when {
                key == "scheme" -> scheme = value
                key == "package" -> pkg = value
                key.startsWith("S.") -> extras[key.removePrefix("S.")] = value
            }
        }
        return ChromeIntent(scheme, host, pkg, extras)
    }

    /** Import dans une appli neuve (stockage en mémoire), puis relecture par l'export natif. */
    private fun importAndCheck(text: String, expected: JsonObject, summary: String) = runBlocking<Unit> {
        val storage = InMemoryStorage()
        val repo = KalistoRepository(storage, InMemoryBackup(), TestSupport.library, now = { Instant.parse("2026-12-07T12:00:00Z") })
        repo.ensureInitialized()
        assertTrue("appli neuve : remplacement sans question", repo.canReplaceSilently())

        val preview = repo.parseImport(text)
        assertEquals(summary, preview.summary)
        repo.applyImport(preview.data, ImportMode.REPLACE)

        val stored = storage.snapshot()
        assertEquals(preview.data.sessions, stored.sessions)
        assertEquals(preview.data.customExos, stored.customExos)
        assertEquals(preview.data.logs, stored.logs)
        assertEquals(preview.data.equipment, stored.equipment)
        assertEquals(preview.data.settings!!.sound, stored.settings!!.sound)
        assertEquals(preview.data.settings!!.vibrate, stored.settings!!.vibrate)

        val reExport = Json.parseToJsonElement(repo.export()).jsonObject
        sections.filter { it != "settings" }.forEach { TestSupport.assertJsonEquals(expected.getValue(it), reExport.getValue(it), it) }
        // Réglages : sur-ensemble (ceux de material-design, absents de l'export main, à leur valeur actuelle).
        TestSupport.assertJsonContains(expected.getValue("settings"), reExport.getValue("settings"), "settings")
    }

    private fun summaryOf(data: JsonObject): String {
        fun n(k: String) = data.getValue(k).jsonArray.size
        return "${n("sessions")} séances, ${n("customExos")} exercices perso, ${n("logs")} entrées de suivi"
    }

    @Test
    fun `lien intent de la PWA - payload - import identique aux donnees injectees`() {
        val link = TestSupport.resource("/fixtures/pwa_transfer_link.txt").trim()
        val chrome = parseIntentUri(link)
        assertEquals("import", chrome.host)
        assertEquals(ImportIntents.SCHEME, chrome.scheme)
        assertEquals("com.karelisio.kalisto", chrome.pkg)
        assertEquals("https://github.com/Karelisio/Kalisto/releases/latest", chrome.extras["browser_fallback_url"])
        val payload = chrome.extras.getValue(ImportIntents.EXTRA_PAYLOAD)
        assertTrue("base64url sans padding", payload.matches(Regex("^[A-Za-z0-9_-]+$")))

        // Intent reçu par MainActivity : data kalisto://import + extra String « payload ».
        val incoming = IncomingIntent(
            Intent.ACTION_VIEW,
            scheme = chrome.scheme,
            host = chrome.host,
            dataString = "${chrome.scheme}://${chrome.host}",
            payload = payload,
        )
        val source = ImportIntents.parse(incoming)
        assertEquals(ImportSource.Payload(payload), source)

        // Charge = gatherAllData complet (en-tête compris).
        val decoded = TestSupport.format().decode((source as ImportSource.Payload).text).jsonObject
        assertEquals(listOf("app", "version", "exportedAt") + sections, decoded.keys.toList())
        assertEquals("calisthenie-maison", decoded.getValue("app").jsonPrimitive.content)
        assertEquals("2026-11-30T18:45:12.345Z", decoded.getValue("exportedAt").jsonPrimitive.content)

        val injected = TestSupport.resourceJson("/fixtures/pwa_export.json").jsonObject
        importAndCheck(source.text, injected, "9 séances, 3 exercices perso, 42 entrées de suivi")
    }

    @Test
    fun `fichier kalisto-donnees json de la PWA - import identique`() {
        val bytes = TestSupport.sourceFile("fixtures/pwa_transfer_file.json").readBytes()
        assertTrue("au-delà du seuil du lien", bytes.size > 200_000)
        assertTrue(bytes.size < ImportReader.MAX_BYTES)

        // Partagé vers Kalisto (SEND + EXTRA_STREAM), puis lu comme ImportReader.read.
        val uri = "content://com.android.chrome.FileProvider/downloads/kalisto-donnees.json"
        assertEquals(ImportSource.Uri(uri), ImportIntents.parse(IncomingIntent(Intent.ACTION_SEND, stream = uri)))
        val text = ImportReader.decode(bytes)
        assertTrue(ImportIntents.looksLikeExport(text))

        val file = Json.parseToJsonElement(text).jsonObject
        assertEquals(listOf("app", "version", "exportedAt") + sections, file.keys.toList())
        // Mêmes séances, exercices perso, réglages et équipement que l'export réel ; suivi volumineux.
        val injected = TestSupport.resourceJson("/fixtures/pwa_export.json").jsonObject
        listOf("sessions", "customExos", "settings", "equipment").forEach {
            TestSupport.assertJsonEquals(injected.getValue(it), file.getValue(it), it)
        }
        assertTrue(file.getValue("logs").jsonArray.size > 100)

        importAndCheck(text, file, summaryOf(file))
    }
}
