package com.karelisio.kalisto.data

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.progression.Progression
import com.karelisio.kalisto.exchange.Clean
import com.karelisio.kalisto.exchange.ExchangeFormat
import com.karelisio.kalisto.exchange.ExchangeMapper
import com.karelisio.kalisto.exchange.ImportException
import com.karelisio.kalisto.exchange.ImportMerge
import com.karelisio.kalisto.exchange.ImportMode
import com.karelisio.kalisto.exchange.ImportPreview
import com.karelisio.kalisto.library.ExerciseLibrary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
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
    private val newId: (prefix: String) -> String = Clean::uid,
) {
    private val clean = Clean(library.reservedIds, library.muscleOptions, newId)
    private val format = ExchangeFormat(clean)
    private val merge = ImportMerge(clean, library.reservedIds)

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

    // ---------- Séances ----------

    /**
     * Enregistre une séance (bornes de `cleanSession`) : remplace celle de même id à sa
     * place, sinon l'ajoute à la fin. Id vide → nouvel id `s_…` unique. `restBetween` est
     * conservé tel que fourni.
     * @return l'id enregistré.
     */
    suspend fun saveSession(session: Session): String = writeLock.withLock {
        require(session.exos.isNotEmpty()) { "séance sans exercice" }
        val list = storage.sessions.first()
        val id = session.id.ifEmpty { freshId(SESSION_PREFIX, list.map { it.id }) }
        val cleaned = ExchangeMapper.sessionFromJson(
            clean.cleanSession(ExchangeMapper.sessionToJson(session.copy(id = id)), strict = false),
        )
        storage.replace(AppData(sessions = list.upsert(cleaned) { it.id == id }))
        id
    }

    /**
     * Progression acceptée dans le bilan : nouvelle valeur (bornée 1–9999) pour l'exercice
     * [exoIndex] de la séance [sessionId], s'il est toujours celui attendu ([expectedName] et
     * [expectedValue] : la séance a pu être modifiée entre-temps).
     * @return vrai si la séance a été modifiée.
     */
    suspend fun applyProgression(sessionId: String, exoIndex: Int, expectedName: String, expectedValue: Int, newValue: Int): Boolean {
        val session = storage.sessions.first().firstOrNull { it.id == sessionId } ?: return false
        val exo = session.exos.getOrNull(exoIndex) ?: return false
        if (exo.name != expectedName || exo.value != expectedValue) return false
        val value = Progression.clamp(newValue)
        if (value == exo.value) return false
        saveSession(session.copy(exos = session.exos.mapIndexed { i, e -> if (i == exoIndex) e.copy(value = value) else e }))
        return true
    }

    /** Supprime une séance ; renvoie ce qu'il faut pour [restoreSession] (null si absente). */
    suspend fun deleteSession(id: String): Removed<Session>? = writeLock.withLock {
        val list = storage.sessions.first()
        val index = list.indexOfFirst { it.id == id }
        if (index < 0) return@withLock null
        storage.replace(AppData(sessions = list.filterIndexed { i, _ -> i != index }))
        Removed(list[index], index)
    }

    /** « Annuler » : remet la séance telle quelle à sa position (bornée à la taille actuelle). */
    suspend fun restoreSession(session: Session, index: Int) = writeLock.withLock {
        val list = storage.sessions.first().filter { it.id != session.id }
        storage.replace(AppData(sessions = list.insertAt(index, session)))
    }

    /**
     * Déplace la séance [id] à la position [toIndex] (bornée), en une transaction : l'ordre est
     * persistant et exporté tel quel (flèches ↑↓ de la version material-design, glisser).
     * @return faux si la séance n'existe plus ou ne bouge pas.
     */
    suspend fun moveSession(id: String, toIndex: Int): Boolean = writeLock.withLock {
        val list = storage.sessions.first()
        val from = list.indexOfFirst { it.id == id }
        if (from < 0) return@withLock false
        val to = toIndex.coerceIn(0, list.lastIndex)
        if (to == from) return@withLock false
        storage.replace(AppData(sessions = list.toMutableList().apply { add(to, removeAt(from)) }))
        true
    }

    // ---------- Exercices perso ----------

    /**
     * Enregistre un exercice perso (bornes de `cleanCustomExo`) : remplace celui de même id,
     * sinon l'ajoute à la fin. Id vide → `custom_…` distinct des exercices intégrés.
     * @return l'id enregistré.
     * @throws ImportException si le nom est vide.
     */
    suspend fun saveCustomExo(exo: CustomExo): String = writeLock.withLock {
        val list = storage.customExos.first()
        val id = exo.id.ifEmpty { freshId(CUSTOM_PREFIX, library.reservedIds + list.map { it.id }) }
        val cleaned = ExchangeMapper.customExoFromJson(clean.cleanCustomExo(ExchangeMapper.customExoToJson(exo.copy(id = id))))
        storage.replace(AppData(customExos = list.upsert(cleaned) { it.id == id }))
        id
    }

    /** Supprime un exercice perso (les séances qui l'utilisent gardent leur copie). */
    suspend fun deleteCustomExo(id: String): Removed<CustomExo>? = writeLock.withLock {
        val list = storage.customExos.first()
        val index = list.indexOfFirst { it.id == id }
        if (index < 0) return@withLock null
        storage.replace(AppData(customExos = list.filterIndexed { i, _ -> i != index }))
        Removed(list[index], index)
    }

    suspend fun restoreCustomExo(exo: CustomExo, index: Int) = writeLock.withLock {
        val list = storage.customExos.first().filter { it.id != exo.id }
        storage.replace(AppData(customExos = list.insertAt(index, exo)))
    }

    // ---------- Suivi ----------
    // Les entrées n'ont pas d'id fiable (vide ou dupliqué possible) : on les désigne par leur
    // position, vérifiée contre l'entrée attendue.

    /** Ajoute une entrée à la fin (bornes de `cleanLog`, comme `logs.push` + `saveLogs`). */
    suspend fun addLog(log: Log) = writeLock.withLock {
        val cleaned = ExchangeMapper.logFromJson(clean.cleanLog(ExchangeMapper.logToJson(log), strict = false))
        storage.replace(AppData(logs = storage.logs.first() + cleaned))
    }

    /**
     * Supprime l'entrée [expected], attendue à [index] (sinon sa première occurrence).
     * @return ce qu'il faut pour [restoreLog], null si elle n'existe plus.
     */
    suspend fun deleteLog(index: Int, expected: Log): Removed<Log>? = writeLock.withLock {
        val list = storage.logs.first()
        val at = if (list.getOrNull(index) == expected) index else list.indexOf(expected)
        if (at < 0) return@withLock null
        storage.replace(AppData(logs = list.filterIndexed { i, _ -> i != at }))
        Removed(list[at], at)
    }

    /** « Annuler » : remet l'entrée à sa position (bornée à la taille actuelle). */
    suspend fun restoreLog(log: Log, index: Int) = writeLock.withLock {
        storage.replace(AppData(logs = storage.logs.first().insertAt(index, log)))
    }

    /** « Tout supprimer » : vide le suivi ; renvoie l'ancien contenu pour [restoreLogs]. */
    suspend fun clearLogs(): List<Log> = writeLock.withLock {
        val list = storage.logs.first()
        if (list.isNotEmpty()) storage.replace(AppData(logs = emptyList()))
        list
    }

    /** Annule [clearLogs] : l'ancien suivi revient, devant les entrées ajoutées depuis. */
    suspend fun restoreLogs(previous: List<Log>) = writeLock.withLock {
        if (previous.isEmpty()) return@withLock
        storage.replace(AppData(logs = previous + storage.logs.first()))
    }

    // ---------- Réglages et équipement ----------

    suspend fun updateSettings(transform: (Settings) -> Settings) = writeLock.withLock {
        storage.replace(AppData(settings = transform(storage.settings.first())))
    }

    suspend fun updateEquipment(transform: (Equipment) -> Equipment) = writeLock.withLock {
        storage.replace(AppData(equipment = transform(storage.equipment.first())))
    }

    private fun freshId(prefix: String, taken: Collection<String>): String {
        val used = taken.toHashSet()
        var id = newId(prefix)
        while (id in used) id = newId(prefix)
        return id
    }

    /**
     * Réglages importés appliqués sur les réglages actuels : les réglages natifs (tts) et les
     * réglages material-design absents de l'import ([AppData.absentSettings] : export de la
     * PWA web) gardent leur valeur actuelle.
     */
    private fun keepNativeSettings(data: AppData, current: AppData): AppData {
        val imported = data.settings ?: return data.copy(absentSettings = emptySet())
        val base = current.settings ?: Settings()
        val absent = data.absentSettings
        fun <T> pick(key: String, mine: T, theirs: T) = if (key in absent) mine else theirs
        val merged = base.copy(
            sound = imported.sound,
            vibrate = imported.vibrate,
            soundProfile = pick(Clean.SOUND_PROFILE, base.soundProfile, imported.soundProfile),
            theme = pick(Clean.THEME, base.theme, imported.theme),
            warmup = pick(Clean.WARMUP, base.warmup, imported.warmup),
            warmupMode = pick(Clean.WARMUP_MODE, base.warmupMode, imported.warmupMode),
            avoidLunges = pick(Clean.AVOID_LUNGES, base.avoidLunges, imported.avoidLunges),
        )
        return data.copy(settings = merged, absentSettings = emptySet())
    }

    /** Élément supprimé et sa position d'origine, pour l'annulation. */
    data class Removed<T>(val item: T, val index: Int)

    private companion object {
        const val SESSION_PREFIX = "s_"
        const val CUSTOM_PREFIX = "custom_"

        fun <T> List<T>.upsert(item: T, same: (T) -> Boolean): List<T> {
            val i = indexOfFirst(same)
            return if (i >= 0) toMutableList().apply { set(i, item) } else this + item
        }

        fun <T> List<T>.insertAt(index: Int, item: T): List<T> =
            toMutableList().apply { add(index.coerceIn(0, size), item) }
    }
}
