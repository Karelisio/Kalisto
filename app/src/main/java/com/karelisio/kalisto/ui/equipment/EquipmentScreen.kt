package com.karelisio.kalisto.ui.equipment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.EquipmentKeys
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.GroupPosition
import com.karelisio.kalisto.ui.components.SettingsGroup
import com.karelisio.kalisto.ui.components.SwitchRow
import com.karelisio.kalisto.ui.components.groupPosition
import com.karelisio.kalisto.ui.theme.KalistoTheme

/** Emoji de chaque matériel. */
private fun equipmentEmoji(key: String): String = when (key) {
    EquipmentKeys.PULLUP_BAR -> "🧗"
    EquipmentKeys.DIP_BAR -> "🤸"
    EquipmentKeys.CHAIR -> "🪑"
    EquipmentKeys.BENCH -> "🛋️"
    EquipmentKeys.BANDS -> "🎗️"
    else -> "🎒"
}

/** Mon équipement (sheet `equipment` de la PWA) : 5 interrupteurs, libellés et explications. */
@Composable
fun EquipmentScreen(viewModel: EquipmentViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    EquipmentContent(state, onBack, viewModel::setOwned, viewModel::setAvoidLunges)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EquipmentContent(
    state: EquipmentUiState,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onAvoidLunges: (Boolean) -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("🎒 " + stringResource(R.string.equipment_title)) },
                navigationIcon = { BackButton(onBack) },
                scrollBehavior = scrollBehavior,
            )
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
            Text(
                stringResource(R.string.equipment_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            SettingsGroup {
                state.items.forEachIndexed { i, item ->
                    SwitchRow(
                        emoji = equipmentEmoji(item.key),
                        title = item.label,
                        description = item.note + "\n" + pluralStringResource(R.plurals.equipment_unlocks, item.related, item.related),
                        checked = item.owned,
                        onCheckedChange = { onToggle(item.key, it) },
                        position = groupPosition(i, state.items.size),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            SettingsGroup {
                SwitchRow(
                    emoji = "🦵",
                    title = stringResource(R.string.equipment_lunges),
                    description = stringResource(R.string.equipment_lunges_desc),
                    checked = state.avoidLunges,
                    onCheckedChange = onAvoidLunges,
                    position = GroupPosition.Single,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EquipmentPreview() {
    KalistoTheme(dynamicColor = false) {
        EquipmentContent(
            EquipmentUiState(
                loading = false,
                items = listOf(
                    EquipmentItemUi("pullupBar", "Barre de traction", "Débloque les tractions à la barre.", true, 1),
                    EquipmentItemUi("bands", "Élastiques", "N'empêche rien.", false, 9),
                ),
            ),
            onBack = {},
            onToggle = { _, _ -> },
        )
    }
}
