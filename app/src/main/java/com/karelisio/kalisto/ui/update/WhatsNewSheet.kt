package com.karelisio.kalisto.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.EmojiBadge

/**
 * Feuille « ✨ Nouveautés » (sheet `changelog` de la version material-design) : section du
 * CHANGELOG.md embarqué pour la version installée. [auto] : ouverte d'elle-même après une
 * mise à jour (sinon depuis les Réglages).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WhatsNewSheet(version: String, notes: String?, auto: Boolean, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        modifier = Modifier.testTag("whats-new-sheet"),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge("✨", seed = "whats-new", size = 56.dp, shape = MaterialShapes.Sunny, tone = BadgeTone.Tertiary)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(stringResource(R.string.whats_new_title), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(if (auto) R.string.whats_new_intro_auto else R.string.whats_new_intro, version),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (notes.isNullOrBlank()) {
                Text(stringResource(R.string.whats_new_empty), style = MaterialTheme.typography.bodyMedium)
            } else {
                ChangelogText(notes, maxHeight = 420.dp)
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().testTag("whats-new-ok")) {
                Text(stringResource(R.string.whats_new_ok))
            }
        }
    }
}
