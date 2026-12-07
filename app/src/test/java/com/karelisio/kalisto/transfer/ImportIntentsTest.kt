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
