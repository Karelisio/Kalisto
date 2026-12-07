package com.karelisio.kalisto.ui.transfer

import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.exchange.ImportMode
import com.karelisio.kalisto.ui.components.AnimatedCheck
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.GroupPosition
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SectionTitle
import com.karelisio.kalisto.ui.components.SettingsGroup
import com.karelisio.kalisto.ui.components.SettingsRow
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

/** Types acceptés par le sélecteur (certains gestionnaires typent mal les .json). */
private val PICKER_TYPES = arrayOf("application/json", "text/*", "application/octet-stream")

/**
 * Import des données : presse-papiers, fichier, texte collé ou lien reçu → résumé →
 * confirmation → coche animée, puis [onImported].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(viewModel: ImportViewModel, onClose: () -> Unit, onImported: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = remember(context) { context.getSystemService<ClipboardManager>() }

    // Description seulement (pas le contenu) : aucun avertissement « collé depuis… » du système.
    // Le presse-papiers n'est lisible que fenêtre au premier plan.
    var clipHasText by remember { mutableStateOf(false) }
    val focused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) {
        if (focused) clipHasText = clipboard?.primaryClipDescription?.hasMimeType("text/*") == true
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.onFilePicked(it.toString()) }
    }
    BackHandler(enabled = state.step == ImportStep.Preview) { viewModel.backToSources() }

    val imported by rememberUpdatedState(onImported)
    LaunchedEffect(state.step) {
        if (state.step == ImportStep.Done) {
            delay(1_400)
            imported()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.import_title)) },
                navigationIcon = { if (state.step != ImportStep.Done) BackButton(onClose) },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        val reduceMotion = LocalReduceMotion.current
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn() togetherWith fadeOut()
                } else {
                    (fadeIn(spring()) + scaleIn(spring(dampingRatio = 0.8f), initialScale = 0.92f)) togetherWith fadeOut(spring())
                }
            },
            label = "import-step",
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { step ->
            when (step) {
                ImportStep.Sources -> SourcesContent(
                    state = state,
                    clipHasText = clipHasText,
                    onPaste = {
                        val text = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                        if (text.isBlank()) clipHasText = false else viewModel.onPasted(text)
                    },
                    onPickFile = { picker.launch(PICKER_TYPES) },
                    onTextChange = viewModel::onTextChange,
                    onSubmitText = viewModel::submitText,
                )
                ImportStep.Working -> Working()
                ImportStep.Preview -> PreviewContent(
                    summary = state.preview?.summary.orEmpty(),
                    silent = state.silent,
                    onConfirm = viewModel::confirm,
                    onCancel = viewModel::backToSources,
                )
                ImportStep.Done -> DoneContent()
            }
        }
    }
}

@Composable
private fun SourcesContent(
    state: ImportUiState,
    clipHasText: Boolean,
    onPaste: () -> Unit,
    onPickFile: () -> Unit,
    onTextChange: (String) -> Unit,
    onSubmitText: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
    ) {
        Text(
            stringResource(R.string.import_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        state.error?.let { error ->
            Spacer(Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().testTag("import-error"),
            ) {
                Text(
                    if (error.isBlank()) stringResource(R.string.import_error_generic) else stringResource(R.string.import_error, error),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        SectionTitle(stringResource(R.string.import_sources))
        SettingsGroup {
            if (clipHasText) {
                SettingsRow(
                    emoji = "📋",
                    title = stringResource(R.string.import_paste),
                    description = stringResource(R.string.import_paste_desc),
                    position = GroupPosition.First,
                    modifier = Modifier.clickable(onClick = onPaste).testTag("import-paste"),
                    trailing = { ResIcon(R.drawable.ic_chevron_right, null) },
                )
            }
            SettingsRow(
                emoji = "📄",
                title = stringResource(R.string.import_file),
                description = stringResource(R.string.import_file_desc),
                position = if (clipHasText) GroupPosition.Last else GroupPosition.Single,
                modifier = Modifier.clickable(onClick = onPickFile).testTag("import-file"),
                trailing = { ResIcon(R.drawable.ic_chevron_right, null) },
            )
        }
        SectionTitle(stringResource(R.string.import_text_section))
        OutlinedTextField(
            value = state.text,
            onValueChange = onTextChange,
            label = { Text(stringResource(R.string.import_text_label)) },
            supportingText = if (state.pastedNotExport) {
                { Text(stringResource(R.string.import_text_not_export)) }
            } else {
                null
            },
            minLines = 4,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth().testTag("import-text"),
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onSubmitText,
            enabled = state.text.isNotBlank(),
            modifier = Modifier.fillMaxWidth().testTag("import-check"),
        ) { Text(stringResource(R.string.import_check)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Working() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LoadingIndicator(Modifier.size(72.dp))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PreviewContent(summary: String, silent: Boolean, onConfirm: (ImportMode) -> Unit, onCancel: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        EmojiBadge("📥", seed = "import", size = 112.dp, shape = MaterialShapes.Cookie9Sided, tone = BadgeTone.Primary)
        Text(stringResource(R.string.import_ready), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            summary,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("import-summary"),
        )
        if (silent) {
            Text(stringResource(R.string.import_silent_desc), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Button(onClick = { onConfirm(ImportMode.REPLACE) }, modifier = Modifier.fillMaxWidth().testTag("import-confirm")) {
                Text(stringResource(R.string.import_confirm))
            }
        } else {
            Text(stringResource(R.string.import_choice_desc), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            FilledTonalButton(onClick = { onConfirm(ImportMode.MERGE) }, modifier = Modifier.fillMaxWidth().testTag("import-merge")) {
                Text(stringResource(R.string.import_merge))
            }
            Caption(stringResource(R.string.import_merge_desc))
            Button(onClick = { onConfirm(ImportMode.REPLACE) }, modifier = Modifier.fillMaxWidth().testTag("import-replace")) {
                Text(stringResource(R.string.import_replace))
            }
            Caption(stringResource(R.string.import_replace_desc))
        }
        Caption(stringResource(R.string.import_undo_hint))
        TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
    }
}

@Composable
private fun Caption(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun DoneContent() {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AnimatedCheck(size = 112.dp)
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.import_done), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
    }
}
