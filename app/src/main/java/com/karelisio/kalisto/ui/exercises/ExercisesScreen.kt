package com.karelisio.kalisto.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.Catalog
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.LibTab
import com.karelisio.kalisto.domain.Lock
import com.karelisio.kalisto.ui.LibraryUi
import com.karelisio.kalisto.ui.components.CascadeItem
import com.karelisio.kalisto.ui.components.CategoryChips
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.EmptyState
import com.karelisio.kalisto.ui.components.ExerciseBadges
import com.karelisio.kalisto.ui.components.LibTabRow
import com.karelisio.kalisto.ui.components.lockEmoji
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SearchField
import com.karelisio.kalisto.ui.components.rememberCascadeTracker
import com.karelisio.kalisto.ui.theme.KalistoTheme

/** Onglet Exercices (renderLibrary) : bibliothèque par catégorie, recherche, filtres, fiche conseils. */
@Composable
fun ExercisesScreen(
    viewModel: ExercisesViewModel,
    onCreateCustom: () -> Unit,
    onEditCustom: (String) -> Unit,
    onManageEquipment: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    var tipsId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(viewModel) {
        viewModel.deleted.collect { removed ->
            val result = snackbar.showSnackbar(
                message = resources.getString(R.string.custom_deleted, removed.item.name),
                actionLabel = resources.getString(R.string.action_undo),
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(removed)
        }
    }
    ExercisesContent(
        state = state,
        snackbar = snackbar,
        onTabChange = viewModel::setTab,
        onQueryChange = viewModel::setQuery,
        onOnlyAvailableChange = viewModel::setOnlyAvailable,
        onCategoryChange = viewModel::setCategory,
        onOpen = { tipsId = it.id },
        onCreateCustom = onCreateCustom,
        onManageEquipment = onManageEquipment,
    )
    tipsId?.let { id ->
        val exo = state.library.exercise(id)
        if (exo == null) {
            // Supprimé entre-temps : la fiche se ferme.
            LaunchedEffect(id, state.loading) { if (!state.loading) tipsId = null }
        } else {
            ExerciseTipsSheet(
                exercise = exo,
                context = state.library.tipsContext,
                onDismiss = { tipsId = null },
                onManageEquipment = { tipsId = null; onManageEquipment() },
                onEdit = if (exo.custom) { { tipsId = null; onEditCustom(exo.id) } } else null,
                onDelete = if (exo.custom) { { tipsId = null; viewModel.deleteCustom(exo.id) } } else null,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExercisesContent(
    state: ExercisesUiState,
    snackbar: SnackbarHostState,
    onTabChange: (LibTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onOnlyAvailableChange: (Boolean) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onOpen: (Exercise) -> Unit,
    onCreateCustom: () -> Unit,
    onManageEquipment: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex < 2 } }
    val tracker = rememberCascadeTracker()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                LargeFlexibleTopAppBar(
                    title = { Text(stringResource(R.string.tab_exercises)) },
                    subtitle = if (state.loading) null else {
                        { Text(pluralStringResource(R.plurals.exercises_count, state.total, state.total)) }
                    },
                    actions = {
                        TextButton(onClick = onManageEquipment) { Text(stringResource(R.string.action_manage_equipment)) }
                    },
                    scrollBehavior = scrollBehavior,
                )
                LibTabRow(selected = state.filters.tab, onSelect = onTabChange)
            }
        },
        floatingActionButton = {
            // Exercices perso : seulement dans l'onglet Exercices (comme `openCustomExo`).
            if (state.filters.tab == LibTab.EXOS) {
                MediumExtendedFloatingActionButton(
                    onClick = onCreateCustom,
                    expanded = fabExpanded,
                    icon = { ResIcon(R.drawable.ic_add, null) },
                    text = { Text(stringResource(R.string.exercises_custom_fab)) },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("exercises-list"),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 104.dp,
            ),
        ) {
            item(key = "filters") {
                Column(Modifier.padding(top = 8.dp)) {
                    SearchField(state.filters.query, onQueryChange, Modifier.padding(horizontal = 16.dp))
                    Spacer(Modifier.height(8.dp))
                    FilterChip(
                        selected = state.filters.onlyAvailable,
                        onClick = { onOnlyAvailableChange(!state.filters.onlyAvailable) },
                        label = { Text(stringResource(R.string.filter_only_available)) },
                        leadingIcon = if (state.filters.onlyAvailable) {
                            { ResIcon(R.drawable.ic_check, null, Modifier.size(FilterChipDefaults.IconSize)) }
                        } else {
                            null
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    CategoryChips(
                        categories = state.categories,
                        selected = state.filters.category,
                        onSelect = onCategoryChange,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    )
                    val intro = when (state.filters.tab) {
                        LibTab.WARMUP -> R.string.lib_warmup_intro
                        LibTab.STRETCH -> R.string.lib_stretch_intro
                        LibTab.EXOS -> null
                    }
                    if (intro != null) {
                        Text(
                            stringResource(intro),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        )
                    }
                }
            }
            if (!state.loading && state.groups.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        emoji = "🔍",
                        title = stringResource(R.string.exercises_empty_title),
                        message = stringResource(R.string.exercises_empty_message),
                    )
                }
            }
            var offset = 0
            state.groups.forEach { group ->
                val base = offset
                offset += group.exercises.size
                stickyHeader(key = "h_${state.filters.tab}_${group.category}", contentType = "header") {
                    CategoryHeader(group.category, group.exercises.size)
                }
                itemsIndexed(group.exercises, key = { _, e -> e.id }, contentType = { _, _ -> "exercise" }) { i, exo ->
                    CascadeItem(key = exo.id, index = base + i, tracker = tracker, modifier = Modifier.animateItem()) {
                        ExerciseRow(
                            exercise = exo,
                            lock = state.library.lockOf(exo),
                            equipmentLabels = state.library.equipmentLabels,
                            onClick = { onOpen(exo) },
                        )
                    }
                }
            }
        }
    }
}

/** En-tête collant de catégorie. */
@Composable
private fun CategoryHeader(category: String, count: Int) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(category, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            Text("$count", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Ligne de bibliothèque : emoji en forme tonale, nom, badges, muscles ; grisée si verrouillée. */
@Composable
fun ExerciseRow(
    exercise: Exercise,
    lock: Lock?,
    equipmentLabels: Map<String, String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .alpha(if (lock != null) 0.55f else 1f),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            EmojiBadge(emoji = exercise.icon, seed = exercise.id, size = 52.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                ExerciseBadges(exercise, lock, equipmentLabels)
                if (exercise.muscles.isNotEmpty()) {
                    Text(
                        stringResource(R.string.exercise_muscles_line, exercise.muscles.joinToString(" · ")),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(lockEmoji(lock), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExercisesPreview() {
    val exos = listOf(
        Exercise("pushup", "Pompes", "Haut du corps – Push", "💪", ExoType.REPS, 3, 12, 60, muscles = listOf("Pectoraux", "Triceps")),
        Exercise("pull_up", "Tractions", "Haut du corps – Pull", "🧗", ExoType.REPS, 3, 6, 90, equip = "pullupBar"),
        Exercise("plank", "Gainage", "Abdos / Core", "🧘", ExoType.TIME, 3, 30, 30, level = "Débutant"),
    )
    val lib = LibraryUi(exercises = exos, equipment = Equipment(), equipmentLabels = mapOf("pullupBar" to "Barre de traction"))
    KalistoTheme(dynamicColor = false) {
        ExercisesContent(
            state = ExercisesUiState(
                loading = false, library = lib, categories = Catalog.categories(exos),
                groups = Catalog.groupByCategory(exos), total = exos.size,
            ),
            snackbar = SnackbarHostState(),
            onTabChange = {},
            onQueryChange = {}, onOnlyAvailableChange = {}, onCategoryChange = {}, onOpen = {},
            onCreateCustom = {}, onManageEquipment = {},
        )
    }
}
