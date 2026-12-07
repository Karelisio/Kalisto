package com.karelisio.kalisto.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.EquipmentKeys
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.domain.ThemeMode
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.domain.owns
import com.karelisio.kalisto.health.HealthConnectManager
import com.karelisio.kalisto.ui.transfer.ImportUndoActions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: Settings = Settings(),
    val equipmentOwned: Int = 0,
    val equipmentTotal: Int = EquipmentKeys.ALL.size,
)

class SettingsViewModel(
    private val repository: KalistoRepository,
    private val health: HealthConnectManager? = null,
    /** Fait entendre une sonorité (bips du lecteur), même son coupé. */
    private val previewSound: (SoundProfile) -> Unit = {},
) : ViewModel() {

    /** Option « Envoyer vers Health Connect » (l'autorisation est vérifiée à part). */
    val healthEnabled: StateFlow<Boolean> = (health?.enabled ?: flowOf(false))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setHealthEnabled(on: Boolean) {
        val h = health ?: return
        viewModelScope.launch { h.setEnabled(on) }
    }

    val state: StateFlow<SettingsUiState> = combine(repository.settings, repository.equipment) { s, e: Equipment ->
        SettingsUiState(settings = s, equipmentOwned = EquipmentKeys.ALL.count(e::owns))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    /** Bandeau « Données importées · Annuler l'import / Garder ». */
    val importUndo = ImportUndoActions(repository, viewModelScope)

    /** Export au format exact de la PWA (`gatherAllData`). */
    suspend fun exportText(): String = repository.export()

    fun setSound(on: Boolean) = update { it.copy(sound = on) }
    fun setVibrate(on: Boolean) = update { it.copy(vibrate = on) }
    fun setTts(on: Boolean) = update { it.copy(tts = on) }
    fun setSoundProfile(profile: SoundProfile) = update { it.copy(soundProfile = profile) }
    fun preview(profile: SoundProfile) = previewSound(profile)
    fun setTheme(mode: ThemeMode) = update { it.copy(theme = mode) }
    fun setWarmup(on: Boolean) = update { it.copy(warmup = on) }
    fun setWarmupMode(mode: WarmupMode) = update { it.copy(warmupMode = mode) }

    private fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }
}
