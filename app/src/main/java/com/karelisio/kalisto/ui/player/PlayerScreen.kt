package com.karelisio.kalisto.ui.player

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.Exercise
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.player.engine.PlayerEngine
import com.karelisio.kalisto.player.engine.PlayerPhase
import com.karelisio.kalisto.player.engine.PlayerState
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.EmptyState
import com.karelisio.kalisto.ui.components.Pill
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.exercises.ExerciseTipsSheet
import com.karelisio.kalisto.ui.navigation.sessionSharedKey
import com.karelisio.kalisto.ui.navigation.sharedSessionBounds
import com.karelisio.kalisto.ui.theme.LocalReduceMotion

/**
 * Lecteur de séance (`renderPlayer`), lisible à 2 m : anneau qui se vide en continu, chiffres
 * énormes, gros boutons ; puis bilan (`renderReviewExo`). Écran gardé allumé pendant la séance.
 *
 * @param onExit appelé à la sortie (vrai si la séance vient d'être enregistrée dans le suivi).
 */
@Composable
fun PlayerScreen(viewModel: PlayerViewModel, onExit: (saved: Boolean) -> Unit, onManageEquipment: () -> Unit) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val library by viewModel.library.collectAsStateWithLifecycle()
    val exit by rememberUpdatedState(onExit)
    LaunchedEffect(viewModel) { viewModel.exit.collect { exit(it) } }
    RequestNotificationPermissionOnce()

    var confirmQuit by rememberSaveable { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    var tipsFor by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler {
        when (ui) {
            is PlayerUi.Running -> confirmQuit = true
            is PlayerUi.Review -> confirmDiscard = true
            else -> exit(false)
        }
    }

    val shape = MaterialTheme.shapes.extraLarge
    val running = ui is PlayerUi.Running
    Box(
        Modifier
            .fillMaxSize()
            .sharedSessionBounds(sessionSharedKey(viewModel.sessionId), shape)
            .background(MaterialTheme.colorScheme.surface)
            .then(if (running) Modifier.keepScreenOn() else Modifier),
    ) {
        when (val u = ui) {
            PlayerUi.Loading -> Unit
            PlayerUi.Missing -> MissingContent(onBack = { exit(false) })
            PlayerUi.OnlyLunges -> MissingContent(
                onBack = { exit(false) },
                emoji = "🦵",
                title = R.string.player_only_lunges_title,
                message = R.string.player_only_lunges_message,
                onManageEquipment = onManageEquipment,
            )
            is PlayerUi.Running -> RunningContent(
                state = u.state,
                viewModel = viewModel,
                onQuit = { confirmQuit = true },
                onTips = {
                    // Au repos, les conseils montrent le prochain exercice (pour s'y préparer).
                    val s = u.state
                    val exo = if (s.phase == PlayerPhase.REST) s.nextStep?.exo ?: s.step.exo else s.step.exo
                    viewModel.openTips()
                    tipsFor = exo.libId
                },
            )
            is PlayerUi.Review -> ReviewContent(
                review = u,
                onAsPlannedChange = viewModel::setAsPlanned,
                onRepChange = viewModel::setRep,
                onFeeling = viewModel::toggleFeeling,
                onNoteChange = viewModel::setNote,
                onApplyProgression = viewModel::applyProgression,
                onSave = viewModel::save,
                onDiscard = viewModel::discard,
                onClose = { confirmDiscard = true },
            )
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text(stringResource(R.string.player_quit_title)) },
            text = { Text(stringResource(R.string.player_quit_message)) },
            confirmButton = {
                TextButton(onClick = { confirmQuit = false; viewModel.abandon() }) { Text(stringResource(R.string.player_quit_confirm)) }
            },
            dismissButton = { TextButton(onClick = { confirmQuit = false }) { Text(stringResource(R.string.player_quit_keep)) } },
        )
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text(stringResource(R.string.review_discard_title)) },
            text = { Text(stringResource(R.string.review_discard_message)) },
            confirmButton = {
                TextButton(onClick = { confirmDiscard = false; viewModel.discard() }) { Text(stringResource(R.string.review_skip)) }
            },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text(stringResource(R.string.review_discard_keep)) } },
        )
    }
    val runningState = (ui as? PlayerUi.Running)?.state
    tipsFor?.let { libId ->
        val exo = runningState?.session?.exos?.firstOrNull { it.libId == libId }
        if (exo == null) {
            tipsFor = null
            viewModel.closeTips()
        } else {
            // Exercice introuvable (perso supprimé) : nom et emoji de la séance, conseils génériques.
            val exercise = library.exercise(libId) ?: Exercise(
                id = libId, name = exo.name, cat = "", icon = exo.icon, type = exo.type,
                sets = exo.sets, value = exo.value, rest = exo.rest,
            )
            ExerciseTipsSheet(
                exercise = exercise,
                context = library.tipsContext,
                onDismiss = { tipsFor = null; viewModel.closeTips() },
                onManageEquipment = { tipsFor = null; viewModel.closeTips(); onManageEquipment() },
            )
        }
    }
}

