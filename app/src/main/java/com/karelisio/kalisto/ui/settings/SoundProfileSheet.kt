package com.karelisio.kalisto.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.ui.components.ResIcon

/** Libellé d'une sonorité (`SOUND_PROFILES[k].label`). */
fun soundProfileLabel(profile: SoundProfile): Int = when (profile) {
    SoundProfile.CLASSIC -> R.string.sound_profile_classic
    SoundProfile.LOW -> R.string.sound_profile_low
    SoundProfile.HIGH -> R.string.sound_profile_high
    SoundProfile.SOFT -> R.string.sound_profile_soft
    SoundProfile.SHARP -> R.string.sound_profile_sharp
}

/**
 * « Sonorité des bips » : les 5 profils ; choisir un profil le fait entendre (même son coupé,
 * comme la version material-design), le bouton ▶ le réécoute.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundProfileSheet(
    selected: SoundProfile,
    onSelect: (SoundProfile) -> Unit,
    onPreview: (SoundProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.settings_sound_profile), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.settings_sound_profile_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            SoundProfile.entries.forEach { p ->
                val label = stringResource(soundProfileLabel(p))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .selectable(selected = p == selected, role = Role.RadioButton, onClick = { onSelect(p); onPreview(p) })
                        .testTag("sound-profile-${p.code}"),
                ) {
                    RadioButton(selected = p == selected, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    FilledTonalIconButton(onClick = { onPreview(p) }) {
                        ResIcon(R.drawable.ic_play, stringResource(R.string.settings_sound_profile_listen, label))
                    }
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.warmup_close)) }
        }
    }
}
