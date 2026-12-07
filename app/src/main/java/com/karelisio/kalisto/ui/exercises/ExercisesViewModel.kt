package com.karelisio.kalisto.ui.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.domain.Catalog
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.LibTab
import com.karelisio.kalisto.ui.LibraryUi
import com.karelisio.kalisto.ui.libraryUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExerciseFilters(
    /** Onglet affiché (`LIB_TABS`) ; la recherche et les catégories portent sur cet onglet. */
    val tab: LibTab = LibTab.EXOS,
    val query: String = "",
    val onlyAvailable: Boolean = false,
    val category: String? = null,
)

data class ExercisesUiState(
    val loading: Boolean = true,
    val library: LibraryUi = LibraryUi(),
    val filters: ExerciseFilters = ExerciseFilters(),
    val categories: List<String> = emptyList(),
    val groups: List<Catalog.Group> = emptyList(),
    val total: Int = 0,
)

class ExercisesViewModel(private val repository: KalistoRepository) : ViewModel() {

    private val filters = MutableStateFlow(ExerciseFilters())

    val state: StateFlow<ExercisesUiState> = combine(repository.libraryUi(), filters) { lib, f ->
        val inTab = Catalog.forTab(lib.all, f.tab)
        val visible = Catalog.filter(inTab, lib.equipment, f.query, f.onlyAvailable, f.category, lib.avoidLunges)
        ExercisesUiState(
            loading = false,
            library = lib,
            filters = f,
            categories = Catalog.categories(inTab),
            groups = Catalog.groupByCategory(visible),
            total = visible.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExercisesUiState())

    private val deletions = Channel<KalistoRepository.Removed<CustomExo>>(Channel.BUFFERED)
    val deleted: Flow<KalistoRepository.Removed<CustomExo>> = deletions.receiveAsFlow()

    /** Changer d'onglet garde la recherche (comme `libSearch`) mais remet « Toutes » les catégories. */
    fun setTab(tab: LibTab) = filters.update { if (it.tab == tab) it else it.copy(tab = tab, category = null) }
    fun setQuery(q: String) = filters.update { it.copy(query = q) }
    fun setOnlyAvailable(on: Boolean) = filters.update { it.copy(onlyAvailable = on) }
    fun setCategory(cat: String?) = filters.update { it.copy(category = cat) }

    fun deleteCustom(id: String) {
        viewModelScope.launch { repository.deleteCustomExo(id)?.let { deletions.send(it) } }
    }

    fun undoDelete(removed: KalistoRepository.Removed<CustomExo>) {
        viewModelScope.launch { repository.restoreCustomExo(removed.item, removed.index) }
    }
}