/** Demande l'autorisation de notifier (Android 13+) une fois par séance ; le minuteur marche sans. */
@Composable
private fun RequestNotificationPermissionOnce() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!granted && !asked) {
            asked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MissingContent(
    onBack: () -> Unit,
    emoji: String = "🤷",
    title: Int = R.string.player_missing_title,
    message: Int = R.string.player_missing_message,
    onManageEquipment: (() -> Unit)? = null,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.player_title)) }, navigationIcon = { BackButton(onBack) }) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmptyState(emoji = emoji, title = stringResource(title), message = stringResource(message))
            if (onManageEquipment != null) {
                FilledTonalButton(onClick = onManageEquipment) { Text(stringResource(R.string.action_manage_equipment)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RunningContent(state: PlayerState, viewModel: PlayerViewModel, onQuit: () -> Unit, onTips: () -> Unit) {
    val rest = state.phase == PlayerPhase.REST
    val colors = phaseColors(rest)
    val reduceMotion = LocalReduceMotion.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.session.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onQuit) { ResIcon(R.drawable.ic_close, stringResource(R.string.player_quit)) }
                },
                actions = {
                    Pill(
                        stringResource(R.string.player_step_of, state.stepIndex + 1, state.steps.size),
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        val stepProgress by animateFloatAsState(
            targetValue = state.stepIndex.toFloat() / state.steps.size,
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "steps",
        )
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val landscape = maxWidth > maxHeight
            val progressBar: @Composable () -> Unit = {
                if (reduceMotion) {
                    LinearProgressIndicator(progress = { stepProgress }, modifier = Modifier.fillMaxWidth(), color = colors.accent)
                } else {
                    LinearWavyProgressIndicator(progress = { stepProgress }, modifier = Modifier.fillMaxWidth(), color = colors.accent)
                }
            }
            val sideSwitch = stringResource(R.string.player_side_switch)
            val resumeSoon = stringResource(R.string.player_resume_soon)
            val ring: @Composable (Modifier) -> Unit = { m ->
                if (state.enteringRepCount) {
                    RepCountField(viewModel, m)
                } else {
                    TimerRing(
                        countdown = state.resumeDelay ?: state.countdown.takeUnless { state.awaitingSideSwitch },
                        repsTarget = if (state.awaitsSetDone) state.step.exo.value else null,
                        colors = colors,
                        clock = viewModel::clock,
                        onFrame = viewModel::tick,
                        modifier = m.testTag("player-ring"),
                        caption = when {
                            state.resumeDelay != null -> resumeSoon
                            state.sideBreak != null || state.awaitingSideSwitch -> sideSwitch
                            else -> null
                        },
                        centerEmoji = if (state.awaitingSideSwitch) "🔁" else null,
                    )
                }
            }
            if (landscape) {
                Row(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ring(Modifier.fillMaxHeight().weight(1f))
                    Spacer(Modifier.width(24.dp))
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    ) {
                        progressBar()
                        StepHeader(state, colors, onTips)
                        Controls(state, viewModel)
                        NextLabel(state)
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    progressBar()
                    Spacer(Modifier.height(16.dp))
                    StepHeader(state, colors, onTips)
                    ring(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp))
                    Controls(state, viewModel)
                    Spacer(Modifier.height(12.dp))
                    NextLabel(state)
                }
            }
        }
    }
}

