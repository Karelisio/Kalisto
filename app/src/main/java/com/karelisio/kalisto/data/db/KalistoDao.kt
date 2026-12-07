package com.karelisio.kalisto.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class KalistoDao {

    // ---------- Lecture observable (écrans) ----------

    @Transaction
    @Query("SELECT * FROM sessions ORDER BY position")
    abstract fun observeSessions(): Flow<List<SessionWithExos>>

    @Query("SELECT * FROM custom_exos ORDER BY position")
    abstract fun observeCustomExos(): Flow<List<CustomExoEntity>>

    @Transaction
    @Query("SELECT * FROM logs ORDER BY position")
    abstract fun observeLogs(): Flow<List<LogWithExos>>

    // ---------- Lecture ponctuelle (export, sauvegarde d'import) ----------

    @Query("SELECT * FROM sessions ORDER BY position")
    abstract suspend fun sessions(): List<SessionEntity>

    @Query("SELECT * FROM session_exos ORDER BY sessionId, position")
    abstract suspend fun sessionExos(): List<SessionExoEntity>

    @Query("SELECT * FROM custom_exos ORDER BY position")
    abstract suspend fun customExos(): List<CustomExoEntity>

    @Query("SELECT * FROM logs ORDER BY position")
    abstract suspend fun logs(): List<LogEntity>

    @Query("SELECT * FROM log_exos ORDER BY logRowId, position")
    abstract suspend fun logExos(): List<LogExoEntity>

    // ---------- Écriture ----------

    @Insert
    protected abstract suspend fun insertSessions(rows: List<SessionEntity>)

    @Insert
    protected abstract suspend fun insertSessionExos(rows: List<SessionExoEntity>)

    @Insert
    protected abstract suspend fun insertCustomExos(rows: List<CustomExoEntity>)

    @Insert
    protected abstract suspend fun insertLogs(rows: List<LogEntity>)

    @Insert
    protected abstract suspend fun insertLogExos(rows: List<LogExoEntity>)

    // Enfants supprimés explicitement (en plus du ON DELETE CASCADE).
    @Query("DELETE FROM session_exos")
    protected abstract suspend fun deleteSessionExos()

    @Query("DELETE FROM sessions")
    protected abstract suspend fun deleteSessions()

    @Query("DELETE FROM custom_exos")
    protected abstract suspend fun deleteCustomExos()

    @Query("DELETE FROM log_exos")
    protected abstract suspend fun deleteLogExos()

    @Query("DELETE FROM logs")
    protected abstract suspend fun deleteLogs()

    /**
     * Remplace les sections fournies (null = section inchangée) en UNE transaction :
     * en cas d'échec, rien n'est modifié.
     */
    @Transaction
    open suspend fun replaceAll(
        sessions: Pair<List<SessionEntity>, List<SessionExoEntity>>?,
        customExos: List<CustomExoEntity>?,
        logs: Pair<List<LogEntity>, List<LogExoEntity>>?,
    ) {
        if (sessions != null) {
            deleteSessionExos()
            deleteSessions()
            insertSessions(sessions.first)
            insertSessionExos(sessions.second)
        }
        if (customExos != null) {
            deleteCustomExos()
            insertCustomExos(customExos)
        }
        if (logs != null) {
            deleteLogExos()
            deleteLogs()
            insertLogs(logs.first)
            insertLogExos(logs.second)
        }
    }
}
