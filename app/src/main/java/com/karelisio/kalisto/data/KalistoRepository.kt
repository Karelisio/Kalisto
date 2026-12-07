package com.karelisio.kalisto.data

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.exchange.Clean
import com.karelisio.kalisto.exchange.ExchangeFormat
import com.karelisio.kalisto.exchange.ExchangeMapper
import com.karelisio.kalisto.exchange.ImportException
import com.karelisio.kalisto.exchange.ImportMerge
import com.karelisio.kalisto.exchange.ImportMode
import com.karelisio.kalisto.exchange.ImportPreview
import com.karelisio.kalisto.library.ExerciseLibrary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

/**
 * Point d'accès unique aux données : lecture observable, semis initial, export et import
 * (avec sauvegarde préalable et annulation).
 */
class KalistoRepository(
    private val storage: DataStorage,
    private val backup: BackupStore,
    val library: ExerciseLibrary,
    private val now: () -> Instant = Instant::now,
    newId: (prefix: String) -> String = Clean::uid,
) {
    private val clean = Clean(library.exerciseIds, newId)
    private val format = ExchangeFormat(clean)
    private val merge = ImportMerge(clean, library.exerciseIds)

    /** Sérialise les écritures (semis, import, annulation). */
    private val writeLock = Mutex()

    val sessions: Flow<List<Session>> get() = storage.sessions
    val customExos: Flow<List<CustomExo>> get() = storage.customExos
    val logs: Flow<List<Log>> get() = storage.logs
    val settings: Flow<Settings> get() = storage.settings
    val equipment: Flow<Equipment> get() = storage.equipment

    /** Vrai après un import, jusqu'à « Garder » ([hideUndo]) ou [undoImport]. */
    val importUndoVisible: Flow<Boolean> get() = storage.importUndoVisible

    /**
     * Premier lancement : sème les séances par défaut, une seule fois (comme la PWA, une
     * liste vidée ensuite ne se re-sème pas). Si l'indicateur manque alors que des séances
     * existent, elles sont gardées telles quelles.
     */
    suspend fun ensureInitialized() = writeLock.withLock {
        if (storage.isInitialized()) return@withLock
        if (storage.snapshot().sessions.isNullOrEmpty()) {
            storage.replace(AppData(sessions = library.defaultSessions))
        }
        storage.setInitialized()
    }

    /** Export au format de la PWA (`gatherAllData`), prêt à copier ou partager. */
    suspend fun export(): String = format.exportText(storage.snapshot(), now())

    /**
     * Valide un texte collé ou partagé (JSON ou base64url(gzip)) sans rien modifier.
     * @throws ImportException avec le motif du refus, en français.
     */
    fun parseImport(text: String): ImportPreview = format.parseImport(text)

    /**
     * Vrai si l'import peut remplacer sans demander : rien à perdre (séances par défaut
     * inchangées ou aucune séance, aucun exercice perso, aucun suivi).
     */
    suspend fun canReplaceSilently(): Boolean {
        val current = storage.snapshot()
        val sessions = current.sessions.orEmpty()
        return current.customExos.isNullOrEmpty() && current.logs.isNullOrEmpty() &&
            (sessions.isEmpty() || sessions == library.defaultSessions)
    }

    /**
     * Applique un import validé : sauvegarde d'abord l'état actuel (fichier d'annulation),
     * affiche « Annuler l'import », puis écrit en une transaction.
     */
    suspend fun applyImport(data: AppData, mode: ImportMode) = writeLock.withLock {
        val current = storage.snapshot()
        backup.write(format.exportText(current, now()))
        storage.setImportUndoVisible(true)
        storage.replace(keepNativeSettings(merge.resolve(current, data, mode), current))
    }

    /**
     * Revient aux données d'avant le dernier import (relues sans rigueur, comme la PWA).
     * @return faux si la copie est absente ou illisible : rien n'est alors modifié.
     */
    suspend fun undoImport(): Boolean = writeLock.withLock {
        val restored = backup.read()?.let { text ->
            try {
                ExchangeMapper.toAppData(clean.cleanData(format.decode(text), strict = false))
            } catch (_: ImportException) {
                null
            }
        }
        if (restored != null) storage.replace(keepNativeSettings(restored, storage.snapshot()))
        storage.setImportUndoVisible(false)
        restored != null
    }

    /** « Garder » : masque l'annulation (la copie reste sur disque jusqu'au prochain import). */
    suspend fun hideUndo() = storage.setImportUndoVisible(false)

    /** Le format d'échange ne porte que sound/vibrate : les réglages natifs (tts) sont gardés. */
    private fun keepNativeSettings(data: AppData, current: AppData): AppData {
        val imported = data.settings ?: return data
        val base = current.settings ?: Settings()
        return data.copy(settings = base.copy(sound = imported.sound, vibrate = imported.vibrate))
    }
}
