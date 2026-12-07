package com.karelisio.kalisto.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.ExoBounds
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.withFlexType
import com.karelisio.kalisto.ui.LibraryUi
import com.karelisio.kalisto.ui.libraryUi
import com.karelisio.kalisto.ui.navigation.SessionEditorRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Exercice du brouillon ; [key] stable pour la liste réordonnable (un exercice peut être en double). */
data class DraftExo(val key: Long, val exo: SessionExo)

data class EditorUiState(
    val loading: Boolean = true,
    /** Id de la séance éditée ; null = nouvelle séance (id généré à l'enregistrement). */
    val sessionId: String? = null,
    val name: String = "",
    val exos: List<DraftExo> = emptyList(),
    val dirty: Boolean = false,
    val saving: Boolean = false,
    /** Vrai une fois enregistrée : l'écran se ferme. */
    val finished: Boolean = false,
) {
    val isNew: Boolean get() = sessionId == null
    val canSave: Boolean get() = !loading && !saving && exos.isNotEmpty()

    /** Aperçu de la séance (calculs de durée en direct). */
    fun preview(): Session = Session(id = sessionId.orEmpty(), name = name, exos = exos.map { it.exo })
}

/** Champ réglable d'un exercice du brouillon. */
enum class ExoField { SETS, VALUE, REST }

class SessionEditorViewModel(
    private val repository: KalistoRepository,
    savedState: SavedStateHandle,
    private val defaultName: String,
) : ViewModel() {

    private val requestedId: String? = savedState.toRoute<SessionEditorRoute>().sessionId

    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    val library: StateFlow<LibraryUi> = repository.libraryUi()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUi())

    private var nextKey = 0L
    private var originalName = ""
    private var originalExos: List<SessionExo> = emptyList()

    /** `restBetween` de la séance éditée, réécrit tel quel. */
    private var restBetween: Double? = null

    init {
        viewModelScope.launch {
            val existing = requestedId?.let { id -> repository.sessions.first().firstOrNull { it.id == id } }
            originalName = existing?.name ?: defaultName
            originalExos = existing?.exos.orEmpty()
            restBetween = existing?.restBetween
            _state.value = EditorUiState(
                loading = false,
                sessionId = existing?.id,
                name = originalName,
                exos = originalExos.map(::draft),
            )
        }
    }

    private fun draft(exo: SessionExo) = DraftExo(nextKey++, exo)

    fun setName(name: String) = edit { it.copy(name = name.take(MAX_NAME)) }

    /** Ajoute les exercices choisis, avec leurs valeurs par défaut, dans l'ordre de sélection. */
    fun addExercises(exercises: List<Exercise>) = edit { s -> s.copy(exos = s.exos + exercises.map { draft(it.toSessionExo()) }) }

    fun remove(key: Long) = edit { s -> s.copy(exos = s.exos.filterNot { it.key == key }) }

    /** Déplacement par glisser : clés des éléments source et cible. */
    fun move(fromKey: Any, toKey: Any) = edit { s ->
        val from = s.exos.indexOfFirst { it.key == fromKey }
        val to = s.exos.indexOfFirst { it.key == toKey }
        if (from < 0 || to < 0 || from == to) return@edit s
        s.copy(exos = s.exos.toMutableList().apply { add(to, removeAt(from)) })
    }

    /** Stepper : séries ±1, valeur ±1 rep / ±5 s, repos ±15 s (bornes de la PWA). */
    fun step(key: Long, field: ExoField, direction: Int) = updateExo(key) { e ->
        when (field) {
            ExoField.SETS -> e.copy(sets = ExoBounds.stepSets(e.sets, direction * ExoBounds.SETS_STEP))
            ExoField.VALUE -> e.copy(value = ExoBounds.stepValue(e.value, direction * ExoBounds.valueStep(e.type), e.type))
            ExoField.REST -> e.copy(rest = ExoBounds.stepRest(e.rest, direction * ExoBounds.REST_STEP))
        }
    }

    /** Saisie directe, bornée comme `cleanExo` (1-99, 1-9999, 0-3600) et le stepper (≥ 5 s en durée). */
    fun set(key: Long, field: ExoField, value: Int) = updateExo(key) { e ->
        when (field) {
            ExoField.SETS -> e.copy(sets = value.coerceIn(ExoBounds.SETS))
            ExoField.VALUE -> e.copy(value = value.coerceIn(ExoBounds.valueRange(e.type)))
            ExoField.REST -> e.copy(rest = value.coerceIn(ExoBounds.REST))
        }
    }

    /**
     * « ⏱ Durée / 🔁 Reps » d'un échauffement : durée de référence de la bibliothèque, ou
     * `FLEX_DEFAULT_REPS` répétitions.
     */
    fun setType(key: Long, type: ExoType) = updateExo(key) { e ->
        val lib = library.value
        e.withFlexType(type, lib.exercise(e.libId), lib.flexDefaultReps)
    }

    /** Unilatéral (un côté puis l'autre), repris de l'exercice source à l'ajout. */
    fun setSides(key: Long, sides: Boolean) = updateExo(key) { it.copy(sides = sides) }

    fun save() {
        val s = _state.value
        if (!s.canSave) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val session = Session(
                id = s.sessionId.orEmpty(),
                name = s.name,
                restBetween = restBetween,
                exos = s.exos.map { it.exo },
            )
            repository.saveSession(session)
            _state.update { it.copy(saving = false, dirty = false, finished = true) }
        }
    }

    private fun updateExo(key: Long, transform: (SessionExo) -> SessionExo) = edit { s ->
        s.copy(exos = s.exos.map { if (it.key == key) it.copy(exo = transform(it.exo)) else it })
    }

    private inline fun edit(crossinline transform: (EditorUiState) -> EditorUiState) {
        _state.update { current ->
            if (current.loading) return@update current
            val next = transform(current)
            next.copy(dirty = next.name != originalName || next.exos.map { it.exo } != originalExos)
        }
    }

    private companion object {
        const val MAX_NAME = 200
    }
}
