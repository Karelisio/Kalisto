package com.karelisio.kalisto.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.ExoType

/** Champ de recherche arrondi avec loupe et bouton d'effacement. */
@Composable
fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { ResIcon(R.drawable.ic_search, null) },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    ResIcon(R.drawable.ic_close, stringResource(R.string.action_clear_search))
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
    )
}

/** Puces de catégorie (choix unique, « Toutes » = null), défilables horizontalement. */
@Composable
fun CategoryChips(
    categories: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    LazyRow(
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(R.string.filter_all)) },
                leadingIcon = checkIcon(selected == null),
            )
        }
        items(categories, key = { it }) { cat ->
            FilterChip(
                selected = selected == cat,
                onClick = { onSelect(if (selected == cat) null else cat) },
                label = { Text(cat) },
                leadingIcon = checkIcon(selected == cat),
            )
        }
    }
}

private fun checkIcon(selected: Boolean): (@Composable () -> Unit)? =
    if (!selected) null else { { ResIcon(R.drawable.ic_check, null, Modifier.size(FilterChipDefaults.IconSize)) } }

/**
 * Badges d'un exercice, comme la ligne `<small>` de la bibliothèque PWA : type, valeurs par
 * défaut, niveau, élastique en option, matériel (🔒 si non possédé), exercice perso.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseBadges(
    exercise: Exercise,
    locked: Boolean,
    equipmentLabels: Map<String, String>,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val isTime = exercise.type == ExoType.TIME
        Pill(stringResource(if (isTime) R.string.badge_time else R.string.badge_reps))
        Pill(
            if (isTime) {
                stringResource(R.string.badge_default_time, exercise.sets, exercise.value)
            } else {
                stringResource(R.string.badge_default_reps, exercise.sets, exercise.value)
            },
        )
        exercise.level?.let { Pill(it, container = scheme.secondaryContainer, content = scheme.onSecondaryContainer) }
        if (exercise.bandTip != null) Pill(stringResource(R.string.badge_band))
        exercise.equip?.let { key ->
            val label = equipmentLabels[key] ?: key
            if (locked) {
                Pill(stringResource(R.string.badge_locked, label), container = scheme.errorContainer, content = scheme.onErrorContainer)
            } else {
                Pill(stringResource(R.string.badge_equipment, label), container = scheme.tertiaryContainer, content = scheme.onTertiaryContainer)
            }
        }
        if (exercise.custom) {
            Pill(stringResource(R.string.badge_custom), container = scheme.primaryContainer, content = scheme.onPrimaryContainer)
        }
    }
}
