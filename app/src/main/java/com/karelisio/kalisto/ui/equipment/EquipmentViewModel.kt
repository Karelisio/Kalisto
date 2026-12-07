package com.karelisio.kalisto.ui.equipment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.EquipmentKeys
import com.karelisio.kalisto.domain.owns
import com.karelisio.kalisto.domain.with
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Une ligne d'équipement : libellé et explication de EQUIPMENT_LABELS / NOTES. */
data class EquipmentItemUi(
    val key: String,
    val label: String,
    val note: String,
    val owned: Boolean,
    /** Exercices (intégrés et perso) qui demandent ce matériel ou proposent l'élastique. */
    val related: Int,
)

data class EquipmentUiState(
    val loading: Boolean = true,
    val items: List<EquipmentItemUi> = emptyList(),
    /** « Éviter les fentes » (`avoidLunges`). */
    val avoidLunges: Boolean = false,
)

class EquipmentViewModel(private val repository: KalistoRepository) : ViewModel() {

    private val library = repository.library

    val state: StateFlow<EquipmentUiState> = combine(repository.equipment, repository.customExos, repository.settings) { eq: Equipment, custom, settings ->
        val catalog = library.catalog(custom)
        val keys = library.equipmentLabels.keys.ifEmpty { EquipmentKeys.ALL }
        EquipmentUiState(
            loading = false,
            items = keys.map { key ->
                EquipmentItemUi(
                    key = key,
                    label = library.equipmentLabels[key] ?: key,
                    note = library.equipmentNotes[key].orEmpty(),
                    owned = eq.owns(key),
                    related = catalog.count { it.equip == key || (key == EquipmentKeys.BANDS && it.bandTip != null) },
                )
            },
            avoidLunges = settings.avoidLunges,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EquipmentUiState())

    fun setAvoidLunges(on: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(avoidLunges = on) } }
    }

    fun setOwned(key: String, owned: Boolean) {
        viewModelScope.launch { repository.updateEquipment { it.with(key, owned) } }
    }
}
