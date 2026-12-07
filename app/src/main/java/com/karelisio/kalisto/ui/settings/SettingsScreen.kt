package com.karelisio.kalisto.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.GroupPosition
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SectionTitle
import com.karelisio.kalisto.ui.components.SettingsGroup
import com.karelisio.kalisto.ui.components.SettingsRow
import com.karelisio.kalisto.ui.components.SwitchRow
import com.karelisio.kalisto.ui.theme.KalistoTheme
import com.karelisio.kalisto.update.AppVersion

/** Réglages de base : son, vibration, annonces vocales, équipement, version. */
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, appVersion: AppVersion, onOpenEquipment: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        version = appVersion.toString(),
        onSound = viewModel::setSound,
        onVibrate = viewModel::setVibrate,
        onTts = viewModel::setTts,
        onOpenEquipment = onOpenEquipment,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsContent(
    state: SettingsUiState,
    version: String,
    onSound: (Boolean) -> Unit,
    onVibrate: (Boolean) -> Unit,
    onTts: (Boolean) -> Unit,
    onOpenEquipment: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(title = { Text(stringResource(R.string.tab_settings)) }, scrollBehavior = scrollBehavior)
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            SectionTitle(stringResource(R.string.settings_section_session))
            SettingsGroup {
                SwitchRow("🔊", stringResource(R.string.settings_sound), state.settings.sound, onSound, GroupPosition.First, stringResource(R.string.settings_sound_desc))
                SwitchRow("📳", stringResource(R.string.settings_vibrate), state.settings.vibrate, onVibrate, GroupPosition.Middle, stringResource(R.string.settings_vibrate_desc))
                SwitchRow("🗣️", stringResource(R.string.settings_tts), state.settings.tts, onTts, GroupPosition.Last, stringResource(R.string.settings_tts_desc))
            }
            SectionTitle(stringResource(R.string.settings_section_equipment))
            SettingsGroup {
                SettingsRow(
                    emoji = "🎒",
                    title = stringResource(R.string.settings_equipment),
                    description = stringResource(R.string.settings_equipment_desc, state.equipmentOwned, state.equipmentTotal),
                    position = GroupPosition.Single,
                    modifier = Modifier.clickable(onClick = onOpenEquipment),
                    trailing = { ResIcon(R.drawable.ic_chevron_right, null) },
                )
            }
            SectionTitle(stringResource(R.string.settings_section_about))
            SettingsGroup {
                SettingsRow(
                    emoji = "ℹ️",
                    title = stringResource(R.string.settings_version),
                    description = stringResource(R.string.version_label, version),
                    position = GroupPosition.Single,
                    trailing = { Text(version, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    KalistoTheme(dynamicColor = false) {
        SettingsContent(SettingsUiState(equipmentOwned = 2), "0.1.0", {}, {}, {}, {})
    }
}
