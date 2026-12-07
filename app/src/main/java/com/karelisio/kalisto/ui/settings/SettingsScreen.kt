package com.karelisio.kalisto.ui.settings

import android.content.ActivityNotFoundException
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.domain.ThemeMode
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.transfer.DataExport
import com.karelisio.kalisto.ui.components.GroupPosition
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SectionTitle
import com.karelisio.kalisto.ui.components.SettingsGroup
import com.karelisio.kalisto.ui.components.SettingsRow
import com.karelisio.kalisto.ui.components.SwitchRow
import com.karelisio.kalisto.ui.sessions.WarmupSheet
import com.karelisio.kalisto.ui.theme.KalistoTheme
import com.karelisio.kalisto.ui.transfer.ImportUndoBanner
import com.karelisio.kalisto.ui.transfer.ImportUndoMessages
import com.karelisio.kalisto.update.AppVersion
import kotlinx.coroutines.launch

/** Actions de navigation et système des Réglages. */
data class SettingsActions(
    val onOpenEquipment: () -> Unit = {},
    val onImport: () -> Unit = {},
    val onOpenPermissions: () -> Unit = {},
    val onOpenReminders: () -> Unit = {},
    val onReplayOnboarding: () -> Unit = {},
    val onCheckUpdate: () -> Unit = {},
    val onWhatsNew: () -> Unit = {},
)

