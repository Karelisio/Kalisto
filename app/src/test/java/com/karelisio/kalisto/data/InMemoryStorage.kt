package com.karelisio.kalisto.data

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Faux [DataStorage] en mémoire, pour tester le dépôt sans Room ni DataStore. */
class InMemoryStorage(initial: AppData = AppData()) : DataStorage {

    private val state = MutableStateFlow(
        AppData(
            sessions = initial.sessions.orEmpty(),
            customExos = initial.customExos.orEmpty(),
            settings = initial.settings ?: Settings(),
            equipment = initial.equipment ?: Equipment(),
            logs = initial.logs.orEmpty(),
        ),
    )
    var initialized = false
    val undoVisible = MutableStateFlow(false)
    var replaceCount = 0
        private set

    override val sessions = state.map { it.sessions.orEmpty() }
    override val customExos = state.map { it.customExos.orEmpty() }
    override val logs = state.map { it.logs.orEmpty() }
    override val settings = state.map { it.settings ?: Settings() }
    override val equipment = state.map { it.equipment ?: Equipment() }
    override val importUndoVisible = undoVisible

    override suspend fun snapshot(): AppData = state.value

    override suspend fun replace(data: AppData) {
        replaceCount++
        val s = state.value
        state.value = AppData(
            sessions = data.sessions ?: s.sessions,
            customExos = data.customExos ?: s.customExos,
            settings = data.settings ?: s.settings,
            equipment = data.equipment ?: s.equipment,
            logs = data.logs ?: s.logs,
        )
    }

    override suspend fun isInitialized() = initialized
    override suspend fun setInitialized() {
        initialized = true
    }

    override suspend fun setImportUndoVisible(visible: Boolean) {
        undoVisible.value = visible
    }
}

class InMemoryBackup(var text: String? = null) : BackupStore {
    override suspend fun read(): String? = text
    override suspend fun write(text: String) {
        this.text = text
    }
}
