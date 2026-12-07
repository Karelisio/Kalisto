package com.karelisio.kalisto.transfer

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat

/** Origine d'un import reçu de l'extérieur (lien, fichier, texte partagé). */
sealed interface ImportSource {
    /**
     * Charge du lien `kalisto://import` : extra `payload` (lien `intent://` de la PWA web) ou
     * paramètre `payload` de l'URI (appli material-design, dont la WebView ouvre le lien par
     * un simple ACTION_VIEW). base64url(gzip(JSON)), ou JSON encodé pour l'URI.
     */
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
     * Décide quoi importer : lien `kalisto://import` avec la charge dans l'extra `payload`,
     * sinon dans l'URI (`?payload=…`, en repli `#payload=…`), fichier ouvert (VIEW
     * `content://`), fichier ou texte partagé (SEND). Null : rien à importer.
     */
    fun parse(intent: IncomingIntent): ImportSource? = when (intent.action) {
        Intent.ACTION_VIEW -> when {
            intent.scheme.equals(SCHEME, ignoreCase = true) && intent.host.equals(HOST, ignoreCase = true) ->
                listOf(intent.payload, uriPayload(intent.dataString))
                    .firstNotNullOfOrNull { p -> p?.trim()?.takeIf { it.isNotEmpty() } }
                    ?.let(ImportSource::Payload)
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

    /**
     * Paramètre `payload` de la requête de [uri] (`kalisto://import?payload=…`), sinon du
     * fragment (`#payload=…`), décodé des `%XX` (un `+` reste un `+` : alphabet base64).
     * Lecture à la main, sans android.net.Uri : testable sur la JVM, et sans limite de taille.
     */
    fun uriPayload(uri: String?): String? {
        if (uri == null) return null
        val hash = uri.indexOf('#')
        val beforeHash = if (hash >= 0) uri.substring(0, hash) else uri
        val query = beforeHash.indexOf('?').let { if (it >= 0) beforeHash.substring(it + 1) else null }
        val fragment = if (hash >= 0) uri.substring(hash + 1) else null
        return listOfNotNull(query, fragment).firstNotNullOfOrNull { param(it, EXTRA_PAYLOAD) }
    }

    private fun param(params: String, name: String): String? = params.split('&').firstNotNullOfOrNull { part ->
        val eq = part.indexOf('=')
        if (eq >= 0 && part.substring(0, eq) == name) percentDecode(part.substring(eq + 1)) else null
    }

    /** Décode les `%XX` (suites d'octets UTF-8) ; un `%` mal formé est gardé tel quel. */
    private fun percentDecode(s: String): String {
        if ('%' !in s) return s
        val out = StringBuilder(s.length)
        val bytes = java.io.ByteArrayOutputStream()
        var i = 0
        while (i < s.length) {
            val byte = if (s[i] == '%' && i + 2 < s.length) hexByte(s[i + 1], s[i + 2]) else -1
            if (byte >= 0) {
                bytes.write(byte)
                i += 3
                continue
            }
            if (bytes.size() > 0) {
                out.append(bytes.toString(Charsets.UTF_8.name()))
                bytes.reset()
            }
            out.append(s[i])
            i++
        }
        if (bytes.size() > 0) out.append(bytes.toString(Charsets.UTF_8.name()))
        return out.toString()
    }

    private fun hexByte(a: Char, b: Char): Int {
        val hi = Character.digit(a, 16)
        val lo = Character.digit(b, 16)
        return if (hi < 0 || lo < 0 || a.code > 127 || b.code > 127) -1 else hi * 16 + lo
    }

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
