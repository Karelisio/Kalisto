package com.karelisio.kalisto.ui.permissions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.karelisio.kalisto.health.HealthAvailability
import com.karelisio.kalisto.health.HealthConnectManager
import com.karelisio.kalisto.permissions.AppPermission
import com.karelisio.kalisto.permissions.AppPermissions
import com.karelisio.kalisto.permissions.PermissionRequest

/**
 * Statut accordé / refusé de chaque autorisation, relu à chaque retour au premier plan
 * (ON_RESUME) : indispensable pour celles accordées dans les réglages système.
 */
@Composable
fun rememberPermissionStatus(permissions: List<AppPermission>): MutableState<Map<String, Boolean>> {
    val context = LocalContext.current
    val status = remember(permissions) { mutableStateOf(read(context, permissions)) }
    var resumes by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        status.value = read(context, permissions)
        resumes++
    }
    // Statuts qui ne se lisent qu'en asynchrone (Health Connect avant Android 14).
    LaunchedEffect(permissions, resumes) {
        permissions.forEach { p ->
            val refresh = p.refresh ?: return@forEach
            val granted = refresh(context)
            if (status.value[p.id] != granted) status.value = status.value + (p.id to granted)
        }
    }
    return status
}

private fun read(context: Context, permissions: List<AppPermission>): Map<String, Boolean> =
    permissions.associate { it.id to it.isGranted(context) }

/**
 * Demande d'une autorisation : boîte de dialogue système (runtime) ou écran des réglages.
 * Après un refus définitif d'une autorisation runtime, ouvre ses réglages à la place.
 * [onChanged] est appelé au retour de la boîte de dialogue (les réglages, eux, passent par ON_RESUME).
 */
@Composable
fun rememberPermissionRequester(onChanged: () -> Unit): (AppPermission) -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val changed by rememberUpdatedState(onChanged)
    var denied by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) pending?.let { denied = denied + it }
        pending = null
        changed()
    }
    val healthLauncher = rememberLauncherForActivityResult(HealthConnectManager.requestContract()) { granted ->
        if (HealthConnectManager.onPermissionResult(granted)) AppPermissions.healthConnect.onGranted(context)
        changed()
    }
    return { permission ->
        when (val request = permission.request) {
            is PermissionRequest.Runtime -> {
                val blocked = permission.id in denied &&
                    activity?.shouldShowRequestPermissionRationale(request.permission) == false
                if (blocked) {
                    context.openSettings(
                        if (permission.id == AppPermissions.notifications.id) {
                            AppPermissions.notificationSettingsIntent(context)
                        } else {
                            AppPermissions.appDetailsIntent(context)
                        },
                    )
                } else {
                    pending = permission.id
                    launcher.launch(request.permission)
                }
            }
            is PermissionRequest.SystemSettings -> context.openSettings(request.intent(context))
            PermissionRequest.HealthConnect -> when (HealthConnectManager.availability(context)) {
                HealthAvailability.AVAILABLE -> try {
                    healthLauncher.launch(HealthConnectManager.PERMISSIONS)
                } catch (_: ActivityNotFoundException) {
                    HealthConnectManager.openStore(context)
                }
                HealthAvailability.UPDATE_REQUIRED, HealthAvailability.UNAVAILABLE -> HealthConnectManager.openStore(context)
            }
        }
    }
}

/** Ouvre un écran des réglages ; repli sur la fiche de l'appli s'il n'existe pas sur ce téléphone. */
fun Context.openSettings(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        runCatching { startActivity(AppPermissions.appDetailsIntent(this)) }
    } catch (_: SecurityException) {
        runCatching { startActivity(AppPermissions.appDetailsIntent(this)) }
    }
}
