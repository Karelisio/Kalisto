package com.karelisio.kalisto.transfer

import android.content.Intent
import com.karelisio.kalisto.exchange.TestSupport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportIntentsTest {

    private val payload = TestSupport.resource("/fixtures/pwa_export.b64gz.txt").trim()

    @Test
    fun `lien kalisto import avec l'extra payload`() {
        val intent = IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import", dataString = "kalisto://import", payload = payload)
        assertEquals(ImportSource.Payload(payload), ImportIntents.parse(intent))
    }

    @Test
    fun `lien kalisto import sans payload ou d'un autre hote`() {
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import")))
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import", payload = "  ")))
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "autre", payload = payload)))
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "https", host = "import", payload = payload)))
    }

    @Test
    fun `lien kalisto import avec la charge dans l URI - requete, puis fragment en repli`() {
        fun view(data: String, extra: String? = null) =
            ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import", dataString = data, payload = extra))
        assertEquals(ImportSource.Payload(payload), view("kalisto://import?payload=$payload"))
        assertEquals(ImportSource.Payload(payload), view("kalisto://import?v=1&payload=$payload&x=y"))
        assertEquals(ImportSource.Payload(payload), view("kalisto://import#payload=$payload"))
        assertEquals(ImportSource.Payload(payload), view("kalisto://import?v=1#autre=1&payload=$payload"))
        // Requête prioritaire sur le fragment, extra prioritaire sur l'URI.
        assertEquals(ImportSource.Payload("A"), view("kalisto://import?payload=A#payload=B"))
        assertEquals(ImportSource.Payload("E"), view("kalisto://import?payload=A", extra = "E"))
        assertEquals(ImportSource.Payload("A"), view("kalisto://import?payload=A", extra = "  "))
        // Vide ou absent : rien à importer.
        assertNull(view("kalisto://import?payload="))
        assertNull(view("kalisto://import?payloadx=A"))
        assertNull(view("kalisto://import"))
    }

    @Test
    fun `charge de l URI decodee des pourcent, plus garde, JSON brut accepte`() {
        assertEquals("ab+c/d==", ImportIntents.uriPayload("kalisto://import?payload=ab%2Bc%2Fd%3D%3D"))
        assertEquals("a+b", ImportIntents.uriPayload("kalisto://import?payload=a+b"))
        assertEquals("100%", ImportIntents.uriPayload("kalisto://import?payload=100%"))
        assertEquals("%zz", ImportIntents.uriPayload("kalisto://import?payload=%zz"))
        val json = """{"sessions":[{"name":"Séance été 💪","exos":[{"name":"Pompes"}]}]}"""
        val encoded = java.net.URLEncoder.encode(json, "UTF-8").replace("+", "%20")
        val source = ImportIntents.parse(
            IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import", dataString = "kalisto://import?payload=$encoded"),
        )
        assertEquals(ImportSource.Payload(json), source)
        assertEquals("Séance été 💪", TestSupport.format().parseImport((source as ImportSource.Payload).text).data.sessions!![0].name)
    }

    @Test
    fun `charge base64url de plusieurs centaines de Ko dans l URI - importee sans perte`() {
        // Notes pseudo-aléatoires : le gzip ne peut pas les réduire, la charge reste énorme.
        val random = java.util.Random(42)
        val alphabet = "abcdefghijklmnopqrstuvwxyzÀÉÈÙ0123456789 "
        val logs = (0 until 600).joinToString(",") { i ->
            val note = String(CharArray(900) { alphabet[random.nextInt(alphabet.length)] })
            """{"id":"log_$i","sessionName":"Séance $i","dateISO":"2026-01-01T00:00:00.000Z","exercises":[
               {"name":"Pompes","icon":"💪","type":"reps","plannedSets":3,"plannedVal":12,"completed":false,"reps":[12,$i,0]}],"feeling":"good","note":"$note"}"""
        }
        val json = """{"app":"calisthenie-maison","version":1,"exportedAt":"2026-12-07T00:00:00.000Z","logs":[$logs]}"""
        val gz = java.io.ByteArrayOutputStream().also { out -> java.util.zip.GZIPOutputStream(out).use { it.write(json.toByteArray()) } }
        val big = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(gz.toByteArray())
        assertTrue("charge de ${big.length / 1024} Ko", big.length > 300_000)

        val uri = "kalisto://import?payload=$big"
        val source = ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import", dataString = uri))
        assertEquals(ImportSource.Payload(big), source)
        assertEquals(ImportSource.Payload(big), ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "kalisto", host = "import", dataString = "kalisto://import#payload=$big")))
        val data = TestSupport.format().parseImport((source as ImportSource.Payload).text).data
        assertEquals(600, data.logs!!.size)
        assertEquals(listOf(12, 599, 0), data.logs.last().exercises[0].reps)
        assertEquals(900, data.logs.last().review!!.note.length)
    }

    @Test
    fun `fichier ouvert (VIEW content)`() {
        val uri = "content://com.android.providers.downloads/document/42"
        assertEquals(ImportSource.Uri(uri), ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "content", dataString = uri)))
        // file:// non pris en charge (interdit entre applis depuis Android 7).
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW, scheme = "file", dataString = "file:///sdcard/x.json")))
    }

    @Test
    fun `fichier partage (SEND stream) prioritaire sur le texte`() {
        val uri = "content://com.example.files/export.json"
        assertEquals(ImportSource.Uri(uri), ImportIntents.parse(IncomingIntent(Intent.ACTION_SEND, stream = uri, text = "ignoré")))
    }

    @Test
    fun `texte partage (SEND text)`() {
        assertEquals(ImportSource.Text("{\"sessions\":[]}"), ImportIntents.parse(IncomingIntent(Intent.ACTION_SEND, text = "{\"sessions\":[]}")))
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_SEND, text = "   ")))
    }

    @Test
    fun `intent sans donnees ou lanceur`() {
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_SEND)))
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_VIEW)))
        assertNull(ImportIntents.parse(IncomingIntent(Intent.ACTION_MAIN)))
        assertNull(ImportIntents.parse(IncomingIntent(null)))
    }

    @Test
    fun `detecte un export colle`() {
        assertTrue(ImportIntents.looksLikeExport(payload))
        assertTrue(ImportIntents.looksLikeExport(TestSupport.resource("/fixtures/pwa_export.json")))
        assertTrue(ImportIntents.looksLikeExport("  {\"app\":\"calisthenie-maison\"}\n"))
        assertFalse(ImportIntents.looksLikeExport("Bonjour, voici ma séance"))
        assertFalse(ImportIntents.looksLikeExport("{\"autre\":1}"))
        assertFalse(ImportIntents.looksLikeExport("H4sI"))
    }
}
