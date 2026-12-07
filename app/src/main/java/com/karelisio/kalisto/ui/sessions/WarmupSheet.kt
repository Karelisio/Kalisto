package com.karelisio.kalisto.ui.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.ui.components.GroupPosition
import com.karelisio.kalisto.ui.components.SwitchRow

/** Puce 🔥 de l'onglet Séances (`data-warmup-btn`) : état de l'échauffement + étirements. */
@Composable
fun WarmupChip(warmup: Boolean, mode: WarmupMode, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = if (warmup) {
        stringResource(R.string.sessions_warmup_on, stringResource(if (mode == WarmupMode.LONG) R.string.warmup_mode_long_label else R.string.warmup_mode_short_label))
    } else {
        stringResource(R.string.sessions_warmup_off)
    }
    FilterChip(
        selected = warmup,
        onClick = onClick,
        label = { Text(label) },
        modifier = modifier.heightIn(min = 48.dp).testTag("warmup-chip"),
    )
}

/** Feuille « Échauffement & étirements » : activation et durée Court (~3 min) / Long (~7 min). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarmupSheet(
    warmup: Boolean,
    mode: WarmupMode,
    onWarmupChange: (Boolean) -> Unit,
    onModeChange: (WarmupMode) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.warmup_sheet_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.warmup_sheet_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SwitchRow("🔥", stringResource(R.string.warmup_enabled), warmup, onWarmupChange, GroupPosition.Single)
            WarmupModeButtons(mode, enabled = warmup, onModeChange = onModeChange)
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.warmup_close)) }
        }
    }
}

/** Court / Long, celui choisi en bouton plein (`data-set-warmup-mode`). */
@Composable
fun WarmupModeButtons(mode: WarmupMode, enabled: Boolean, onModeChange: (WarmupMode) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WarmupMode.entries.forEach { m ->
            val label = stringResource(if (m == WarmupMode.LONG) R.string.warmup_mode_long else R.string.warmup_mode_short)
            val buttonModifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("warmup-mode-${m.code}")
            if (m == mode) {
                Button(onClick = { onModeChange(m) }, enabled = enabled, modifier = buttonModifier) { Text(label) }
            } else {
                OutlinedButton(onClick = { onModeChange(m) }, enabled = enabled, modifier = buttonModifier) { Text(label) }
            }
        }
    }
}