/** Réglages : séance, équipement, données (export / import), autorisations, version et mises à jour. */
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, appVersion: AppVersion, actions: SettingsActions) {
    val snackbar = remember { SnackbarHostState() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val undoVisible by viewModel.importUndo.visible.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    ImportUndoMessages(viewModel.importUndo, snackbar)

    SettingsContent(
        state = state,
        version = appVersion.toString(),
        snackbar = snackbar,
        banner = {
            ImportUndoBanner(
                visible = undoVisible,
                onUndo = viewModel.importUndo::undo,
                onKeep = viewModel.importUndo::keep,
                modifier = Modifier.padding(top = 8.dp),
            )
        },
        onSound = viewModel::setSound,
        onVibrate = viewModel::setVibrate,
        onTts = viewModel::setTts,
        onSoundProfile = viewModel::setSoundProfile,
        onPreviewSound = viewModel::preview,
        onWarmup = viewModel::setWarmup,
        onWarmupMode = viewModel::setWarmupMode,
        onTheme = viewModel::setTheme,
        healthRow = {
            val enabled by viewModel.healthEnabled.collectAsStateWithLifecycle()
            HealthConnectRow(enabled = enabled, onEnabledChange = viewModel::setHealthEnabled)
        },
        onExportFile = {
            scope.launch {
                val uri = DataExport.writeFile(context, viewModel.exportText())
                try {
                    context.startActivity(DataExport.shareIntent(uri, resources.getString(R.string.export_share_title)))
                } catch (_: ActivityNotFoundException) {
                    snackbar.showSnackbar(resources.getString(R.string.export_no_app))
                }
            }
        },
        onCopyText = {
            scope.launch {
                val confirm = DataExport.copy(context, resources.getString(R.string.app_name), viewModel.exportText())
                if (confirm) snackbar.showSnackbar(resources.getString(R.string.export_copied))
            }
        },
        actions = actions,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsContent(
    state: SettingsUiState,
    version: String,
    snackbar: SnackbarHostState,
    banner: @Composable () -> Unit,
    onSound: (Boolean) -> Unit,
    onVibrate: (Boolean) -> Unit,
    onTts: (Boolean) -> Unit,
    healthRow: @Composable () -> Unit,
    onExportFile: () -> Unit,
    onCopyText: () -> Unit,
    actions: SettingsActions,
    onSoundProfile: (SoundProfile) -> Unit = {},
    onPreviewSound: (SoundProfile) -> Unit = {},
    onWarmup: (Boolean) -> Unit = {},
    onWarmupMode: (WarmupMode) -> Unit = {},
    onTheme: (ThemeMode) -> Unit = {},
) {
    var soundSheet by rememberSaveable { mutableStateOf(false) }
    var warmupSheet by rememberSaveable { mutableStateOf(false) }
    if (soundSheet) {
        SoundProfileSheet(state.settings.soundProfile, onSoundProfile, onPreviewSound, onDismiss = { soundSheet = false })
    }
    if (warmupSheet) {
        WarmupSheet(state.settings.warmup, state.settings.warmupMode, onWarmup, onWarmupMode, onDismiss = { warmupSheet = false })
    }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(title = { Text(stringResource(R.string.tab_settings)) }, scrollBehavior = scrollBehavior)
        },
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("settings-list"),
        ) {
            banner()
            SectionTitle(stringResource(R.string.settings_section_session))
            SettingsGroup {
                SwitchRow("🔊", stringResource(R.string.settings_sound), state.settings.sound, onSound, GroupPosition.First, stringResource(R.string.settings_sound_desc))
                NavRow(
                    "🔔", stringResource(R.string.settings_sound_profile), stringResource(soundProfileLabel(state.settings.soundProfile)),
                    GroupPosition.Middle, { soundSheet = true }, "settings-sound-profile",
                )
                SwitchRow("📳", stringResource(R.string.settings_vibrate), state.settings.vibrate, onVibrate, GroupPosition.Middle, stringResource(R.string.settings_vibrate_desc))
                SwitchRow("🗣️", stringResource(R.string.settings_tts), state.settings.tts, onTts, GroupPosition.Middle, stringResource(R.string.settings_tts_desc))
                SwitchRow("🔥", stringResource(R.string.settings_warmup), state.settings.warmup, onWarmup, GroupPosition.Middle, stringResource(R.string.settings_warmup_desc))
                NavRow(
                    "⏱️", stringResource(R.string.settings_warmup_mode),
                    stringResource(if (state.settings.warmupMode == WarmupMode.LONG) R.string.warmup_mode_long else R.string.warmup_mode_short),
                    GroupPosition.Middle, { warmupSheet = true }, "settings-warmup-mode",
                )
                NavRow("⏰", stringResource(R.string.settings_reminders), stringResource(R.string.settings_reminders_desc), GroupPosition.Last, actions.onOpenReminders, "settings-reminders")
            }
            SectionTitle(stringResource(R.string.settings_section_appearance))
            SettingsGroup {
                ThemeRow(state.settings.theme, onTheme)
            }
            SectionTitle(stringResource(R.string.settings_section_health))
            SettingsGroup { healthRow() }
            SectionTitle(stringResource(R.string.settings_section_equipment))
            SettingsGroup {
                NavRow("🎒", stringResource(R.string.settings_equipment), stringResource(R.string.settings_equipment_desc, state.equipmentOwned, state.equipmentTotal), GroupPosition.Single, actions.onOpenEquipment)
            }
            SectionTitle(stringResource(R.string.settings_section_data))
            SettingsGroup {
                NavRow("📤", stringResource(R.string.settings_export), stringResource(R.string.settings_export_desc), GroupPosition.First, onExportFile, "settings-export")
                NavRow("📋", stringResource(R.string.settings_copy), stringResource(R.string.settings_copy_desc), GroupPosition.Middle, onCopyText, "settings-copy")
                NavRow("📥", stringResource(R.string.settings_import), stringResource(R.string.settings_import_desc), GroupPosition.Last, actions.onImport, "settings-import")
            }
            SectionTitle(stringResource(R.string.settings_section_app))
            SettingsGroup {
                NavRow("🛡️", stringResource(R.string.settings_permissions), stringResource(R.string.settings_permissions_desc), GroupPosition.First, actions.onOpenPermissions, "settings-permissions")
                NavRow("👋", stringResource(R.string.settings_onboarding), stringResource(R.string.settings_onboarding_desc), GroupPosition.Last, actions.onReplayOnboarding, "settings-onboarding")
            }
            SectionTitle(stringResource(R.string.settings_section_about))
            SettingsGroup {
                SettingsRow(
                    emoji = "ℹ️",
                    title = stringResource(R.string.settings_version),
                    description = stringResource(R.string.version_label, version),
                    position = GroupPosition.First,
                    trailing = { Text(version, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) },
                )
                NavRow("✨", stringResource(R.string.settings_whats_new), stringResource(R.string.settings_whats_new_desc, version), GroupPosition.Middle, actions.onWhatsNew, "settings-whats-new")
                NavRow("🔄", stringResource(R.string.settings_check_update), stringResource(R.string.settings_check_update_desc), GroupPosition.Last, actions.onCheckUpdate, "settings-update")
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Thème clair / sombre / système (`THEME_LABELS`), appliqué à toute l'appli. */
@Composable
private fun ThemeRow(theme: ThemeMode, onTheme: (ThemeMode) -> Unit) {
    SettingsRow(
        emoji = "🎨",
        title = stringResource(R.string.settings_theme),
        description = null,
        position = GroupPosition.Single,
        bottom = {
            val modes = listOf(ThemeMode.SYSTEM to R.string.theme_system, ThemeMode.LIGHT to R.string.theme_light, ThemeMode.DARK to R.string.theme_dark)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().testTag("settings-theme")) {
                modes.forEachIndexed { i, (mode, label) ->
                    SegmentedButton(
                        selected = theme == mode,
                        onClick = { onTheme(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = modes.size),
                    ) { Text(stringResource(label), maxLines = 1) }
                }
            }
        },
    )
}

@Composable
private fun NavRow(emoji: String, title: String, description: String, position: GroupPosition, onClick: () -> Unit, tag: String? = null) {
    SettingsRow(
        emoji = emoji,
        title = title,
        description = description,
        position = position,
        modifier = Modifier.clickable(onClick = onClick).then(if (tag != null) Modifier.testTag(tag) else Modifier),
        trailing = { ResIcon(R.drawable.ic_chevron_right, null) },
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    KalistoTheme(dynamicColor = false) {
        SettingsContent(SettingsUiState(equipmentOwned = 2), "0.1.0", remember { SnackbarHostState() }, {}, {}, {}, {}, {}, {}, {}, SettingsActions())
    }
}
