package com.karelisio.kalisto.data

import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

/**
 * Sauvegarde d'avant import dans `filesDir/import_backup.json`, écrite atomiquement
 * (AtomicFile : l'ancienne copie reste intacte si l'écriture échoue).
 */
class FileBackupStore(file: File) : BackupStore {

    private val atomic = AtomicFile(file)

    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        try {
            atomic.readFully().toString(Charsets.UTF_8)
        } catch (_: FileNotFoundException) {
            null
        } catch (_: IOException) {
            null // illisible : traité comme absent (rien n'est modifié)
        }
    }

    override suspend fun write(text: String): Unit = withContext(Dispatchers.IO) {
        val out = atomic.startWrite()
        try {
            out.write(text.toByteArray(Charsets.UTF_8))
            atomic.finishWrite(out) // fsync puis renommage
        } catch (e: IOException) {
            atomic.failWrite(out)
            throw e
        }
    }

    companion object {
        const val FILE_NAME = "import_backup.json"
    }
}
