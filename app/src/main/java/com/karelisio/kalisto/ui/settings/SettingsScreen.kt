package com.karelisio.kalisto.ui.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.PlaceholderScreen
import com.karelisio.kalisto.update.AppVersion

@Composable
fun SettingsScreen(appVersion: AppVersion) {
    PlaceholderScreen(
        title = stringResource(R.string.tab_settings),
        message = stringResource(R.string.placeholder_settings),
        icon = R.drawable.ic_tab_settings,
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.version_label, appVersion.toString()),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
