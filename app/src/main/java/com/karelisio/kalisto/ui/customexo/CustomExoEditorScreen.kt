package com.karelisio.kalisto.ui.customexo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.EquipmentKeys
import com.karelisio.kalisto.domain.ExoBounds
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.DiscardChangesDialog
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.NumberEntryDialog
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SectionTitle
import com.karelisio.kalisto.ui.components.Stepper
import com.karelisio.kalisto.ui.components.toneColors
import com.karelisio.kalisto.ui.theme.KalistoTheme

/** Champ numérique en cours de saisie directe. */
private enum class NumberField { SETS, VALUE, REST }

/** Création / édition d'un exercice perso (bornes de cleanCustomExo). */
@Composable
fun CustomExoEditorScreen(viewModel: CustomExoEditorViewModel, onClose: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.finished) { if (state.finished) onClose() }
    BackHandler(enabled = state.dirty && !state.finished) { confirmDiscard = true }

    CustomExoEditorContent(
        state = state,
        actions = viewModel,
        onBack = { if (state.dirty) confirmDiscard = true else onClose() },
    )
    if (confirmDiscard) {
        DiscardChangesDialog(onDiscard = { confirmDiscard = false; onClose() }, onKeepEditing = { confirmDiscard = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomExoEditorContent(
    state: CustomExoUiState,
    actions: CustomExoEditorViewModel?,
    onBack: () -> Unit,
) {
    val f = state.form
    var numberField by rememberSaveable { mutableStateOf<NumberField?>(null) }
    var muscleInput by rememberSaveable { mutableStateOf("") }
    var tipInput by rememberSaveable { mutableStateOf("") }
    val isTime = f.type == ExoType.TIME

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.custom_new_title else R.string.custom_edit_title)) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    Button(
                        onClick = { actions?.save() },
                        enabled = !state.loading && !state.saving,
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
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
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            // ---- Emoji ----
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                EmojiBadge(
                    emoji = f.icon.ifEmpty { "⭐" },
                    seed = state.exoId ?: f.name,
                    size = 88.dp,
                    shape = MaterialShapes.Cookie12Sided,
                    tone = BadgeTone.Primary,
                )
                Spacer(Modifier.width(16.dp))
                OutlinedTextField(
                    value = f.icon,
                    onValueChange = { actions?.setIcon(it) },
                    label = { Text(stringResource(R.string.custom_icon_label)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Center),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.custom_icon_suggestions), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CustomExoForm.ICON_SUGGESTIONS.forEachIndexed { i, emoji ->
                    val selected = f.icon == emoji
                    val (container, content) = toneColors(if (selected) BadgeTone.Primary else BadgeTone.Neutral)
                    Surface(
                        onClick = { actions?.setIcon(emoji) },
                        selected = selected,
                        shape = (if (i % 2 == 0) MaterialShapes.Cookie6Sided else MaterialShapes.Clover4Leaf).toShape(),
                        color = container,
                        contentColor = content,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 20.sp) }
                    }
                }
            }

            // ---- Nom ----
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = f.name,
                onValueChange = { actions?.setName(it) },
                label = { Text(stringResource(R.string.custom_name_label)) },
                placeholder = { Text(stringResource(R.string.custom_name_placeholder)) },
                isError = state.nameError,
                supportingText = if (state.nameError) { { Text(stringResource(R.string.custom_name_error)) } } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            // ---- Catégorie ----
            SectionTitle(stringResource(R.string.custom_category_label))
            val categories = if (f.cat in state.categoryOptions) state.categoryOptions else state.categoryOptions + f.cat
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    FilterChip(selected = f.cat == cat, onClick = { actions?.setCategory(cat) }, label = { Text(cat) })
                }
            }

            // ---- Type ----
            SectionTitle(stringResource(R.string.custom_type_label))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(ExoType.REPS to R.string.custom_type_reps, ExoType.TIME to R.string.custom_type_time).forEachIndexed { i, (type, label) ->
                    SegmentedButton(
                        selected = f.type == type,
                        onClick = { actions?.setType(type) },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                    ) { Text(stringResource(label)) }
                }
            }

            // ---- Mouvement (durée seulement) ----
            if (isTime) {
                SectionTitle(stringResource(R.string.custom_movement_label))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf(false to R.string.custom_bilateral, true to R.string.custom_unilateral).forEachIndexed { i, (value, label) ->
                        SegmentedButton(
                            selected = f.sides == value,
                            onClick = { actions?.setSides(value) },
                            shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                        ) { Text(stringResource(label)) }
                    }
                }
                Text(
                    stringResource(R.string.custom_unilateral_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // ---- Valeurs par défaut ----
            SectionTitle(stringResource(R.string.custom_defaults_label))
            FlowRow(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Stepper(
                    label = stringResource(R.string.stepper_sets),
                    value = f.sets,
                    suffix = "×",
                    canDecrease = f.sets > ExoBounds.SETS.first,
                    canIncrease = f.sets < ExoBounds.SETS.last,
                    onDecrease = { actions?.setSets(ExoBounds.stepSets(f.sets, -ExoBounds.SETS_STEP)) },
                    onIncrease = { actions?.setSets(ExoBounds.stepSets(f.sets, ExoBounds.SETS_STEP)) },
                    onValueClick = { numberField = NumberField.SETS },
                )
                Stepper(
                    label = stringResource(if (isTime) R.string.stepper_seconds else R.string.stepper_reps),
                    value = f.value,
                    canDecrease = f.value > ExoBounds.stepperMinValue(f.type),
                    canIncrease = f.value < ExoBounds.VALUE.last,
                    onDecrease = { actions?.setValue(ExoBounds.stepValue(f.value, -ExoBounds.valueStep(f.type), f.type)) },
                    onIncrease = { actions?.setValue(ExoBounds.stepValue(f.value, ExoBounds.valueStep(f.type), f.type)) },
                    onValueClick = { numberField = NumberField.VALUE },
                )
                Stepper(
                    label = stringResource(R.string.stepper_rest),
                    value = f.rest,
                    canDecrease = f.rest > ExoBounds.REST.first,
                    canIncrease = f.rest < ExoBounds.REST.last,
                    onDecrease = { actions?.setRest(ExoBounds.stepRest(f.rest, -ExoBounds.REST_STEP)) },
                    onIncrease = { actions?.setRest(ExoBounds.stepRest(f.rest, ExoBounds.REST_STEP)) },
                    onValueClick = { numberField = NumberField.REST },
                )
            }

            // ---- Muscles ----
            SectionTitle(stringResource(R.string.custom_muscles_label))
            Text(
                stringResource(R.string.custom_muscles_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            // Puces `MUSCLE_OPTIONS`, puis les muscles saisis librement (hors liste).
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.muscleOptions.forEach { m ->
                    val on = m in f.muscles
                    FilterChip(
                        selected = on,
                        onClick = { actions?.toggleMuscle(m) },
                        label = { Text(m) },
                        enabled = on || f.muscles.size < CustomExoForm.MAX_MUSCLES,
                    )
                }
            }
            val others = f.muscles.withIndex().filter { it.value !in state.muscleOptions }
            if (others.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    others.forEach { (i, m) ->
                        InputChip(
                            selected = false,
                            onClick = { actions?.removeMuscle(i) },
                            label = { Text(m) },
                            trailingIcon = {
                                ResIcon(R.drawable.ic_close, stringResource(R.string.custom_remove_item, m), Modifier.size(InputChipDefaults.IconSize))
                            },
                        )
                    }
                }
            }
            if (f.muscles.size < CustomExoForm.MAX_MUSCLES) {
                AddField(
                    value = muscleInput,
                    onValueChange = { muscleInput = it.take(CustomExoForm.MAX_MUSCLE_LEN) },
                    label = stringResource(R.string.custom_muscle_other),
                    singleLine = true,
                    onAdd = { actions?.addMuscle(muscleInput); muscleInput = "" },
                )
            }

            // ---- Conseils ----
            SectionTitle(stringResource(R.string.custom_tips_label))
            f.tips.forEachIndexed { i, tip ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    EmojiBadge(emoji = "${i + 1}", seed = "tip$i", size = 28.dp, shape = MaterialShapes.Cookie6Sided, tone = BadgeTone.Secondary)
                    Spacer(Modifier.width(12.dp))
                    Text(tip, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = { actions?.removeTip(i) }) {
                        ResIcon(R.drawable.ic_delete, stringResource(R.string.custom_remove_item, tip.take(30)))
                    }
                }
            }
            if (f.tips.size < CustomExoForm.MAX_TIPS) {
                AddField(
                    value = tipInput,
                    onValueChange = { tipInput = it.take(CustomExoForm.MAX_TIP_LEN) },
                    label = stringResource(R.string.custom_tip_add),
                    singleLine = false,
                    onAdd = { actions?.addTip(tipInput); tipInput = "" },
                )
            }

            // ---- Équipement ----
            SectionTitle(stringResource(R.string.custom_equipment_label))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = f.equip == null,
                    onClick = { actions?.setEquip(null) },
                    label = { Text(stringResource(R.string.custom_equipment_none)) },
                )
                EquipmentKeys.ALL.forEach { key ->
                    FilterChip(
                        selected = f.equip == key,
                        onClick = { actions?.setEquip(key) },
                        label = { Text(state.equipmentLabels[key] ?: key) },
                    )
                }
            }
        }
    }

    numberField?.let { field ->
        val (title, range, value) = when (field) {
            NumberField.SETS -> Triple(stringResource(R.string.stepper_sets), ExoBounds.SETS, f.sets)
            NumberField.VALUE -> Triple(stringResource(if (isTime) R.string.stepper_seconds else R.string.stepper_reps), ExoBounds.VALUE, f.value)
            NumberField.REST -> Triple(stringResource(R.string.stepper_rest), ExoBounds.REST, f.rest)
        }
        NumberEntryDialog(
            title = title,
            initial = value,
            range = range,
            onConfirm = { v ->
                when (field) {
                    NumberField.SETS -> actions?.setSets(v)
                    NumberField.VALUE -> actions?.setValue(v)
                    NumberField.REST -> actions?.setRest(v)
                }
                numberField = null
            },
            onDismiss = { numberField = null },
        )
    }
}

/** Champ texte + bouton « ajouter » (muscles, conseils). */
@Composable
private fun AddField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean,
    onAdd: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = if (singleLine) ImeAction.Done else ImeAction.Default,
            ),
            keyboardActions = KeyboardActions(onDone = { if (value.isNotBlank()) onAdd() }),
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        FilledTonalIconButton(onClick = onAdd, enabled = value.isNotBlank()) {
            ResIcon(R.drawable.ic_add, label)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CustomExoEditorPreview() {
    KalistoTheme(dynamicColor = false) {
        CustomExoEditorContent(
            state = CustomExoUiState(
                loading = false,
                form = CustomExoForm(name = "Pompes archer", icon = "🏹", muscles = listOf("Pectoraux"), tips = listOf("Garde le dos droit.")),
            ),
            actions = null,
            onBack = {},
        )
    }
}
