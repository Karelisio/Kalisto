package com.karelisio.kalisto.ui.customexo

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.ExoBounds
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.ui.navigation.CustomExoEditorRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Formulaire d'exercice perso. Bornes de `cleanCustomExo` appliquées à la saisie et à l'enregistrement. */
data class CustomExoForm(
    val name: String = "",
    val cat: String = DEFAULT_CATEGORY,
    val type: ExoType = ExoType.REPS,
    val icon: String = DEFAULT_ICON,
    val sets: Int = 3,
    val value: Int = ExoBounds.defaultValue(ExoType.REPS),
    val rest: Int = 45,
    val equip: String? = null,
    val muscles: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
) {
    companion object {
        const val DEFAULT_CATEGORY = "Haut du corps – Push"
        const val DEFAULT_ICON = "⭐"
        const val MAX_NAME = 200
        const val MAX_CAT = 60
        const val MAX_ICON = 16
        const val MAX_MUSCLES = 12
        const val MAX_MUSCLE_LEN = 60
        const val MAX_TIPS = 12
        const val MAX_TIP_LEN = 1000

        /** Catégories proposées par la PWA (select `customCat`). */
        val CATEGORIES = listOf("Haut du corps – Push", "Haut du corps – Pull", "Bas du corps", "Abdos / Core", "Cardio")

        val ICON_SUGGESTIONS = listOf("⭐", "💪", "🦵", "🔥", "🧘", "🏃", "🤸", "🏋️", "🦾", "🍑", "🧗", "⚡")
    }
}

data class CustomExoUiState(
    val loading: Boolean = true,
    val exoId: String? = null,
    val form: CustomExoForm = CustomExoForm(),
    val dirty: Boolean = false,
    val nameError: Boolean = false,
    val saving: Boolean = false,
    val finished: Boolean = false,
    val equipmentLabels: Map<String, String> = emptyMap(),
) {
    val isNew: Boolean get() = exoId == null
}

class CustomExoEditorViewModel(
    private val repository: KalistoRepository,
    savedState: SavedStateHandle,
) : ViewModel() {

    private val requestedId: String? = savedState.toRoute<CustomExoEditorRoute>().exoId

    private val _state = MutableStateFlow(CustomExoUiState())
    val state: StateFlow<CustomExoUiState> = _state.asStateFlow()

    private var original = CustomExoForm()

    /** Champs non édités ici (niveau, conseil élastique) : conservés tels quels. */
    private var existing: CustomExo? = null

    init {
        viewModelScope.launch {
            val exo = requestedId?.let { id -> repository.customExos.first().firstOrNull { it.id == id } }
            existing = exo
            original = exo?.let {
                CustomExoForm(
                    name = it.name, cat = it.cat, type = it.type, icon = it.icon, sets = it.sets, value = it.value,
                    rest = it.rest, equip = it.equip, muscles = it.muscles, tips = it.tips,
                )
            } ?: CustomExoForm()
            _state.value = CustomExoUiState(
                loading = false,
                exoId = exo?.id,
                form = original,
                equipmentLabels = repository.library.equipmentLabels,
            )
        }
    }

    fun update(transform: (CustomExoForm) -> CustomExoForm) {
        _state.update { s ->
            if (s.loading) return@update s
            val form = transform(s.form)
            s.copy(form = form, dirty = form != original, nameError = s.nameError && form.name.isBlank())
        }
    }

    fun setName(v: String) = update { it.copy(name = v.take(CustomExoForm.MAX_NAME)) }
    /** `cleanIcon` : au plus 16 unités UTF-16 (on refuse plutôt que de couper un emoji en deux). */
    fun setIcon(v: String) = update { if (v.trim().length <= CustomExoForm.MAX_ICON) it.copy(icon = v.trim()) else it }
    fun setCategory(v: String) = update { it.copy(cat = v.take(CustomExoForm.MAX_CAT)) }
    fun setEquip(v: String?) = update { it.copy(equip = v) }

    /** Changer de type remet la valeur par défaut du nouveau type si l'ancienne était celle par défaut. */
    fun setType(type: ExoType) = update { f ->
        val value = if (f.value == ExoBounds.defaultValue(f.type)) ExoBounds.defaultValue(type) else f.value
        f.copy(type = type, value = value)
    }

    fun setSets(v: Int) = update { it.copy(sets = v.coerceIn(ExoBounds.SETS)) }
    fun setValue(v: Int) = update { it.copy(value = v.coerceIn(ExoBounds.VALUE)) }
    fun setRest(v: Int) = update { it.copy(rest = v.coerceIn(ExoBounds.REST)) }

    fun addMuscle(m: String) = update { f ->
        val t = m.trim().take(CustomExoForm.MAX_MUSCLE_LEN)
        if (t.isEmpty() || t in f.muscles || f.muscles.size >= CustomExoForm.MAX_MUSCLES) f else f.copy(muscles = f.muscles + t)
    }

    fun removeMuscle(index: Int) = update { f -> f.copy(muscles = f.muscles.filterIndexed { i, _ -> i != index }) }

    fun addTip(t: String) = update { f ->
        val tip = t.trim().take(CustomExoForm.MAX_TIP_LEN)
        if (tip.isEmpty() || f.tips.size >= CustomExoForm.MAX_TIPS) f else f.copy(tips = f.tips + tip)
    }

    fun removeTip(index: Int) = update { f -> f.copy(tips = f.tips.filterIndexed { i, _ -> i != index }) }

    fun save() {
        val s = _state.value
        if (s.loading || s.saving) return
        if (s.form.name.isBlank()) {
            _state.update { it.copy(nameError = true) }
            return
        }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val f = s.form
            val base = existing
            repository.saveCustomExo(
                CustomExo(
                    id = s.exoId.orEmpty(),
                    name = f.name.trim(),
                    cat = f.cat,
                    type = f.type,
                    icon = f.icon,
                    sets = f.sets,
                    value = f.value,
                    rest = f.rest,
                    equip = f.equip,
                    level = base?.level,
                    bandTip = base?.bandTip,
                    muscles = f.muscles,
                    tips = f.tips,
                ),
            )
            _state.update { it.copy(saving = false, dirty = false, finished = true) }
        }
    }
}
