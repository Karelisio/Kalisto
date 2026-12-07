package com.karelisio.kalisto.ui.tracking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.LogReview
import com.karelisio.kalisto.ui.components.CascadeItem
import com.karelisio.kalisto.ui.components.EmptyState
import com.karelisio.kalisto.ui.components.Pill
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.rememberCascadeTracker
import com.karelisio.kalisto.ui.theme.KalistoTheme

/** Onglet Suivi (`renderTracking`) : séances enregistrées, prévu / réel par exercice. */
@Composable
fun TrackingScreen(viewModel: TrackingViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(viewModel) {
        viewModel.deleted.collect { removed ->
            val result = snackbar.showSnackbar(
                message = resources.getString(R.string.tracking_deleted, removed.item.sessionName),
                actionLabel = resources.getString(R.string.action_undo),
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(removed)
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.cleared.collect { previous ->
            val result = snackbar.showSnackbar(
                message = resources.getString(R.string.tracking_cleared),
                actionLabel = resources.getString(R.string.action_undo),
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undoClear(previous)
        }
    }
    TrackingContent(state = state, snackbar = snackbar, onDelete = viewModel::delete, onClearAll = viewModel::clearAll)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TrackingContent(
    state: TrackingUiState,
    snackbar: SnackbarHostState,
    onDelete: (LogEntryUi) -> Unit,
    onClearAll: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val tracker = rememberCascadeTracker()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.tab_tracking)) },
                subtitle = if (state.loading || state.total == 0) null else {
                    { Text(pluralStringResource(R.plurals.tracking_count, state.total, state.total)) }
                },
                actions = {
                    if (state.total > 0) {
                        IconButton(onClick = { confirmClear = true }) {
                            ResIcon(R.drawable.ic_delete_sweep, stringResource(R.string.tracking_clear))
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        when {
            state.loading -> Box(Modifier.fillMaxSize().padding(padding))
            state.groups.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    emoji = "📊",
                    title = stringResource(R.string.tracking_empty_title),
                    message = stringResource(R.string.tracking_empty_message),
                )
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("tracking-list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                var position = 0
                state.groups.forEach { group ->
                    val first = position
                    position += group.entries.size + 1
                    item(key = "month-${group.key}", contentType = "month") {
                        Text(
                            group.title ?: stringResource(R.string.tracking_unknown_date),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, start = 4.dp),
                        )
                    }
                    itemsIndexed(group.entries, key = { _, it -> "log-${it.index}" }, contentType = { _, _ -> "log" }) { i, entry ->
                        CascadeItem(key = "log-${entry.index}", index = first + 1 + i, tracker = tracker, modifier = Modifier.animateItem()) {
                            LogCard(entry = entry, onDelete = { onDelete(entry) })
                        }
                    }
                }
            }
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.tracking_clear_title)) },
            text = { Text(pluralStringResource(R.plurals.tracking_clear_message, state.total, state.total)) },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClearAll() }) { Text(stringResource(R.string.tracking_clear)) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun LogCard(entry: LogEntryUi, onDelete: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val log = entry.log
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(log.sessionName, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(entry.dateLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { haptic.performHapticFeedback(HapticFeedbackType.Confirm); onDelete() }) {
                    ResIcon(R.drawable.ic_delete, stringResource(R.string.tracking_delete_desc, log.sessionName))
                }
            }
            if (log.exercises.isNotEmpty()) Spacer(Modifier.height(8.dp))
            log.exercises.forEachIndexed { i, ex ->
                if (i > 0) HorizontalDivider(Modifier.padding(end = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                LogExoRow(ex)
            }
            log.review?.let { ReviewNote(it) }
        }
    }
}

/** Ressenti et note du bilan (version material-design), s'il y en a. */
@Composable
private fun ReviewNote(review: LogReview) {
    if (review.feeling == null && review.note.isEmpty()) return
    Column(Modifier.padding(top = 10.dp, end = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        review.feeling?.let { Pill(stringResource(feelingLabel(it))) }
        if (review.note.isNotEmpty()) {
            Text("📝 ${review.note}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** `FEELING_LABELS` de la version material-design. */
fun feelingLabel(feeling: Feeling): Int = when (feeling) {
    Feeling.EASY -> R.string.feeling_easy
    Feeling.GOOD -> R.string.feeling_good
    Feeling.HARD -> R.string.feeling_hard
}

/**
 * Ligne prévu / réel ([LogExoStatus]) : « ✓ 12 · 10 · 8 » (détail par série), « ✓ 3×12 »
 * (réussi), « 2×8 · obj. 3×12 » (réel, format web) ou « Raté · obj. 3×12 ».
 */
@Composable
private fun LogExoRow(ex: LogExo) {
    val planned = setsByValue(ex.type, ex.plannedSets, ex.plannedVal)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(end = 12.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Text(
            "${ex.icon} ${ex.name}",
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        val goal = stringResource(R.string.tracking_goal, planned)
        when (val status = LogExoStatus.of(ex)) {
            is LogExoStatus.Detailed -> if (status.completed) DonePill("✓ ${status.text}") else MissedPill("${status.text} · $goal")
            LogExoStatus.Done -> DonePill("✓ $planned")
            is LogExoStatus.Actual -> MissedPill("${setsByValue(ex.type, status.sets, status.value)} · $goal")
            LogExoStatus.Missed -> MissedPill("${stringResource(R.string.tracking_missed)} · $goal")
        }
    }
}

@Composable
private fun DonePill(text: String) = Pill(
    text,
    container = MaterialTheme.colorScheme.tertiaryContainer,
    content = MaterialTheme.colorScheme.onTertiaryContainer,
)

@Composable
private fun MissedPill(text: String) = Pill(
    text,
    container = MaterialTheme.colorScheme.secondaryContainer,
    content = MaterialTheme.colorScheme.onSecondaryContainer,
)

/** « 3×12 » ou « 3×30s ». */
@Composable
fun setsByValue(type: ExoType, sets: Int, value: Int): String =
    stringResource(if (type == ExoType.TIME) R.string.sets_by_seconds else R.string.sets_by_reps, sets, value)

@Preview(showBackground = true)
@Composable
private fun TrackingPreview() {
    val log = Log(
        "log_1", "Full Body Débutant", "2026-12-07T10:00:00.000Z",
        listOf(
            LogExo("Squats", "🦵", ExoType.REPS, 3, 20, true, 3, 20),
            LogExo("Gainage", "🧘", ExoType.TIME, 3, 30, false, 2, 25),
            LogExo("Pompes", "💪", ExoType.REPS, 3, 12, false, reps = listOf(12, 10, 8)),
        ),
        review = LogReview(Feeling.GOOD, "Bras fatigués sur la fin."),
    )
    val entry = LogEntryUi(0, log, "Lundi 7 décembre 2026 à 11:00")
    KalistoTheme(dynamicColor = false) {
        TrackingContent(
            state = TrackingUiState(loading = false, total = 1, groups = listOf(LogMonthGroup("2026-12", "Décembre 2026", listOf(entry)))),
            snackbar = SnackbarHostState(),
            onDelete = {},
            onClearAll = {},
        )
    }
}
