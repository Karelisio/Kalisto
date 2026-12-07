package com.karelisio.kalisto.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.theme.KalistoTheme

/**
 * Explication de l'usage des données de santé, ouverte par Health Connect (lien « politique de
 * confidentialité » de la demande d'autorisation, et sur Android 14+ depuis les réglages des
 * autorisations de santé via l'alias `ViewPermissionUsageActivity`).
 */
class HealthPermissionsRationaleActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            KalistoTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(stringResource(R.string.health_rationale_title)) },
                            navigationIcon = { BackButton(::finish) },
                        )
                    },
                ) { padding ->
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(stringResource(R.string.health_rationale_intro), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.health_rationale_write), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.health_rationale_privacy), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.health_rationale_revoke),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = ::finish, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.health_rationale_ok)) }
                    }
                }
            }
        }
    }
}
