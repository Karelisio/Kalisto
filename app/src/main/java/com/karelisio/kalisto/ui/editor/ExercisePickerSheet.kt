package com.karelisio.kalisto.ui.editor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.Catalog
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.allows
import com.karelisio.kalisto.ui.LibraryUi
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.CategoryChips
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SearchField
import com.karelisio.kalisto.ui.theme.LocalReduceMotion

/**
 * Sélecteur d'exercices (sheet `addExo`) : multi-sélection dans l'ordre des touchers,
 * recherche, filtre par catégorie ; les exercices verrouillés par l'équipement restent
 * visibles, grisés avec 🔒, et ne peuvent pas être choisis.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerSheet(
    library: LibraryUi,
    onDismiss: () -> Unit,
    onAdd: (List<Exercise>) -> Unit,
    onManageEquipment: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    val selected: SnapshotStateList<String> = rememberSaveable(
        saver = listSaver(save = { it.toList() }, restore = { mutableStateListOf(*it.toTypedArray()) }),
    ) { mutableStateListOf() }

    val categories = remember(library.exercises) { Catalog.categories(library.exercises) }
    val groups = remember(library, query, category) {
        Catalog.groupByCategory(Catalog.filter(library.exercises, library.equipment, query, category = category))
    }
    val lockedCount = library.exercises.count { !library.equipment.allows(it) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Pas d'état mi-ouvert : la feuille s'ouvre en entier.
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
    ) {
        Column(Modifier.fillMaxHeight()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(stringResource(R.string.picker_title), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(12.dp))
                SearchField(query, { query = it })
            }
            CategoryChips(
                categories = categories,
                selected = category,
                onSelect = { category = it },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                groups.forEach { group ->
                    stickyHeader(key = "h_${group.category}") {
                        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                group.category,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                    }
                    items(group.exercises, key = { it.id }) { exo ->
                        val locked = !library.equipment.allows(exo)
                        val order = selected.indexOf(exo.id)
                        PickerRow(
                            exercise = exo,
                            locked = locked,
                            lockLabel = exo.equip?.let { library.equipmentLabels[it] ?: it },
                            selectionNumber = if (order >= 0) order + 1 else null,
                            onToggle = { if (order >= 0) selected.remove(exo.id) else selected.add(exo.id) },
                        )
                    }
                }
                if (lockedCount > 0) {
                    item(key = "locked") {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                pluralStringResource(R.plurals.picker_locked, lockedCount, lockedCount),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onManageEquipment) { Text(stringResource(R.string.action_manage_equipment)) }
                        }
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            ) {
                Button(
                    onClick = { onAdd(selected.mapNotNull(library::exercise)) },
                    enabled = selected.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    ResIcon(R.drawable.ic_add, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.picker_add, selected.size))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PickerRow(
    exercise: Exercise,
    locked: Boolean,
    lockLabel: String?,
    selectionNumber: Int?,
    onToggle: () -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val isSelected = selectionNumber != null
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.9f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.5f),
        label = "pickScale",
    )
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (isSelected) scheme.secondaryContainer else scheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .alpha(if (locked) 0.5f else 1f)
            .toggleable(value = isSelected, enabled = !locked, role = Role.Checkbox, onValueChange = { onToggle() }),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (isSelected) {
                EmojiBadge(
                    emoji = "$selectionNumber",
                    seed = exercise.id,
                    size = 44.dp,
                    shape = MaterialShapes.Cookie9Sided,
                    tone = BadgeTone.Primary,
                    modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
                )
            } else {
                EmojiBadge(emoji = exercise.icon, seed = exercise.id, size = 44.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val defaults = if (exercise.type == ExoType.TIME) {
                    stringResource(R.string.badge_default_time, exercise.sets, exercise.value)
                } else {
                    stringResource(R.string.badge_default_reps, exercise.sets, exercise.value)
                }
                Text(
                    if (locked && lockLabel != null) "$defaults · 🔒 $lockLabel" else defaults,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            when {
                locked -> Text("🔒", style = MaterialTheme.typography.titleMedium)
                isSelected -> ResIcon(R.drawable.ic_check, stringResource(R.string.picker_selected), Modifier.size(24.dp))
            }
        }
    }
}
