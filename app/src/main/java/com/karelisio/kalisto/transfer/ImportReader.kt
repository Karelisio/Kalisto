package com.karelisio.kalisto.transfer

import android.content.ContentResolver
import androidx.core.net.toUri
import com.karelisio.kalisto.exchange.ImportException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.InputStream

/** Lecture d'un fichier d'export partagé, ouvert ou choisi (`content://`). */
class ImportReader(private val resolver: ContentResolver) {

    /**
     * Lit le fichier en UTF-8 (BOM retiré), hors du fil principal.
     * @throws ImportException fichier illisible, vide ou trop volumineux (message en français).
     */
    suspend fun read(uri: String): String = withContext(Dispatchers.IO) {
        val stream = try {
            resolver.openInputStream(uri.toUri())
        } catch (_: FileNotFoundException) {
            null
        } catch (_: SecurityException) {
            throw ImportException("accès au fichier refusé ; ouvre-le depuis le bouton « Choisir un fichier »")
        }
        stream ?: throw ImportException("fichier introuvable ou illisible")
        stream.use { decode(readLimited(it, MAX_BYTES)) }
    }

    companion object {
        /** Bien au-delà d'un export réel (quelques centaines de Ko pour des années de suivi). */
        const val MAX_BYTES = 20 * 1024 * 1024

        /** Indicateur d'ordre des octets UTF-8 ajouté par certains éditeurs Windows. */
        private val BOM = Char(0xFEFF).toString()

        fun readLimited(input: InputStream, maxBytes: Int): ByteArray {
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                if (out.size() + n > maxBytes) throw ImportException("fichier trop volumineux (plus de ${maxBytes / (1024 * 1024)} Mo)")
                out.write(buffer, 0, n)
            }
            return out.toByteArray()
        }

        fun decode(bytes: ByteArray): String {
            val text = bytes.toString(Charsets.UTF_8).removePrefix(BOM)
            if (text.isBlank()) throw ImportException("fichier vide")
            return text
        }
    }
}
