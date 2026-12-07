package com.karelisio.kalisto.health

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import com.karelisio.kalisto.data.prefs.PreferencesStore
import com.karelisio.kalisto.domain.Log as KalistoLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.ZoneId

/** Disponibilité de Health Connect sur ce téléphone. */
enum class HealthAvailability { AVAILABLE, UPDATE_REQUIRED, UNAVAILABLE }

/**
 * Health Connect (optionnel, désactivé par défaut) : disponibilité, autorisation d'écriture
 * des séances d'exercice et envoi des séances enregistrées. Toute erreur est journalisée et
 * avalée : Health Connect ne bloque jamais l'enregistrement local.
 */
class HealthConnectManager(context: Context, private val preferences: PreferencesStore) {

    private val appContext = context.applicationContext

    val enabled: Flow<Boolean> get() = preferences.healthConnectEnabled

    suspend fun setEnabled(on: Boolean) = preferences.setHealthConnectEnabled(on)

    fun availability(): HealthAvailability = availability(appContext)

    /** Autorisation accordée (relue auprès de Health Connect) ; met à jour le cache synchrone. */
    suspend fun refreshGranted(): Boolean = refreshGranted(appContext)

    /** Envoie la séance si l'option est active et l'autorisation accordée ; jamais d'exception. */
    suspend fun exportIfEnabled(log: KalistoLog, start: Instant, end: Instant) {
        try {
            if (!preferences.healthConnectEnabled.first()) return
            if (availability() != HealthAvailability.AVAILABLE || !refreshGranted()) {
                Log.i(TAG, "Health Connect indisponible ou non autorisé : séance non envoyée")
                return
            }
            val record = ExerciseRecordMapper.toRecord(log, start, end, ZoneId.systemDefault(), PhoneInfo(Build.MANUFACTURER, Build.MODEL))
            HealthConnectClient.getOrCreate(appContext).insertRecords(listOf(record))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "envoi vers Health Connect impossible", e)
        }
    }

    companion object {
        private const val TAG = "KalistoHealth"
        const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"

        /** Seule autorisation demandée : écrire des séances d'exercice. */
        val WRITE_EXERCISE: String = HealthPermission.getWritePermission(ExerciseSessionRecord::class)
        val PERMISSIONS: Set<String> = setOf(WRITE_EXERCISE)

        /** Dernier statut connu (relu à chaque retour à l'écran), pour les lectures synchrones. */
        @Volatile private var grantedCache: Boolean? = null

        fun availability(context: Context): HealthAvailability = try {
            when (HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE)) {
                HealthConnectClient.SDK_AVAILABLE -> HealthAvailability.AVAILABLE
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthAvailability.UPDATE_REQUIRED
                else -> HealthAvailability.UNAVAILABLE
            }
        } catch (e: Throwable) {
            // Erreur ou classe système absente (surcouche, environnement de test) : indisponible.
            Log.w(TAG, "statut Health Connect illisible", e)
            HealthAvailability.UNAVAILABLE
        }

        /**
         * Lecture synchrone : Android 14+ = autorisation système (`checkSelfPermission`) ; avant,
         * le dernier statut lu auprès de l'appli Health Connect.
         */
        fun isGranted(context: Context): Boolean =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ContextCompat.checkSelfPermission(context, WRITE_EXERCISE) == PackageManager.PERMISSION_GRANTED
            } else {
                grantedCache == true
            }

        suspend fun refreshGranted(context: Context): Boolean {
            val granted = try {
                availability(context) == HealthAvailability.AVAILABLE &&
                    HealthConnectClient.getOrCreate(context, PROVIDER_PACKAGE).permissionController
                        .getGrantedPermissions().containsAll(PERMISSIONS)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.w(TAG, "autorisations Health Connect illisibles", e)
                false
            }
            grantedCache = granted
            return granted
        }

        /** Résultat de la demande d'autorisation (contrat Health Connect). */
        fun onPermissionResult(granted: Set<String>): Boolean = granted.containsAll(PERMISSIONS).also { grantedCache = it }

        fun requestContract(): ActivityResultContract<Set<String>, Set<String>> =
            PermissionController.createRequestPermissionResultContract(PROVIDER_PACKAGE)

        /** Installer / mettre à jour Health Connect (Play Store, sinon la page web du Store). */
        fun openStore(context: Context) {
            val market = Intent(Intent.ACTION_VIEW, "market://details?id=$PROVIDER_PACKAGE&url=healthconnect%3A%2F%2Fonboarding".toUri())
                .setPackage("com.android.vending")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(market)
            } catch (_: ActivityNotFoundException) {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$PROVIDER_PACKAGE".toUri())
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                } catch (e: ActivityNotFoundException) {
                    Log.w(TAG, "aucun navigateur pour le Play Store", e)
                }
            }
        }
    }
}
