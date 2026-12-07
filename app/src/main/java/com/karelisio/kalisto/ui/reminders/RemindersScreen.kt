package com.karelisio.kalisto.ui.reminders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.kalisto.R
import com.karelisio.kalisto.permissions.AppPermission
import com.karelisio.kalisto.permissions.AppPermissions
import com.karelisio.kalisto.ui.components.BackButton
import com.karelisio.kalisto.ui.components.EmojiBadge
import com.karelisio.kalisto.ui.components.GroupPosition
import com.karelisio.kalisto.ui.components.SectionTitle
import com.karelisio.kalisto.ui.components.SettingsGroup
import com.karelisio.kalisto.ui.components.SettingsRow
import com.karelisio.kalisto.ui.components.SwitchRow
import com.karelisio.kalisto.ui.permissions.rememberPermissionRequester
import com.karelisio.kalisto.ui.permissions.rememberPermissionStatus
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val NEXT_FORMAT = DateTimeFormatter.ofPattern("EEEE d MMMM 'à' HH:mm", Locale.FRENCH)
private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH)

/** Rappels d'entraînement (Réglages) : activation, jours (lun → dim), heure, prochain rappel. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(viewModel: RemindersViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings = state.settings
    val context = LocalContext.current
    var picking by rememberSaveable { mutableStateOf(false) }
    val permissions = remember { listOf(AppPermissions.notifications, AppPermissions.exactAlarms).filter { it in AppPermissions.available() } }
    val status = rememberPermissionStatus(permissions)
    val request = rememberPermissionRequester { status.value = permissions.associate { it.id to it.isGranted(context) } }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.reschedule() }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.reminders_title)) }, navigationIcon = { BackButton(onBack) }) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("reminders"),
        ) {
            Text(
                stringResource(R.string.reminders_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            Spacer(Modifier.height(16.dp))
            SettingsGroup {
                SwitchRow(
                    "⏰",
                    stringResource(R.string.reminders_enable),
                    settings.enabled,
                    viewModel::setEnabled,
                    GroupPosition.Single,
                    stringResource(
                        when {
                            !settings.enabled -> R.string.reminders_off
                            settings.days.isEmpty() -> R.string.reminders_no_day
                            else -> R.string.reminders_on
                        },
                    ),
                )
            }
            SectionTitle(stringResource(R.string.reminders_days))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DayOfWeek.entries.forEach { day ->
                    val full = day.getDisplayName(TextStyle.FULL, Locale.FRENCH)
                    FilterChip(
                        selected = day in settings.days,
                        onClick = { viewModel.toggleDay(day) },
                        label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.FRENCH).replaceFirstChar { it.titlecase(Locale.FRENCH) }) },
                        modifier = Modifier.semantics { contentDescription = full }.testTag("reminder-day-${day.value}"),
                    )
                }
            }
            SectionTitle(stringResource(R.string.reminders_time))
            SettingsGroup {
                SettingsRow(
                    emoji = "🕕",
                    title = stringResource(R.string.reminders_time_row),
                    position = GroupPosition.Single,
                    modifier = Modifier.clickable { picking = true }.testTag("reminder-time"),
                    trailing = {
                        Text(TIME_FORMAT.format(settings.time), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    },
                )
            }
            Spacer(Modifier.height(16.dp))
            if (settings.active) {
                Text(
                    state.next?.let { stringResource(R.string.reminders_next, NEXT_FORMAT.format(it)) }.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.testTag("reminder-next"),
                )
            }
            if (settings.enabled) {
                permissions.filter { status.value[it.id] != true }.forEach { p ->
                    Spacer(Modifier.height(12.dp))
                    PermissionHint(p, if (p.id == AppPermissions.notifications.id) R.string.reminders_need_notifications else R.string.reminders_need_exact) {
                        request(p)
                    }
                }
            }
        }
    }

    if (picking) {
        val picker = rememberTimePickerState(initialHour = settings.hour, initialMinute = settings.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.reminders_time_row)) },
            text = { TimePicker(state = picker) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setTime(picker.hour, picker.minute)
                        picking = false
                    },
                    modifier = Modifier.testTag("reminder-time-ok"),
                ) { Text(stringResource(R.string.reminders_time_ok)) }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun PermissionHint(permission: AppPermission, text: Int, onRequest: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge(permission.icon, seed = permission.id, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(onClick = onRequest) { Text(stringResource(R.string.permission_allow)) }
        }
    }
}
