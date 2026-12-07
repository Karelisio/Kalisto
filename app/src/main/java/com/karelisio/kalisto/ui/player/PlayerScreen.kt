package com.karelisio.kalisto.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.BadgeTone
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.navigation.sessionSharedKey
import com.karelisio.kalisto.ui.navigation.sharedSessionBounds

/** Lecteur provisoire : la vraie lecture (minuteur, séries, repos) arrive au jalon 4. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayerScreen(viewModel: PlayerViewModel, onBack: () -> Unit) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val shape = MaterialTheme.shapes.extraLarge
    Scaffold(
        modifier = Modifier.sharedSessionBounds(sessionSharedKey(viewModel.sessionId), shape),
        topBar = {
            TopAppBar(
                title = { Text(session?.name ?: stringResource(R.string.player_title)) },
                navigationIcon = { BackButton(onBack) },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            EmojiBadge(
                emoji = session?.exos?.firstOrNull()?.icon ?: "▶️",
                seed = viewModel.sessionId,
                size = 160.dp,
                shape = MaterialShapes.SoftBurst,
                tone = BadgeTone.Tertiary,
            )
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.placeholder_soon), style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.player_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
