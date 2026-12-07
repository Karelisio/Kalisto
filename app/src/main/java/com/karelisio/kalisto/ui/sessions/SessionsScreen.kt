package com.karelisio.kalisto.ui.sessions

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.ui.components.CascadeItem
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.EmptyState
import com.karelisio.kalisto.ui.components.Pill
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.rememberCascadeTracker
import com.karelisio.kalisto.ui.navigation.sessionSharedKey
import com.karelisio.kalisto.ui.navigation.sharedSessionBounds
import com.karelisio.kalisto.ui.theme.KalistoTheme
import com.karelisio.kalisto.ui.transfer.ImportUndoBanner
import com.karelisio.kalisto.ui.transfer.ImportUndoMessages
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** Onglet Séances : cartes (durée, séries, muscles), création, suppression annulable. */
@Composable
fun SessionsScreen(
    viewModel: SessionsViewModel,
    onCreate: () -> Unit,
    onOpen: (String) -> Unit,
    onStart: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val undoVisible by viewModel.importUndo.visible.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    ImportUndoMessages(viewModel.importUndo, snackbar)
    val resources = LocalResources.current
    LaunchedEffect(viewModel) {
        viewModel.deleted.collect { removed ->
            val result = snackbar.showSnackbar(
                message = resources.getString(R.string.session_deleted, removed.item.name),
                actionLabel = resources.getString(R.string.action_undo),
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(removed)
        }
    }
    SessionsContent(
        state = state,
        snackbar = snackbar,
        banner = if (undoVisible) {
            { ImportUndoBanner(visible = true, onUndo = viewModel.importUndo::undo, onKeep = viewModel.importUndo::keep) }
        } else {
            null
        },
        onCreate = onCreate,
        onOpen = onOpen,
        onStart = onStart,
        onDelete = viewModel::delete,
        onDragMove = viewModel::dragMove,
        onDragEnd = viewModel::dragEnd,
        onMoveBy = viewModel::moveBy,
        onWarmupChange = viewModel::setWarmup,
        onWarmupModeChange = viewModel::setWarmupMode,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SessionsContent(
    state: SessionsUiState,
    snackbar: SnackbarHostState,
    banner: (@Composable () -> Unit)?,
    onCreate: () -> Unit,
    onOpen: (String) -> Unit,
    onStart: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDragMove: (String, String) -> Unit = { _, _ -> },
    onDragEnd: (String) -> Unit = {},
    onMoveBy: (String, Int) -> Unit = { _, _ -> },
    onWarmupChange: (Boolean) -> Unit = {},
    onWarmupModeChange: (WarmupMode) -> Unit = {},
) {
    var warmupSheet by rememberSaveable { mutableStateOf(false) }
    if (warmupSheet) {
        WarmupSheet(state.warmup, state.warmupMode, onWarmupChange, onWarmupModeChange, onDismiss = { warmupSheet = false })
    }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    // Glisser-réordonner (poignée de chaque carte) ; l'ordre est enregistré au lâcher.
    val reorderState = rememberReorderableLazyListState(listState) { from, to ->
        val fromId = from.key as? String ?: return@rememberReorderableLazyListState
        val toId = to.key as? String ?: return@rememberReorderableLazyListState
        onDragMove(fromId, toId)
        haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    val tracker = rememberCascadeTracker()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.tab_sessions)) },
                subtitle = if (state.loading) null else {
                    { Text(pluralStringResource(R.plurals.sessions_count, state.cards.size, state.cards.size)) }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            val shape = MaterialTheme.shapes.large
            MediumExtendedFloatingActionButton(
                onClick = onCreate,
                expanded = fabExpanded,
                icon = { ResIcon(R.drawable.ic_add, null) },
                text = { Text(stringResource(R.string.sessions_create)) },
                modifier = Modifier.sharedSessionBounds(sessionSharedKey(null), shape),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        when {
            state.loading -> Box(Modifier.fillMaxSize().padding(padding))
            state.cards.isEmpty() -> Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 8.dp)) {
                banner?.invoke()
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        emoji = "🧘",
                        title = stringResource(R.string.sessions_empty_title),
                        message = stringResource(R.string.sessions_empty_message),
                    )
                }
            }
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().testTag("sessions-list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 104.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (banner != null) item(key = "import-undo", contentType = "banner") { Box(Modifier.animateItem()) { banner() } }
                item(key = "warmup", contentType = "warmup") {
                    WarmupChip(state.warmup, state.warmupMode, onClick = { warmupSheet = true }, modifier = Modifier.animateItem())
                }
                itemsIndexed(state.cards, key = { _, c -> c.session.id }) { index, card ->
                    val id = card.session.id
                    ReorderableItem(reorderState, key = id) { dragging ->
                        val handle = Modifier.draggableHandle(
                            onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) },
                            onDragStopped = {
                                haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                onDragEnd(id)
                            },
                        )
                        CascadeItem(key = id, index = index, tracker = tracker) {
                            SwipeableSessionCard(
                                card = card,
                                index = index,
                                onOpen = { onOpen(id) },
                                onStart = { onStart(id) },
                                onDelete = { onDelete(id) },
                                dragHandle = {
                                    IconButton(onClick = {}, modifier = handle) {
                                        ResIcon(R.drawable.ic_drag_handle, stringResource(R.string.session_reorder, card.session.name))
                                    }
                                },
                                dragging = dragging,
                                onMoveUp = if (index > 0) { { onMoveBy(id, -1) } } else null,
                                onMoveDown = if (index < state.cards.lastIndex) { { onMoveBy(id, 1) } } else null,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Balayage vers la gauche = suppression (annulable par la Snackbar). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableSessionCard(
    card: SessionCardUi,
    index: Int,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onDelete: () -> Unit,
    dragHandle: (@Composable () -> Unit)? = null,
    dragging: Boolean = false,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current
    val dismissState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        onDismiss = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onDelete()
            }
        },
        backgroundContent = {
            val active = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (active) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.CenterEnd) {
                        ResIcon(R.drawable.ic_delete, stringResource(R.string.action_delete))
                    }
                }
            }
        },
    ) {
        SessionCard(
            card = card, index = index, onOpen = onOpen, onStart = onStart, onDelete = onDelete,
            dragHandle = dragHandle, dragging = dragging, onMoveUp = onMoveUp, onMoveDown = onMoveDown,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SessionCard(
    card: SessionCardUi,
    index: Int,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    /** Poignée du glisser-réordonner (null = pas de poignée). */
    dragHandle: (@Composable () -> Unit)? = null,
    dragging: Boolean = false,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
) {
    val s = card.session
    val shape = MaterialTheme.shapes.extraLarge
    var menuOpen by rememberSaveable(s.id) { mutableStateOf(false) }
    Card(
        onClick = onOpen,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (dragging) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (dragging) 8.dp else 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .sharedSessionBounds(sessionSharedKey(s.id), shape),
    ) {
        Column(Modifier.padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(emoji = s.exos.firstOrNull()?.icon ?: "🏋️", seed = s.id + index, size = 56.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        s.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        stringResource(
                            R.string.session_summary,
                            pluralStringResource(R.plurals.session_exercises, s.exos.size, s.exos.size),
                            pluralStringResource(R.plurals.session_sets, card.totalSets, card.totalSets),
                            if (card.flexMinutes > 0) {
                                stringResource(R.string.session_minutes_flex, card.minutes, card.flexMinutes)
                            } else {
                                stringResource(R.string.session_minutes, card.minutes)
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                dragHandle?.invoke()
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        ResIcon(R.drawable.ic_more_vert, stringResource(R.string.action_more))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_edit)) },
                            leadingIcon = { ResIcon(R.drawable.ic_edit, null) },
                            onClick = { menuOpen = false; onOpen() },
                        )
                        onMoveUp?.let { up ->
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.session_move_up)) },
                                leadingIcon = { Text("↑") },
                                onClick = { menuOpen = false; up() },
                            )
                        }
                        onMoveDown?.let { down ->
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.session_move_down)) },
                                leadingIcon = { Text("↓") },
                                onClick = { menuOpen = false; down() },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_delete)) },
                            leadingIcon = { ResIcon(R.drawable.ic_delete, null) },
                            onClick = { menuOpen = false; onDelete() },
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(end = 12.dp),
            ) {
                s.exos.take(MAX_PILLS).forEach { e -> Pill("${e.icon} ${e.name}") }
                if (s.exos.size > MAX_PILLS) Pill(stringResource(R.string.session_more_exos, s.exos.size - MAX_PILLS))
            }
            if (card.muscles.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.session_muscles, card.muscles.joinToString(", ")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = onStart, modifier = Modifier.padding(end = 12.dp).fillMaxWidth().testTag("start-${s.id}")) {
                ResIcon(R.drawable.ic_play, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_start))
            }
        }
    }
}

private const val MAX_PILLS = 5

@Preview(showBackground = true)
@Composable
private fun SessionsPreview() {
    val exos = listOf(
        SessionExo("squat", "Squats", "🦵", ExoType.REPS, 3, 20, 45),
        SessionExo("plank", "Gainage (Planche)", "🧘", ExoType.TIME, 3, 30, 30),
    )
    val card = SessionCardUi(Session("s_full", "Full Body Débutant", exos = exos), 6, 9, listOf("Quadriceps", "Abdominaux"))
    KalistoTheme(dynamicColor = false) {
        SessionsContent(
            state = SessionsUiState(loading = false, cards = listOf(card, card.copy(session = card.session.copy(id = "b")))),
            snackbar = SnackbarHostState(),
            banner = null,
            onCreate = {}, onOpen = {}, onStart = {}, onDelete = {},
        )
    }
}
