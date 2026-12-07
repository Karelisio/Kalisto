package com.karelisio.kalisto.data

import com.karelisio.kalisto.data.db.EntityMapper
import com.karelisio.kalisto.data.db.KalistoDatabase
import com.karelisio.kalisto.data.prefs.PreferencesStore
import com.karelisio.kalisto.data.prefs.PreferencesStore.Companion.equipment
import com.karelisio.kalisto.data.prefs.PreferencesStore.Companion.settings
import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.Session
import androidx.room3.withReadTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [DataStorage] de production : listes dans Room, réglages et indicateurs dans DataStore. */
class RoomDataStorage(
    private val db: KalistoDatabase,
    private val prefs: PreferencesStore,
) : DataStorage {

    private val dao = db.dao()

    override val sessions: Flow<List<Session>> = dao.observeSessions().map { rows ->
        rows.map { EntityMapper.session(it.session, it.exos) }
    }
    override val customExos: Flow<List<CustomExo>> = dao.observeCustomExos().map { rows ->
        rows.map(EntityMapper::customExo)
    }
    override val logs: Flow<List<Log>> = dao.observeLogs().map { rows ->
        rows.map { EntityMapper.log(it.log, it.exos) }
    }
    override val settings = prefs.settings
    override val equipment = prefs.equipment
    override val importUndoVisible = prefs.importUndoVisible

    override suspend fun snapshot(): AppData {
        val lists = db.withReadTransaction {
            AppData(
                sessions = EntityMapper.sessions(dao.sessions(), dao.sessionExos()),
                customExos = dao.customExos().map(EntityMapper::customExo),
                logs = EntityMapper.logs(dao.logs(), dao.logExos()),
            )
        }
        val p = prefs.current()
        return lists.copy(settings = p.settings(), equipment = p.equipment())
    }

    override suspend fun replace(data: AppData) {
        if (data.sessions != null || data.customExos != null || data.logs != null) {
            dao.replaceAll(
                sessions = data.sessions?.let(EntityMapper::sessionRows),
                customExos = data.customExos?.let(EntityMapper::customExoRows),
                logs = data.logs?.let(EntityMapper::logRows),
            )
        }
        prefs.write(data.settings, data.equipment)
    }

    override suspend fun isInitialized() = prefs.isInitialized()
    override suspend fun setInitialized() = prefs.setInitialized()
    override suspend fun setImportUndoVisible(visible: Boolean) = prefs.setImportUndoVisible(visible)
}
