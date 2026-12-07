package com.karelisio.kalisto.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kalistoPreferences: DataStore<Preferences> by preferencesDataStore(name = "kalisto")

/** Réglages, équipement et indicateurs d'état (Preferences DataStore). */
class PreferencesStore(private val store: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.kalistoPreferences)

    val settings: Flow<Settings> = store.data.map { it.settings() }
    val equipment: Flow<Equipment> = store.data.map { it.equipment() }
    val importUndoVisible: Flow<Boolean> = store.data.map { it[IMPORT_UNDO_VISIBLE] ?: false }

    suspend fun current(): Preferences = store.data.first()

    suspend fun isInitialized(): Boolean = current()[INITIALIZED] ?: false

    suspend fun setInitialized() {
        store.edit { it[INITIALIZED] = true }
    }

    suspend fun setImportUndoVisible(visible: Boolean) {
        store.edit { it[IMPORT_UNDO_VISIBLE] = visible }
    }

    /** Écrit les sections fournies en une seule modification atomique. */
    suspend fun write(settings: Settings?, equipment: Equipment?) {
        if (settings == null && equipment == null) return
        store.edit { prefs ->
            settings?.let { prefs.putSettings(it) }
            equipment?.let { prefs.putEquipment(it) }
        }
    }

    companion object {
        private val SOUND = booleanPreferencesKey("sound")
        private val VIBRATE = booleanPreferencesKey("vibrate")
        private val TTS = booleanPreferencesKey("tts")
        private val PULLUP_BAR = booleanPreferencesKey("equip_pullupBar")
        private val DIP_BAR = booleanPreferencesKey("equip_dipBar")
        private val CHAIR = booleanPreferencesKey("equip_chair")
        private val BENCH = booleanPreferencesKey("equip_bench")
        private val BANDS = booleanPreferencesKey("equip_bands")
        private val INITIALIZED = booleanPreferencesKey("initialized")
        private val IMPORT_UNDO_VISIBLE = booleanPreferencesKey("importUndoVisible")

        fun Preferences.settings(): Settings {
            val d = Settings()
            return Settings(
                sound = this[SOUND] ?: d.sound,
                vibrate = this[VIBRATE] ?: d.vibrate,
                tts = this[TTS] ?: d.tts,
            )
        }

        fun Preferences.equipment(): Equipment {
            val d = Equipment()
            return Equipment(
                pullupBar = this[PULLUP_BAR] ?: d.pullupBar,
                dipBar = this[DIP_BAR] ?: d.dipBar,
                chair = this[CHAIR] ?: d.chair,
                bench = this[BENCH] ?: d.bench,
                bands = this[BANDS] ?: d.bands,
            )
        }

        private fun MutablePreferences.putSettings(s: Settings) {
            this[SOUND] = s.sound
            this[VIBRATE] = s.vibrate
            this[TTS] = s.tts
        }

        private fun MutablePreferences.putEquipment(e: Equipment) {
            this[PULLUP_BAR] = e.pullupBar
            this[DIP_BAR] = e.dipBar
            this[CHAIR] = e.chair
            this[BENCH] = e.bench
            this[BANDS] = e.bands
        }
    }
}
