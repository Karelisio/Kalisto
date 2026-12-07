package com.karelisio.kalisto.ui.update

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import com.karelisio.kalisto.update.Changelog
import com.karelisio.kalisto.update.ChangelogLine
import com.karelisio.kalisto.update.ReleaseInfo
import com.karelisio.kalisto.update.UpdateState
import kotlin.math.roundToInt

/** Actions de la feuille de mise à jour. */
class UpdateSheetActions(
    val onUpdate: () -> Unit,
    val onLater: () -> Unit,
    val onDismiss: () -> Unit,
    val onOpenInstallSettings: () -> Unit,
)

/** Feuille « Nouvelle version » : changelog, téléchargement animé, installation, erreurs. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(state: UpdateState, installedVersion: String, actions: UpdateSheetActions) {
    val release = when (state) {
        UpdateState.Idle -> return
        is UpdateState.Available -> state.release
        is UpdateState.NeedsInstallPermission -> state.release
        is UpdateState.Downloading -> state.release
        is UpdateState.Installing -> state.release
        is UpdateState.Failed -> state.release
    }
    // Pas de fermeture pendant le téléchargement ou l'installation (bouton « Annuler » dédié).
    val busy by rememberUpdatedState(state is UpdateState.Downloading || state is UpdateState.Installing)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden || !busy },
    )
    ModalBottomSheet(onDismissRequest = actions.onDismiss, sheetState = sheetState, modifier = Modifier.testTag("update-sheet")) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Header(release, installedVersion)
            val reduceMotion = LocalReduceMotion.current
            AnimatedContent(
                targetState = state,
                contentKey = { it::class },
                transitionSpec = { if (reduceMotion) fadeIn() togetherWith fadeOut() else fadeIn(spring()) togetherWith fadeOut(spring()) },
                label = "update-step",
            ) { target ->
                Body(target, actions)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Header(release: ReleaseInfo, installedVersion: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        EmojiBadge("🎉", seed = "update", size = 56.dp, shape = MaterialShapes.Cookie9Sided, tone = BadgeTone.Tertiary)
        Spacer(Modifier.width(16.dp))
        Column {
            Text(stringResource(R.string.update_title, release.version.toString()), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.update_installed, installedVersion),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Body(state: UpdateState, actions: UpdateSheetActions) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        when (state) {
            UpdateState.Idle -> Unit
            is UpdateState.Available -> {
                ChangelogText(state.release.body)
                Buttons(
                    secondary = stringResource(R.string.update_later) to actions.onLater,
                    primary = stringResource(R.string.update_now) to actions.onUpdate,
                    primaryTag = "update-now",
                )
            }
            is UpdateState.NeedsInstallPermission -> {
                Text(stringResource(R.string.update_need_permission), style = MaterialTheme.typography.bodyLarge)
                Buttons(
                    secondary = stringResource(R.string.update_later) to actions.onLater,
                    primary = stringResource(R.string.update_open_settings) to actions.onOpenInstallSettings,
                )
            }
            is UpdateState.Downloading -> {
                val reduceMotion = LocalReduceMotion.current
                val target = state.progress
                val animated by animateFloatAsState(target ?: 0f, if (reduceMotion) spring(stiffness = 10_000f) else spring(), label = "progress")
                if (target == null) {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.update_downloading), style = MaterialTheme.typography.bodyLarge)
                } else {
                    LinearWavyProgressIndicator(progress = { animated }, modifier = Modifier.fillMaxWidth())
                    Text(
                        stringResource(R.string.update_downloading_percent, (animated * 100).roundToInt()),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                OutlinedButton(onClick = actions.onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
            is UpdateState.Installing -> Row(verticalAlignment = Alignment.CenterVertically) {
                LoadingIndicator(Modifier.size(48.dp))
                Spacer(Modifier.width(16.dp))
                Text(stringResource(R.string.update_installing), style = MaterialTheme.typography.bodyLarge)
            }
            is UpdateState.Failed -> {
                Text(state.message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                Buttons(
                    secondary = stringResource(R.string.update_close) to actions.onDismiss,
                    primary = stringResource(R.string.update_retry) to actions.onUpdate,
                )
            }
        }
    }
}

/** Changelog Markdown rendu en texte (titres, puces, paragraphes), défilant au-delà de [maxHeight]. */
@Composable
internal fun ChangelogText(body: String, maxHeight: Dp = 280.dp) {
    val lines = remember(body) { Changelog.parse(body) }
    if (lines.isEmpty()) return
    Column(
        Modifier
            .heightIn(max = maxHeight)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        lines.forEach { line ->
            when (line) {
                is ChangelogLine.Heading -> Text(line.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                is ChangelogLine.Bullet -> Row {
                    Text("•", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(line.text, style = MaterialTheme.typography.bodyMedium)
                }
                is ChangelogLine.Paragraph -> Text(line.text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun Buttons(secondary: Pair<String, () -> Unit>, primary: Pair<String, () -> Unit>, primaryTag: String? = null) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = secondary.second, modifier = Modifier.weight(1f)) { Text(secondary.first) }
        Box(Modifier.weight(1f)) {
            Button(
                onClick = primary.second,
                modifier = Modifier.fillMaxWidth().then(if (primaryTag != null) Modifier.testTag(primaryTag) else Modifier),
            ) { Text(primary.first) }
        }
    }
}
