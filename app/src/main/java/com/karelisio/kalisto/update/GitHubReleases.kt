package com.karelisio.kalisto.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

/** Accès réseau à GitHub (HttpURLConnection, hors fil principal). */
object GitHubReleases {

    const val LATEST_URL = "https://api.github.com/repos/Karelisio/Kalisto/releases/latest"
    private const val USER_AGENT = "Kalisto-Android"
    private const val TIMEOUT_MS = 15_000
    private const val MAX_JSON_BYTES = 1024 * 1024
    private const val MAX_REDIRECTS = 5

    /** Corps JSON de la dernière release, ou null (réseau, quota, 404…) : échec silencieux. */
    suspend fun fetchLatest(): String? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = open(LATEST_URL, accept = "application/vnd.github+json")
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                connection.inputStream.use { input ->
                    // readNBytes n'existe qu'à partir d'Android 13 : lecture bornée à la main.
                    val out = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        if (out.size() > MAX_JSON_BYTES) return@runCatching null
                    }
                    out.toString(Charsets.UTF_8.name())
                }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    /**
     * Télécharge [url] dans [target] en suivant les redirections (GitHub → stockage d'objets).
     * [onProgress] reçoit une fraction 0..1, ou null si la taille est inconnue.
     * @return le nombre d'octets écrits.
     */
    suspend fun download(url: String, target: File, expectedSize: Long, onProgress: (Float?) -> Unit): Long =
        withContext(Dispatchers.IO) {
            var current = url
            var connection: HttpURLConnection
            var redirects = 0
            while (true) {
                connection = open(current, accept = "application/octet-stream")
                val code = connection.responseCode
                if (code in 300..399) {
                    val location = connection.getHeaderField("Location")
                    connection.disconnect()
                    if (location == null || ++redirects > MAX_REDIRECTS) throw IOException("redirection invalide")
                    current = URL(URL(current), location).toString()
                    if (!current.startsWith("https://")) throw IOException("redirection non sécurisée")
                    continue
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    connection.disconnect()
                    throw IOException("HTTP $code")
                }
                break
            }
            try {
                val total = connection.contentLengthLong.takeIf { it > 0 } ?: expectedSize.takeIf { it > 0 }
                var written = 0L
                var lastReported = -1
                target.parentFile?.mkdirs()
                connection.inputStream.use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            written += n
                            if (total != null) {
                                val percent = (written * 100 / total).toInt()
                                if (percent != lastReported) {
                                    lastReported = percent
                                    onProgress((written.toFloat() / total).coerceIn(0f, 1f))
                                }
                            } else if (lastReported != 0) {
                                lastReported = 0
                                onProgress(null)
                            }
                        }
                    }
                }
                written
            } finally {
                connection.disconnect()
            }
        }

    private fun open(url: String, accept: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", accept)
            if (url.startsWith("https://api.github.com/")) setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
}
