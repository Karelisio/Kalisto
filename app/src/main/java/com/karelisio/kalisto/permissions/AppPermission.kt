package com.karelisio.kalisto.permissions

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import com.karelisio.kalisto.KalistoApp
import com.karelisio.kalisto.R
import com.karelisio.kalisto.health.HealthConnectManager

/** Façon de demander une autorisation. */
sealed interface PermissionRequest {
    /** Autorisation d'exécution (boîte de dialogue système). */
    data class Runtime(val permission: String) : PermissionRequest

    /** Autorisation accordée dans un écran des réglages système (revérifiée au retour). */
    class SystemSettings(val intent: (Context) -> Intent) : PermissionRequest

    /**
     * Health Connect : contrat de demande d'autorisation de Health Connect si l'appli est
     * disponible, sinon sa page du Play Store (installation ou mise à jour).
     */
    data object HealthConnect : PermissionRequest
}

/**
 * Autorisation présentée dans l'onboarding et l'écran Autorisations. Pour en ajouter une
 * (Health Connect…), il suffit d'ajouter une entrée à [AppPermissions.all].
 */
class AppPermission(
    val id: String,
    @StringRes val title: Int,
    @StringRes val description: Int,
    /** Emoji affiché dans une forme expressive animée. */
    val icon: String,
    val minSdk: Int,
    val request: PermissionRequest,
    @StringRes val tip: Int? = null,
    val isGranted: (Context) -> Boolean,
    /** Relecture asynchrone du statut (Health Connect avant Android 14), après [isGranted]. */
    val refresh: (suspend (Context) -> Boolean)? = null,
    /** Appelé quand l'utilisateur vient de l'accorder depuis l'appli. */
    val onGranted: (Context) -> Unit = {},
)

@SuppressLint("InlinedApi") // constantes lues seulement sur les versions qui les ont (minSdk de chaque entrée)
object AppPermissions {

    private fun packageUri(context: Context) = "package:${context.packageName}".toUri()

    val notifications = AppPermission(
        id = "notifications",
        title = R.string.perm_notifications_title,
        description = R.string.perm_notifications_desc,
        icon = "🔔",
        minSdk = Build.VERSION_CODES.TIRAMISU,
        request = PermissionRequest.Runtime(Manifest.permission.POST_NOTIFICATIONS),
        isGranted = { ctx ->
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        },
    )

    val exactAlarms = AppPermission(
        id = "exact_alarms",
        title = R.string.perm_alarms_title,
        description = R.string.perm_alarms_desc,
        icon = "⏰",
        minSdk = Build.VERSION_CODES.S,
        request = PermissionRequest.SystemSettings { ctx ->
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri(ctx))
        },
        isGranted = { ctx ->
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || ctx.getSystemService<AlarmManager>()?.canScheduleExactAlarms() == true
        },
    )

    val installPackages = AppPermission(
        id = "install_packages",
        title = R.string.perm_install_title,
        description = R.string.perm_install_desc,
        icon = "📦",
        minSdk = Build.VERSION_CODES.O,
        request = PermissionRequest.SystemSettings { ctx ->
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageUri(ctx))
        },
        isGranted = { ctx -> ctx.packageManager.canRequestPackageInstalls() },
    )

    // Appli de minuteur distribuée hors Play Store : l'exclusion directe est le seul moyen
    // fiable de garder le décompte et les rappels sur Honor / MagicOS.
    @SuppressLint("BatteryLife")
    val battery = AppPermission(
        id = "battery",
        title = R.string.perm_battery_title,
        description = R.string.perm_battery_desc,
        tip = R.string.perm_battery_tip,
        icon = "🔋",
        minSdk = Build.VERSION_CODES.M,
        request = PermissionRequest.SystemSettings { ctx ->
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, packageUri(ctx))
        },
        isGranted = { ctx -> ctx.getSystemService<PowerManager>()?.isIgnoringBatteryOptimizations(ctx.packageName) == true },
    )

    // Health Connect existe à partir d'Android 9 (appli à installer jusqu'à Android 13).
    // Accorder l'autorisation depuis l'appli active aussi l'option des Réglages.
    val healthConnect = AppPermission(
        id = "health_connect",
        title = R.string.perm_health_title,
        description = R.string.perm_health_desc,
        tip = R.string.perm_health_tip,
        icon = "❤️",
        minSdk = Build.VERSION_CODES.P,
        request = PermissionRequest.HealthConnect,
        isGranted = { HealthConnectManager.isGranted(it) },
        refresh = { HealthConnectManager.refreshGranted(it) },
        onGranted = { ctx -> (ctx.applicationContext as? KalistoApp)?.container?.enableHealthConnect() },
    )

    /** Toutes les autorisations, dans l'ordre de présentation. */
    val all: List<AppPermission> = listOf(notifications, exactAlarms, installPackages, battery, healthConnect)

    /** Celles qui existent sur cette version d'Android. */
    fun available(sdk: Int = Build.VERSION.SDK_INT): List<AppPermission> = all.filter { sdk >= it.minSdk }

    /** Écran de repli si l'écran demandé n'existe pas (surcouches constructeur). */
    fun appDetailsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(context))

    /** Réglages des notifications de l'appli (après un refus définitif). */
    fun notificationSettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
}
