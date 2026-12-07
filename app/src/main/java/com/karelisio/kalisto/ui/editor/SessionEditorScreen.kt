package com.karelisio.kalisto.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.ExoBounds
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.SessionMath
import com.karelisio.kalisto.ui.LibraryUi
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.DiscardChangesDialog
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.EmptyState
import com.karelisio.kalisto.ui.components.NumberEntryDialog
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.Stepper
import com.karelisio.kalisto.ui.exercises.ExerciseTipsSheet
import com.karelisio.kalisto.ui.navigation.sessionSharedKey
import com.karelisio.kalisto.ui.navigation.sharedSessionBounds
import com.karelisio.kalisto.ui.theme.KalistoTheme
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** Saisie directe en cours : exercice, champ, valeur actuelle. */
private data class NumberEdit(val key: Long, val field: ExoField, val value: Int)

/**
 * Éditeur de séance (renderBuilder) : nom, exercices réordonnables par glisser, steppers,
 * ajout depuis la bibliothèque, enregistrement ; brouillon non enregistré → confirmation.
 */
@Composable
fun SessionEditorScreen(
    viewModel: SessionEditorViewModel,
    onClose: () -> Unit,
    onStart: (String) -> Unit,
    onManageEquipment: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val library by viewModel.library.collectAsStateWithLifecycle()
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.finished) { if (state.finished) onClose() }
    BackHandler(enabled = state.dirty && !state.finished) { confirmDiscard = true }

    SessionEditorContent(
        state = state,
        library = library,
        onBack = { if (state.dirty) confirmDiscard = true else onClose() },
        onSave = viewModel::save,
        onNameChange = viewModel::setName,
        onAdd = viewModel::addExercises,
        onRemove = viewModel::remove,
        onMove = viewModel::move,
        onStep = viewModel::step,
        onSet = viewModel::set,
        onType = viewModel::setType,
        onSides = viewModel::setSides,
        onStart = onStart,
        onManageEquipment = onManageEquipment,
    )

    if (confirmDiscard) {
        DiscardChangesDialog(
            onDiscard = { confirmDiscard = false; onClose() },
            onKeepEditing = { confirmDiscard = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionEditorContent(
    state: EditorUiState,
    library: LibraryUi,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onNameChange: (String) -> Unit,
    onAdd: (List<Exercise>) -> Unit,
    onRemove: (Long) -> Unit,
    onMove: (Any, Any) -> Unit,
    onStep: (Long, ExoField, Int) -> Unit,
    onSet: (Long, ExoField, Int) -> Unit,
    onStart: (String) -> Unit,
    onManageEquipment: () -> Unit,
    onType: (Long, ExoType) -> Unit = { _, _ -> },
    onSides: (Long, Boolean) -> Unit = { _, _ -> },
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(listState) { from, to ->
        onMove(from.key, to.key)
        haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    var tipsFor by remember { mutableStateOf<SessionExo?>(null) }
    var numberEdit by remember { mutableStateOf<NumberEdit?>(null) }
    val shape = MaterialTheme.shapes.extraLarge

    Scaffold(
        modifier = Modifier.sharedSessionBounds(sessionSharedKey(state.sessionId), shape),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.editor_new_title else R.string.editor_edit_title)) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    Button(onClick = onSave, enabled = state.canSave, modifier = Modifier.padding(end = 8.dp)) {
                        ResIcon(R.drawable.ic_check, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_save))
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "name") {
                Column {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = onNameChange,
                        label = { Text(stringResource(R.string.editor_name_label)) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.editor_rest_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item(key = "header") {
                val preview = state.preview()
                Column(Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.editor_exercises_header, state.exos.size), style = MaterialTheme.typography.headlineSmall)
                    if (state.exos.isNotEmpty()) {
                        val sets = SessionMath.totalSets(preview)
                        Text(
                            pluralStringResource(R.plurals.session_sets, sets, sets) + " · " +
                                stringResource(R.string.session_minutes, SessionMath.estimatedMinutes(preview)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (state.exos.isEmpty()) {
                item(key = "empty") {
                    EmptyState(emoji = "➕", title = stringResource(R.string.editor_add_exercises), message = stringResource(R.string.editor_empty))
                }
            }
            items(state.exos, key = { it.key }) { draft ->
                ReorderableItem(reorderState, key = draft.key) { isDragging ->
                    val source = library.exercise(draft.exo.libId)
                    ExoEditorCard(
                        draft = draft,
                        dragging = isDragging,
                        equipmentLabel = source?.equip?.let { library.equipmentLabels[it] ?: it },
                        isWarmup = source?.flex == FlexKind.WARMUP,
                        canHaveSides = draft.exo.type == ExoType.TIME || draft.exo.sides == true || source?.sides == true,
                        onType = { onType(draft.key, it) },
                        onSides = { onSides(draft.key, it) },
                        onTips = { tipsFor = draft.exo },
                        onRemove = { onRemove(draft.key) },
                        onStep = { field, dir -> onStep(draft.key, field, dir) },
                        onEditNumber = { field, value -> numberEdit = NumberEdit(draft.key, field, value) },
                    )
                }
            }
            item(key = "add") {
                FilledTonalButton(onClick = { pickerOpen = true }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    ResIcon(R.drawable.ic_add, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.editor_add_exercises))
                }
            }
            state.sessionId?.let { id ->
                item(key = "start") {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { onStart(id) }, enabled = !state.dirty, modifier = Modifier.fillMaxWidth()) {
                            ResIcon(R.drawable.ic_play, null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.action_start))
                        }
                        if (state.dirty) {
                            Text(
                                stringResource(R.string.editor_start_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (pickerOpen) {
        ExercisePickerSheet(
            library = library,
            onDismiss = { pickerOpen = false },
            onAdd = { picked -> onAdd(picked); pickerOpen = false },
            onManageEquipment = { pickerOpen = false; onManageEquipment() },
        )
    }
    tipsFor?.let { exo ->
        // Exercice introuvable (perso supprimé) : nom et emoji de la séance, conseils génériques.
        val exercise = library.exercise(exo.libId) ?: Exercise(
            id = exo.libId, name = exo.name, cat = "", icon = exo.icon, type = exo.type,
            sets = exo.sets, value = exo.value, rest = exo.rest,
        )
        ExerciseTipsSheet(
            exercise = exercise,
            context = library.tipsContext,
            onDismiss = { tipsFor = null },
            onManageEquipment = { tipsFor = null; onManageEquipment() },
        )
    }
    numberEdit?.let { edit ->
        val (title, range) = when (edit.field) {
            ExoField.SETS -> stringResource(R.string.stepper_sets) to ExoBounds.SETS
            ExoField.VALUE -> {
                val type = state.exos.firstOrNull { it.key == edit.key }?.exo?.type ?: ExoType.REPS
                stringResource(if (type == ExoType.TIME) R.string.stepper_seconds else R.string.stepper_reps) to ExoBounds.valueRange(type)
            }
            ExoField.REST -> stringResource(R.string.stepper_rest) to ExoBounds.REST
        }
        NumberEntryDialog(
            title = title,
            initial = edit.value,
            range = range,
            onConfirm = { onSet(edit.key, edit.field, it); numberEdit = null },
            onDismiss = { numberEdit = null },
        )
    }
}

/** Carte d'un exercice du brouillon (renderBuilderExo) ; poignée de glisser à gauche. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReorderableCollectionItemScope.ExoEditorCard(
    draft: DraftExo,
    dragging: Boolean,
    equipmentLabel: String?,
    isWarmup: Boolean,
    canHaveSides: Boolean,
    onType: (ExoType) -> Unit,
    onSides: (Boolean) -> Unit,
    onTips: () -> Unit,
    onRemove: () -> Unit,
    onStep: (ExoField, Int) -> Unit,
    onEditNumber: (ExoField, Int) -> Unit,
) {
    val e = draft.exo
    val haptic = LocalHapticFeedback.current
    val reduceMotion = LocalReduceMotion.current
    val elevation by animateDpAsState(
        targetValue = if (dragging) 8.dp else 0.dp,
        animationSpec = if (reduceMotion) snap() else spring(),
        label = "dragElevation",
    )
    val isTime = e.type == ExoType.TIME
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (dragging) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {},
                    modifier = Modifier.draggableHandle(
                        onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) },
                        onDragStopped = { haptic.performHapticFeedback(HapticFeedbackType.GestureEnd) },
                    ),
                ) {
                    ResIcon(R.drawable.ic_drag_handle, stringResource(R.string.editor_reorder, e.name))
                }
                EmojiBadge(emoji = e.icon, seed = e.libId.ifEmpty { e.name }, size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(e.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val type = stringResource(if (isTime) R.string.type_time_long else R.string.type_reps_long)
                    Text(
                        if (equipmentLabel != null) "$type · 🎒 $equipmentLabel" else type,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onTips) {
                    ResIcon(R.drawable.ic_lightbulb, stringResource(R.string.editor_tips, e.name))
                }
                IconButton(onClick = onRemove) {
                    ResIcon(R.drawable.ic_close, stringResource(R.string.editor_remove, e.name))
                }
            }
            if (isWarmup || canHaveSides) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                    if (isWarmup) {
                        // Échauffement : en durée ou en répétitions (`data-set-exo-type`).
                        SingleChoiceSegmentedButtonRow {
                            listOf(ExoType.TIME to R.string.editor_type_time, ExoType.REPS to R.string.editor_type_reps).forEachIndexed { i, (type, label) ->
                                SegmentedButton(
                                    selected = e.type == type,
                                    onClick = { onType(type) },
                                    shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                                ) { Text(stringResource(label)) }
                            }
                        }
                    }
                    if (canHaveSides) {
                        val on = e.sides == true
                        FilterChip(
                            selected = on,
                            onClick = { onSides(!on) },
                            label = { Text(stringResource(R.string.editor_sides)) },
                            leadingIcon = if (on) {
                                { ResIcon(R.drawable.ic_check, null, Modifier.size(FilterChipDefaults.IconSize)) }
                            } else {
                                null
                            },
                            modifier = Modifier.align(Alignment.CenterVertically),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Stepper(
                    label = stringResource(R.string.stepper_sets),
                    value = e.sets,
                    suffix = "×",
                    canDecrease = e.sets > ExoBounds.SETS.first,
                    canIncrease = e.sets < ExoBounds.SETS.last,
                    onDecrease = { onStep(ExoField.SETS, -1) },
                    onIncrease = { onStep(ExoField.SETS, 1) },
                    onValueClick = { onEditNumber(ExoField.SETS, e.sets) },
                )
                Stepper(
                    label = stringResource(if (isTime) R.string.stepper_seconds else R.string.stepper_reps),
                    value = e.value,
                    canDecrease = e.value > ExoBounds.stepperMinValue(e.type),
                    canIncrease = e.value < ExoBounds.VALUE.last,
                    onDecrease = { onStep(ExoField.VALUE, -1) },
                    onIncrease = { onStep(ExoField.VALUE, 1) },
                    onValueClick = { onEditNumber(ExoField.VALUE, e.value) },
                )
                Stepper(
                    label = stringResource(R.string.stepper_rest),
                    value = e.rest,
                    canDecrease = e.rest > ExoBounds.REST.first,
                    canIncrease = e.rest < ExoBounds.REST.last,
                    onDecrease = { onStep(ExoField.REST, -1) },
                    onIncrease = { onStep(ExoField.REST, 1) },
                    onValueClick = { onEditNumber(ExoField.REST, e.rest) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionEditorPreview() {
    KalistoTheme(dynamicColor = false) {
        SessionEditorContent(
            state = EditorUiState(
                loading = false,
                sessionId = "s_full",
                name = "Full Body Débutant",
                exos = listOf(
                    DraftExo(0, SessionExo("squat", "Squats", "🦵", ExoType.REPS, 3, 20, 45)),
                    DraftExo(1, SessionExo("plank", "Gainage (Planche)", "🧘", ExoType.TIME, 3, 30, 30)),
                ),
            ),
            library = LibraryUi(),
            onBack = {}, onSave = {}, onNameChange = {}, onAdd = {}, onRemove = {}, onMove = { _, _ -> },
            onStep = { _, _, _ -> }, onSet = { _, _, _ -> }, onStart = {}, onManageEquipment = {},
        )
    }
}
