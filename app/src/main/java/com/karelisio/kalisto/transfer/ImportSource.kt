package com.karelisio.kalisto.transfer

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat

/** Origine d'un import reçu de l'extérieur (lien, fichier, texte partagé). */
sealed interface ImportSource {
    /** Extra `payload` du lien `intent://import#Intent;scheme=kalisto;…` : base64url(gzip(JSON)). */
    data class Payload(val text: String) : ImportSource

    /** Fichier partagé ou ouvert (`content://…`), lu par le ContentResolver. */
    data class Uri(val uri: String) : ImportSource

    /** Texte partagé ou collé (ancien export copier-coller). */
    data class Text(val text: String) : ImportSource
}

/** Ce qui compte d'un Intent pour l'import, sans dépendre d'Android (testable sur la JVM). */
data class IncomingIntent(
    val action: String?,
    val scheme: String? = null,
    val host: String? = null,
    val dataString: String? = null,
    val payload: String? = null,
    val stream: String? = null,
    val text: String? = null,
)

object ImportIntents {

    const val SCHEME = "kalisto"
    const val HOST = "import"
    const val EXTRA_PAYLOAD = "payload"

    /**
     * Décide quoi importer : lien `kalisto://import` avec l'extra `payload`, fichier ouvert
     * (VIEW `content://`), fichier ou texte partagé (SEND). Null : rien à importer.
     */
    fun parse(intent: IncomingIntent): ImportSource? = when (intent.action) {
        Intent.ACTION_VIEW -> when {
            intent.scheme.equals(SCHEME, ignoreCase = true) && intent.host.equals(HOST, ignoreCase = true) ->
                intent.payload?.trim()?.takeIf { it.isNotEmpty() }?.let(ImportSource::Payload)
            intent.scheme.equals("content", ignoreCase = true) && intent.dataString != null ->
                ImportSource.Uri(intent.dataString)
            else -> null
        }
        Intent.ACTION_SEND -> when {
            intent.stream != null -> ImportSource.Uri(intent.stream)
            !intent.text.isNullOrBlank() -> ImportSource.Text(intent.text)
            else -> null
        }
        else -> null
    }

    fun parse(intent: Intent?): ImportSource? = intent?.let { parse(it.toIncoming()) }

    private fun Intent.toIncoming(): IncomingIntent {
        val stream: Uri? = if (action == Intent.ACTION_SEND) {
            IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            null
        }
        return IncomingIntent(
            action = action,
            scheme = data?.scheme,
            host = data?.host,
            dataString = data?.toString(),
            payload = getStringExtra(EXTRA_PAYLOAD),
            stream = stream?.toString(),
            text = if (action == Intent.ACTION_SEND) getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString() else null,
        )
    }

    private val BASE64URL = Regex("^[A-Za-z0-9_-]+={0,2}$")

    /**
     * Vrai si le texte ressemble à un export (JSON objet ou base64url(gzip), qui commence
     * toujours par `H4sI`) : l'écran d'import passe alors directement au résumé.
     */
    fun looksLikeExport(text: String): Boolean {
        val t = text.trim()
        if (t.startsWith("{") && t.endsWith("}")) return "\"sessions\"" in t || "calisthenie-maison" in t
        return t.length >= 24 && t.startsWith("H4sI") && BASE64URL.matches(t)
    }
}