/** Emoji dans sa forme, phase, nom de l'exercice, « Série X / Y », bouton conseils. */
@Composable
private fun StepHeader(state: PlayerState, colors: PhaseColors, onTips: () -> Unit) {
    val rest = state.phase == PlayerPhase.REST
    val step = state.step
    val reduceMotion = LocalReduceMotion.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        MorphBadge(emoji = if (rest) "😮‍💨" else step.exo.icon, rest = rest, colors = colors, size = 76.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Pill(
                stringResource(
                    when {
                        rest -> R.string.player_phase_rest
                        state.flexKind == FlexKind.WARMUP -> R.string.player_phase_warmup
                        state.flexKind == FlexKind.STRETCH -> R.string.player_phase_stretch
                        else -> R.string.player_phase_work
                    },
                ),
                container = colors.container,
                content = colors.onContainer,
                modifier = Modifier.testTag("player-phase"),
            )
            Spacer(Modifier.height(4.dp))
            AnimatedContent(
                targetState = step.exo.name,
                transitionSpec = {
                    if (reduceMotion) EnterTransition.None togetherWith ExitTransition.None else fadeIn() togetherWith fadeOut()
                },
                label = "exoName",
            ) { name ->
                Text(name, style = MaterialTheme.typography.headlineMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            // Échauffement / étirement : pas de compteur de séries (une seule « série » chronométrée).
            val setLabel = if (state.flexKind == null) stringResource(R.string.player_set_of, step.setIndex + 1, step.exo.sets) else null
            val half = state.sideHalf
            val sideLabel = if (half != null && !rest && !state.awaitingSideSwitch) {
                stringResource(if (half == 2) R.string.player_side_second else R.string.player_side_first)
            } else {
                null
            }
            val sub = listOfNotNull(setLabel, sideLabel).joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(sub, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onTips) { ResIcon(R.drawable.ic_lightbulb, stringResource(R.string.player_tips)) }
    }
}

/** Boutons larges : « Série faite » géant (répétitions), Pause/Reprendre, Recommencer, Passer, Repos ±. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnScope.Controls(state: PlayerState, viewModel: PlayerViewModel) {
    val haptic = LocalHapticFeedback.current
    val step = PlayerEngine.REST_ADJUST_STEP
    when {
        state.resumeDelay != null -> {
            WideButton(stringResource(R.string.player_resume_now), R.drawable.ic_play, "player-resume-now") {
                haptic.performHapticFeedback(HapticFeedbackType.ToggleOn); viewModel.resumeNow()
            }
            return
        }
        state.awaitingSideSwitch -> {
            WideButton(stringResource(R.string.player_side_resume), R.drawable.ic_skip_next, "player-side-resume") {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm); viewModel.confirmSideSwitch()
            }
            return
        }
        state.sideBreak != null -> {
            WideButton(stringResource(R.string.player_side_resume), R.drawable.ic_skip_next, "player-side-resume") {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm); viewModel.skipSideBreak()
            }
            return
        }
        state.enteringRepCount -> return // boutons dans la saisie « Rep max »
    }
    if (state.awaitsSetDone) {
        val height = ButtonDefaults.ExtraLargeContainerHeight
        Button(
            onClick = { haptic.performHapticFeedback(HapticFeedbackType.Confirm); viewModel.completeSet() },
            shapes = ButtonDefaults.shapesFor(height),
            contentPadding = ButtonDefaults.contentPaddingFor(height),
            modifier = Modifier.fillMaxWidth().heightIn(min = height).testTag("player-set-done"),
        ) {
            ResIcon(R.drawable.ic_check, null, Modifier.size(ButtonDefaults.iconSizeFor(height)))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.player_set_done), style = ButtonDefaults.textStyleFor(height))
        }
        Spacer(Modifier.height(12.dp))
        FilledTonalButton(
            onClick = { haptic.performHapticFeedback(HapticFeedbackType.ContextClick); viewModel.skip() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            ResIcon(R.drawable.ic_skip_next, null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.player_skip), style = MaterialTheme.typography.titleMedium)
        }
        return
    }
    if (state.phase == PlayerPhase.REST) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { haptic.performHapticFeedback(HapticFeedbackType.SegmentTick); viewModel.restMinus() },
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
            ) {
                Text(
                    stringResource(R.string.player_rest_minus, step),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semanticsLabel(pluralStringResource(R.plurals.player_rest_minus_desc, step, step)),
                )
            }
            OutlinedButton(
                onClick = { haptic.performHapticFeedback(HapticFeedbackType.SegmentTick); viewModel.restPlus() },
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
            ) {
                Text(
                    stringResource(R.string.player_rest_plus, step),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semanticsLabel(pluralStringResource(R.plurals.player_rest_plus_desc, step, step)),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
    val height = ButtonDefaults.LargeContainerHeight
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledTonalIconButton(
            onClick = { haptic.performHapticFeedback(HapticFeedbackType.ContextClick); viewModel.restart() },
            modifier = Modifier.size(height),
        ) {
            ResIcon(R.drawable.ic_replay, stringResource(R.string.player_restart))
        }
        val running = state.running
        val label = when {
            running -> R.string.player_pause
            state.notStarted -> R.string.player_start_timer
            else -> R.string.player_resume
        }
        Button(
            onClick = {
                haptic.performHapticFeedback(if (running) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                viewModel.togglePause()
            },
            shapes = ButtonDefaults.shapesFor(height),
            contentPadding = ButtonDefaults.contentPaddingFor(height),
            modifier = Modifier.weight(1f).heightIn(min = height).testTag("player-toggle"),
        ) {
            ResIcon(if (running) R.drawable.ic_pause else R.drawable.ic_play, null, Modifier.size(ButtonDefaults.iconSizeFor(height)))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(label), style = ButtonDefaults.textStyleFor(height), maxLines = 1)
        }
        FilledTonalIconButton(
            onClick = { haptic.performHapticFeedback(HapticFeedbackType.ContextClick); viewModel.skip() },
            modifier = Modifier.size(height),
        ) {
            ResIcon(
                R.drawable.ic_skip_next,
                stringResource(if (state.phase == PlayerPhase.REST) R.string.player_skip_rest else R.string.player_skip),
            )
        }
    }
}

/** Étape suivante annoncée (repos : prochain exercice ou série ; travail : repos qui suit). */
@Composable
private fun NextLabel(state: PlayerState) {
    val next = state.nextStep
    val text = when {
        state.phase == PlayerPhase.REST && next == null -> stringResource(R.string.player_last_stretch)
        state.phase == PlayerPhase.REST && next != null -> {
            val label = "${next.exo.icon} ${next.exo.name}"
            stringResource(if (next.exoIndex != state.step.exoIndex) R.string.player_next_exo else R.string.player_next_set, label)
        }
        else -> state.restAfterCurrent?.let { stringResource(R.string.player_then_rest, it) } ?: stringResource(R.string.player_then_finish)
    }
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Grand bouton pleine largeur (reprise, changement de côté). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WideButton(label: String, icon: Int, tag: String, onClick: () -> Unit) {
    val height = ButtonDefaults.LargeContainerHeight
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapesFor(height),
        contentPadding = ButtonDefaults.contentPaddingFor(height),
        modifier = Modifier.fillMaxWidth().heightIn(min = height).testTag(tag),
    ) {
        ResIcon(icon, null, Modifier.size(ButtonDefaults.iconSizeFor(height)))
        Spacer(Modifier.width(8.dp))
        Text(label, style = ButtonDefaults.textStyleFor(height), maxLines = 1)
    }
}

/**
 * Saisie « Rep max » d'une série ratée ou passée (`enteringRepCount`) : nombre de répétitions
 * faites, écrit tout de suite dans le bilan ; « Valider » ou « Annuler » (retour à la série).
 */
@Composable
private fun RepCountField(viewModel: PlayerViewModel, modifier: Modifier) {
    var text by rememberSaveable { mutableStateOf("") }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        OutlinedTextField(
            value = text,
            onValueChange = { v -> text = v.filter(Char::isDigit).take(MAX_REP_DIGITS) },
            label = { Text(stringResource(R.string.player_rep_max)) },
            placeholder = { Text("0") },
            supportingText = { Text(stringResource(R.string.player_rep_max_hint)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.displaySmall.copy(textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { viewModel.confirmRepCount(text) }),
            modifier = Modifier.widthIn(max = 260.dp).testTag("player-rep-input"),
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = viewModel::cancelRepCount, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.player_rep_cancel), style = MaterialTheme.typography.titleMedium)
            }
            Button(onClick = { viewModel.confirmRepCount(text) }, modifier = Modifier.heightIn(min = 56.dp).testTag("player-rep-confirm")) {
                Text(stringResource(R.string.player_rep_confirm), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

private const val MAX_REP_DIGITS = 4

/** Libellé lu par TalkBack à la place du texte affiché (« −15 s » → phrase complète). */
private fun Modifier.semanticsLabel(label: String): Modifier = semantics { contentDescription = label }
