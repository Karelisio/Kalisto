package com.karelisio.kalisto.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.domain.ThemeMode
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.reminders.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Réglages, équipement et indicateurs d'état (Preferences DataStore).
 *
 * Une seule instance par processus ([AppContainer][com.karelisio.kalisto.AppContainer]) :
 * DataStore interdit deux instances actives sur le même fichier.
 */
class PreferencesStore(private val store: DataStore<Preferences>) {

    /** Fichier `datastore/kalisto.preferences_pb` (même emplacement qu'avec `preferencesDataStore`). */
    constructor(context: Context) : this(
        PreferenceDataStoreFactory.create { context.applicationContext.preferencesDataStoreFile(FILE_NAME) },
    )

    val settings: Flow<Settings> = store.data.map { it.settings() }
    val equipment: Flow<Equipment> = store.data.map { it.equipment() }
    val importUndoVisible: Flow<Boolean> = store.data.map { it[IMPORT_UNDO_VISIBLE] ?: false }

    /** Présentation (onboarding) terminée ou passée. */
    val onboardingDone: Flow<Boolean> = store.data.map { it[ONBOARDING_DONE] ?: false }

    suspend fun setOnboardingDone(done: Boolean) {
        store.edit { it[ONBOARDING_DONE] = done }
    }

    /** Heure (ms epoch) de la dernière vérification de mise à jour réussie ou tentée, 0 sinon. */
    suspend fun lastUpdateCheck(): Long = current()[UPDATE_LAST_CHECK] ?: 0L

    suspend fun setLastUpdateCheck(epochMs: Long) {
        store.edit { it[UPDATE_LAST_CHECK] = epochMs }
    }

    /** Tag de la version que l'utilisateur a choisi d'ignorer (« Plus tard »), ou null. */
    suspend fun ignoredUpdate(): String? = current()[UPDATE_IGNORED]

    suspend fun setIgnoredUpdate(tag: String) {
        store.edit { it[UPDATE_IGNORED] = tag }
    }

    /** Dernière version dont les nouveautés ont été vues (`lastSeenBuild` de material-design), ou null. */
    suspend fun lastSeenVersion(): String? = current()[LAST_SEEN_VERSION]

    suspend fun setLastSeenVersion(version: String) {
        store.edit { it[LAST_SEEN_VERSION] = version }
    }

    /** Rappels d'entraînement (jours, heure, activés). */
    val reminders: Flow<ReminderSettings> = store.data.map { it.reminders() }

    suspend fun setReminders(settings: ReminderSettings) {
        store.edit {
            it[REMINDER_ENABLED] = settings.enabled
            it[REMINDER_DAYS] = ReminderSettings.encodeDays(settings.days)
            it[REMINDER_HOUR] = settings.hour
            it[REMINDER_MINUTE] = settings.minute
        }
    }

    /** Envoi des séances enregistrées vers Health Connect (désactivé par défaut). */
    val healthConnectEnabled: Flow<Boolean> = store.data.map { it[HEALTH_CONNECT] ?: false }

    suspend fun setHealthConnectEnabled(enabled: Boolean) {
        store.edit { it[HEALTH_CONNECT] = enabled }
    }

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
        const val FILE_NAME = "kalisto"
        private val SOUND = booleanPreferencesKey("sound")
        private val VIBRATE = booleanPreferencesKey("vibrate")
        private val TTS = booleanPreferencesKey("tts")

        // Réglages de la version material-design (relus à l'import, réexportés).
        private val SOUND_PROFILE = stringPreferencesKey("soundProfile")
        private val THEME = stringPreferencesKey("theme")
        private val WARMUP = booleanPreferencesKey("warmup")
        private val WARMUP_MODE = stringPreferencesKey("warmupMode")
        private val AVOID_LUNGES = booleanPreferencesKey("avoidLunges")
        private val PULLUP_BAR = booleanPreferencesKey("equip_pullupBar")
        private val DIP_BAR = booleanPreferencesKey("equip_dipBar")
        private val CHAIR = booleanPreferencesKey("equip_chair")
        private val BENCH = booleanPreferencesKey("equip_bench")
        private val BANDS = booleanPreferencesKey("equip_bands")
        private val INITIALIZED = booleanPreferencesKey("initialized")
        private val IMPORT_UNDO_VISIBLE = booleanPreferencesKey("importUndoVisible")
        private val ONBOARDING_DONE = booleanPreferencesKey("onboardingDone")
        private val UPDATE_LAST_CHECK = longPreferencesKey("updateLastCheck")
        private val UPDATE_IGNORED = stringPreferencesKey("updateIgnoredTag")
        private val REMINDER_ENABLED = booleanPreferencesKey("reminderEnabled")
        private val REMINDER_DAYS = stringPreferencesKey("reminderDays")
        private val REMINDER_HOUR = intPreferencesKey("reminderHour")
        private val REMINDER_MINUTE = intPreferencesKey("reminderMinute")
        private val HEALTH_CONNECT = booleanPreferencesKey("healthConnectEnabled")
        private val LAST_SEEN_VERSION = stringPreferencesKey("lastSeenVersion")

        fun Preferences.reminders(): ReminderSettings {
            val d = ReminderSettings()
            return ReminderSettings(
                enabled = this[REMINDER_ENABLED] ?: d.enabled,
                days = this[REMINDER_DAYS]?.let(ReminderSettings::decodeDays) ?: d.days,
                hour = (this[REMINDER_HOUR] ?: d.hour).coerceIn(0, 23),
                minute = (this[REMINDER_MINUTE] ?: d.minute).coerceIn(0, 59),
            )
        }

        fun Preferences.settings(): Settings {
            val d = Settings()
            return Settings(
                sound = this[SOUND] ?: d.sound,
                vibrate = this[VIBRATE] ?: d.vibrate,
                soundProfile = this[SOUND_PROFILE]?.let(SoundProfile::fromCode) ?: d.soundProfile,
                theme = this[THEME]?.let(ThemeMode::fromCode) ?: d.theme,
                warmup = this[WARMUP] ?: d.warmup,
                warmupMode = this[WARMUP_MODE]?.let(WarmupMode::fromCode) ?: d.warmupMode,
                avoidLunges = this[AVOID_LUNGES] ?: d.avoidLunges,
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
            this[SOUND_PROFILE] = s.soundProfile.code
            this[THEME] = s.theme.code
            this[WARMUP] = s.warmup
            this[WARMUP_MODE] = s.warmupMode.code
            this[AVOID_LUNGES] = s.avoidLunges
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
