package com.karelisio.kalisto.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.EquipmentKeys
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.owns
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.Pill
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SectionTitle
import com.karelisio.kalisto.ui.components.stableIndex
import com.karelisio.kalisto.ui.theme.KalistoTheme

/** Ce dont la fiche conseils a besoin en plus de l'exercice. */
data class TipsContext(
    val genericTips: List<String>,
    val equipmentLabels: Map<String, String>,
    val equipment: Equipment,
)

/**
 * Fiche conseils (sheet `tips` de la PWA) en feuille modale : emoji dans une forme tonale,
 * niveau, muscles, conseils de l'exercice puis rappels génériques, conseil élastique,
 * matériel requis. Exercice perso : actions Modifier / Supprimer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseTipsSheet(
    exercise: Exercise,
    context: TipsContext,
    onDismiss: () -> Unit,
    onManageEquipment: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Pas d'état mi-ouvert : la feuille s'ouvre en entier.
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
    ) {
        TipsContent(exercise, context, onManageEquipment, onEdit, onDelete)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun TipsContent(
    exercise: Exercise,
    context: TipsContext,
    onManageEquipment: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    val scheme = MaterialTheme.colorScheme
    val shapes = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Cookie12Sided)
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            EmojiBadge(
                emoji = exercise.icon,
                seed = exercise.id,
                size = 112.dp,
                shape = shapes[stableIndex(exercise.id, shapes.size)],
                tone = BadgeTone.Primary,
            )
            Spacer(Modifier.height(16.dp))
            Text(exercise.name, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Text(exercise.cat, style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                exercise.level?.let {
                    Pill(stringResource(R.string.tips_level, it), container = scheme.secondaryContainer, content = scheme.onSecondaryContainer)
                }
                val isTime = exercise.type == ExoType.TIME
                Pill(stringResource(if (isTime) R.string.badge_time else R.string.badge_reps))
                Pill(
                    if (isTime) {
                        stringResource(R.string.badge_default_time, exercise.sets, exercise.value)
                    } else {
                        stringResource(R.string.badge_default_reps, exercise.sets, exercise.value)
                    },
                )
            }
        }

        if (exercise.muscles.isNotEmpty()) {
            SectionTitle(stringResource(R.string.tips_muscles))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                exercise.muscles.forEach { m ->
                    Pill("🎯 $m", container = scheme.surfaceContainerHigh, content = scheme.onSurface)
                }
            }
        }

        SectionTitle(stringResource(R.string.tips_execution))
        // getTipsFor : conseils de l'exercice, sinon conseils génériques.
        val own = exercise.tips
        TipList(own.ifEmpty { context.genericTips })
        if (own.isNotEmpty() && context.genericTips.isNotEmpty()) {
            SectionTitle(stringResource(R.string.tips_generic))
            TipList(context.genericTips, muted = true)
        }

        exercise.bandTip?.let { tip ->
            Spacer(Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = scheme.tertiaryContainer, contentColor = scheme.onTertiaryContainer),
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.tips_band_title), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(tip, style = MaterialTheme.typography.bodyMedium)
                    if (!context.equipment.bands) {
                        TextButton(onClick = onManageEquipment) { Text(stringResource(R.string.tips_band_activate)) }
                    }
                }
            }
        }

        exercise.equip?.let { key ->
            val label = context.equipmentLabels[key] ?: key
            val owned = context.equipment.owns(key)
            SectionTitle(stringResource(R.string.tips_equipment_title))
            Text(
                stringResource(if (owned) R.string.tips_equipment_owned else R.string.tips_equipment_missing, label),
                style = MaterialTheme.typography.bodyLarge,
                color = if (owned) scheme.onSurface else scheme.error,
            )
            if (!owned && key != EquipmentKeys.BANDS) {
                TextButton(onClick = onManageEquipment) { Text(stringResource(R.string.action_manage_equipment)) }
            }
        }

        if (onEdit != null || onDelete != null) {
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                onDelete?.let {
                    OutlinedButton(onClick = it, modifier = Modifier.weight(1f)) {
                        ResIcon(R.drawable.ic_delete, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_delete))
                    }
                }
                onEdit?.let {
                    Button(onClick = it, modifier = Modifier.weight(1f)) {
                        ResIcon(R.drawable.ic_edit, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_edit))
                    }
                }
            }
            if (onDelete != null) {
                Text(
                    stringResource(R.string.tips_custom_delete_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

/** Liste numérotée : chaque numéro dans une petite forme tonale. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TipList(tips: List<String>, muted: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tips.forEachIndexed { i, tip ->
            Row(verticalAlignment = Alignment.Top) {
                EmojiBadge(
                    emoji = "${i + 1}",
                    seed = "tip$i",
                    size = 28.dp,
                    shape = MaterialShapes.Cookie6Sided,
                    tone = if (muted) BadgeTone.Neutral else BadgeTone.Secondary,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    tip,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TipsContentPreview() {
    KalistoTheme(dynamicColor = false) {
        TipsContent(
            exercise = Exercise(
                id = "squat", name = "Squats", cat = "Bas du corps", icon = "🦵", type = ExoType.REPS,
                sets = 3, value = 20, rest = 45, muscles = listOf("Quadriceps", "Fessiers"),
                tips = listOf("Pieds largeur d'épaules.", "Genoux dans l'axe des pieds."),
                level = "Débutant", bandTip = "Place l'élastique au-dessus des genoux.",
            ),
            context = TipsContext(listOf("Échauffe-toi avant de commencer."), emptyMap(), Equipment()),
            onManageEquipment = {}, onEdit = null, onDelete = null,
        )
    }
}
