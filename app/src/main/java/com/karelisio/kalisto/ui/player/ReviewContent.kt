package com.karelisio.kalisto.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.progression.ProgressionSuggestion
import com.karelisio.kalisto.player.engine.PlayerEngine
import com.karelisio.kalisto.player.review.ReviewAnswer
import com.karelisio.kalisto.player.review.SessionReview
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.Pill
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import com.karelisio.kalisto.ui.tracking.feelingLabel
import com.karelisio.kalisto.ui.tracking.setsByValue

/**
 * Bilan de fin de séance (`renderReviewExo` de la version material-design) : confettis
 * ([Celebration]), compteurs animés, puis par exercice « Comme prévu » ou le détail série par
 * série ; « Enregistrer dans le suivi » ou « Ne pas enregistrer ».
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ReviewContent(
    review: PlayerUi.Review,
    onAsPlannedChange: (Int, Boolean) -> Unit,
    onRepChange: (index: Int, set: Int, text: String) -> Unit,
    onFeeling: (Feeling) -> Unit,
    onNoteChange: (String) -> Unit,
    onApplyProgression: (ProgressionSuggestion) -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onClose: () -> Unit,
) {
    val session = review.state.session
    val haptic = LocalHapticFeedback.current
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(session.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        IconButton(onClick = onClose) { ResIcon(R.drawable.ic_close, stringResource(R.string.review_skip)) }
                    },
                )
            },
            bottomBar = {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(onClick = onDiscard, enabled = !review.saving, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                        Text(stringResource(R.string.review_skip), textAlign = TextAlign.Center)
                    }
                    Button(
                        onClick = { haptic.performHapticFeedback(HapticFeedbackType.Confirm); onSave() },
                        enabled = !review.saving,
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("review-save"),
                    ) {
                        Text(stringResource(R.string.review_save), textAlign = TextAlign.Center)
                    }
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("review-list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "header") { ReviewHeader(review) }
                items(review.suggestions, key = { "progression-${it.exoIndex}" }) { suggestion ->
                    ProgressionCard(
                        suggestion = suggestion,
                        applied = suggestion.exoIndex in review.applied,
                        onApply = { onApplyProgression(suggestion) },
                        modifier = Modifier.animateItem(
                            fadeInSpec = if (LocalReduceMotion.current) null else tween(PROGRESSION_FADE_MS),
                            placementSpec = null,
                            fadeOutSpec = if (LocalReduceMotion.current) null else tween(PROGRESSION_FADE_MS),
                        ),
                    )
                }
                // Échauffement et étirements automatiques : hors bilan (`e.meta`).
                val rows = session.exos.withIndex().filter { it.value.meta == null }
                items(rows, key = { "exo-${it.index}" }) { (i, exo) ->
                    ReviewExoCard(
                        exo = exo,
                        answer = review.answers[i],
                        index = i,
                        onAsPlannedChange = { onAsPlannedChange(i, it) },
                        onRepChange = { set, text -> onRepChange(i, set, text) },
                    )
                }
                item(key = "feeling") { FeelingCard(review.feeling, review.note, onFeeling, onNoteChange) }
            }
        }
        Celebration(key = "review-${session.id}")
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ReviewHeader(review: PlayerUi.Review) {
    val session = review.state.session
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        EmojiBadge(emoji = "🎉", seed = session.id, size = 112.dp, shape = MaterialShapes.SoftBurst, tone = BadgeTone.Tertiary)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.review_title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.review_subtitle, session.name),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val seconds = ((review.state.elapsedMs ?: 0L) / 1000).toInt()
            CounterTile(stringResource(R.string.review_sets), SessionReview.setsDone(session, review.answers), Modifier.weight(1f)) { it.toString() }
            CounterTile(stringResource(R.string.review_duration), seconds, Modifier.weight(1f), PlayerEngine::formatTime)
            CounterTile(stringResource(R.string.review_exercises), session.exos.count { it.meta == null }, Modifier.weight(1f)) { it.toString() }
        }
    }
}

/** Compteur qui défile de 0 (ou de sa valeur précédente) jusqu'à [value]. */
@Composable
private fun CounterTile(label: String, value: Int, modifier: Modifier = Modifier, format: (Int) -> String) {
    val reduceMotion = LocalReduceMotion.current
    val animated = remember { Animatable(0f) }
    LaunchedEffect(value, reduceMotion) {
        if (reduceMotion) animated.snapTo(value.toFloat()) else animated.animateTo(value.toFloat(), tween(COUNTER_MS))
    }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = modifier) {
        Column(Modifier.padding(vertical = 14.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                format(animated.value.toInt()),
                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                maxLines = 1,
            )
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun ReviewExoCard(
    exo: SessionExo,
    answer: ReviewAnswer,
    index: Int,
    onAsPlannedChange: (Boolean) -> Unit,
    onRepChange: (set: Int, text: String) -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(emoji = exo.icon, seed = exo.libId.ifEmpty { exo.name }, size = 48.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(exo.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Pill(stringResource(R.string.review_goal, setsByValue(exo.type, exo.sets, exo.value)))
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("review-as-planned-$index")
                    .toggleable(value = !answer.detailed, role = Role.Checkbox, onValueChange = onAsPlannedChange),
            ) {
                Checkbox(checked = !answer.detailed, onCheckedChange = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.review_done), style = MaterialTheme.typography.bodyLarge)
            }
            AnimatedVisibility(
                visible = answer.detailed,
                enter = if (reduceMotion) EnterTransition.None else expandVertically() + fadeIn(),
                exit = if (reduceMotion) ExitTransition.None else shrinkVertically() + fadeOut(),
            ) {
                Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val label = if (exo.type == ExoType.TIME) R.string.review_set_seconds else R.string.review_set_reps
                    answer.reps.withIndex().chunked(SETS_PER_ROW).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { (set, value) ->
                                CountField(
                                    stringResource(label, set + 1),
                                    value,
                                    { onRepChange(set, it) },
                                    Modifier.weight(1f).testTag("review-rep-$index-$set"),
                                )
                            }
                            repeat(SETS_PER_ROW - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    Text(
                        stringResource(R.string.review_detail_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Ressenti (3 boutons, re-toucher désélectionne) et note libre (`renderPlayer`, phase review). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeelingCard(feeling: Feeling?, note: String, onFeeling: (Feeling) -> Unit, onNoteChange: (String) -> Unit) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.review_feeling_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Feeling.entries.forEach { f ->
                    FilterChip(
                        selected = feeling == f,
                        onClick = { onFeeling(f) },
                        label = { Text(stringResource(feelingLabel(f))) },
                        colors = if (f == Feeling.HARD) {
                            FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        } else {
                            FilterChipDefaults.filterChipColors()
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("review-feeling-${f.code}"),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.review_note_label)) },
                placeholder = { Text(stringResource(R.string.review_note_placeholder)) },
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().testTag("review-note"),
            )
        }
    }
}

@Composable
private fun CountField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        modifier = modifier,
    )
}

/**
 * Progression suggérée (exercice réussi deux fois de suite) : « +1 rep » ou « +5 s » sur la
 * séance, appliquée seulement sur « Appliquer ».
 */
@Composable
private fun ProgressionCard(suggestion: ProgressionSuggestion, applied: Boolean, onApply: () -> Unit, modifier: Modifier = Modifier) {
    val exo = suggestion.exo
    val reduceMotion = LocalReduceMotion.current
    val deltaLabel = if (exo.type == ExoType.TIME) {
        stringResource(R.string.progression_delta_time, suggestion.delta)
    } else {
        pluralStringResource(R.plurals.progression_delta_reps, suggestion.delta, suggestion.delta)
    }
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
        modifier = modifier.fillMaxWidth().testTag("progression-${suggestion.exoIndex}"),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge(emoji = "📈", seed = exo.libId.ifEmpty { exo.name }, size = 44.dp, tone = BadgeTone.Tertiary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.progression_title, deltaLabel, exo.name), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(
                        R.string.progression_desc,
                        setsByValue(exo.type, exo.sets, exo.value),
                        setsByValue(exo.type, exo.sets, suggestion.newValue),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.width(8.dp))
            AnimatedContent(
                targetState = applied,
                transitionSpec = {
                    if (reduceMotion) EnterTransition.None togetherWith ExitTransition.None else fadeIn() togetherWith fadeOut()
                },
                label = "progression-applied",
            ) { done ->
                if (done) {
                    Text(stringResource(R.string.progression_applied), style = MaterialTheme.typography.labelLarge)
                } else {
                    FilledTonalButton(onClick = onApply, modifier = Modifier.testTag("progression-apply-${suggestion.exoIndex}")) {
                        Text(stringResource(R.string.progression_apply))
                    }
                }
            }
        }
    }
}

private const val COUNTER_MS = 900
private const val SETS_PER_ROW = 3
private const val PROGRESSION_FADE_MS = 300
