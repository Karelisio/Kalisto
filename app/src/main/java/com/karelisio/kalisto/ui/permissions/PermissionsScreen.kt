package com.karelisio.kalisto.ui.permissions

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.permissions.AppPermission
import com.karelisio.kalisto.permissions.AppPermissions
import com.karelisio.kalisto.ui.components.AnimatedCheck
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.theme.LocalReduceMotion

/** Écran Autorisations (Réglages) : statut relu à chaque retour, bouton pour chacune. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val permissions = remember { AppPermissions.available() }
    val context = LocalContext.current
    val status = rememberPermissionStatus(permissions)
    val request = rememberPermissionRequester { status.value = permissions.associate { it.id to it.isGranted(context) } }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.permissions_title)) }, navigationIcon = { BackButton(onBack) })
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.permissions_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            permissions.forEach { p ->
                PermissionCard(p, granted = status.value[p.id] == true, onRequest = { request(p) })
            }
        }
    }
}

@Composable
private fun PermissionCard(permission: AppPermission, granted: Boolean, onRequest: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth().testTag("permission-${permission.id}"),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(permission.icon, seed = permission.id, size = 48.dp)
                Spacer(Modifier.width(16.dp))
                Text(stringResource(permission.title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                GrantedStatus(granted, onRequest)
            }
            Text(
                stringResource(permission.description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
            permission.tip?.let {
                Text(stringResource(it), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/** Bouton « Autoriser », remplacé par une coche animée une fois l'autorisation accordée. */
@Composable
fun GrantedStatus(granted: Boolean, onRequest: () -> Unit, modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    AnimatedContent(
        targetState = granted,
        transitionSpec = {
            if (reduceMotion) fadeIn() togetherWith fadeOut() else (scaleIn(spring(dampingRatio = 0.5f)) + fadeIn()) togetherWith fadeOut()
        },
        label = "granted",
        modifier = modifier,
    ) { ok ->
        if (ok) {
            AnimatedCheck(size = 36.dp, contentDescription = stringResource(R.string.permission_granted))
        } else {
            FilledTonalButton(onClick = onRequest) { Text(stringResource(R.string.permission_allow)) }
        }
    }
}
