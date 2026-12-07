package com.karelisio.kalisto.ui.settings

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.karelisio.kalisto.R
import com.karelisio.kalisto.health.HealthAvailability
import com.karelisio.kalisto.health.HealthConnectManager
import com.karelisio.kalisto.permissions.AppPermissions
import com.karelisio.kalisto.ui.components.GroupPosition
import com.karelisio.kalisto.ui.components.ResIcon
import com.karelisio.kalisto.ui.components.SettingsRow
import com.karelisio.kalisto.ui.permissions.rememberPermissionRequester
import com.karelisio.kalisto.ui.permissions.rememberPermissionStatus

/**
 * Option Health Connect (désactivée par défaut). Disponible : interrupteur (l'activer demande
 * l'autorisation si besoin) ; à installer / mettre à jour : lien vers le Play Store ;
 * indisponible : ligne inactive.
 */
@Composable
fun HealthConnectRow(enabled: Boolean, onEnabledChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val permission = AppPermissions.healthConnect
    val permissions = remember { listOf(permission) }
    var availability by remember { mutableStateOf(HealthConnectManager.availability(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { availability = HealthConnectManager.availability(context) }
    val status = rememberPermissionStatus(permissions)
    val request = rememberPermissionRequester { status.value = mapOf(permission.id to permission.isGranted(context)) }
    val granted = status.value[permission.id] == true
    val supported = Build.VERSION.SDK_INT >= permission.minSdk
    val title = stringResource(R.string.settings_health)
    when {
        !supported || availability == HealthAvailability.UNAVAILABLE -> SettingsRow(
            emoji = "❤️",
            title = title,
            description = stringResource(R.string.settings_health_unavailable),
            position = GroupPosition.Single,
        )
        availability == HealthAvailability.UPDATE_REQUIRED -> SettingsRow(
            emoji = "❤️",
            title = title,
            description = stringResource(R.string.settings_health_install),
            position = GroupPosition.Single,
            modifier = Modifier.clickable { HealthConnectManager.openStore(context) }.testTag("settings-health"),
            trailing = { ResIcon(R.drawable.ic_chevron_right, null) },
        )
        else -> {
            val checked = enabled && granted
            SettingsRow(
                emoji = "❤️",
                title = title,
                description = stringResource(
                    when {
                        checked -> R.string.settings_health_on
                        enabled -> R.string.settings_health_needs_permission
                        else -> R.string.settings_health_off
                    },
                ),
                position = GroupPosition.Single,
                modifier = Modifier
                    .toggleable(value = checked, role = Role.Switch) { on ->
                        when {
                            !on -> onEnabledChange(false)
                            granted -> onEnabledChange(true)
                            else -> request(permission) // accordée → option activée (onGranted)
                        }
                    }
                    .testTag("settings-health"),
                trailing = {
                    Switch(
                        checked = checked,
                        onCheckedChange = null,
                        thumbContent = if (checked) {
                            { Icon(painterResource(R.drawable.ic_check), null, Modifier.size(SwitchDefaults.IconSize)) }
                        } else {
                            null
                        },
                    )
                },
            )
        }
    }
}
