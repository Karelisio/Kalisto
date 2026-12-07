package com.karelisio.kalisto.transfer

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PersistableBundle
import androidx.core.content.FileProvider
import androidx.core.content.getSystemService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Export des données : fichier partagé (FileProvider) ou texte copié. */
object DataExport {

    const val FILE_NAME = "kalisto-donnees.json"
    const val MIME = "application/json"
    private const val DIR = "exports"

    /** Écrit l'export dans le cache (`cache/exports/`, déclaré dans `xml/file_paths.xml`). */
    suspend fun writeFile(context: Context, text: String): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, DIR).apply { mkdirs() }
        val file = File(dir, FILE_NAME)
        file.writeText(text, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /** Feuille de partage Android pour le fichier exporté (lecture accordée au destinataire). */
    fun shareIntent(uri: Uri, title: String): Intent {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = MIME
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TITLE, FILE_NAME)
            clipData = ClipData.newRawUri(FILE_NAME, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, title)
    }

    /**
     * Copie le texte, marqué sensible (masqué dans l'aperçu du presse-papiers).
     * @return vrai si l'appli doit confirmer elle-même (le système le fait dès Android 13).
     */
    fun copy(context: Context, label: String, text: String): Boolean {
        val clipboard = context.getSystemService<ClipboardManager>() ?: return false
        val clip = ClipData.newPlainText(label, text)
        clip.description.extras = PersistableBundle().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            } else {
                putBoolean("android.content.extra.IS_SENSITIVE", true)
            }
        }
        clipboard.setPrimaryClip(clip)
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    }
}
