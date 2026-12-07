package com.karelisio.kalisto.update

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat
import com.karelisio.kalisto.KalistoApp

/** Résultat d'une session PackageInstaller : confirmation à afficher, succès ou erreur. */
class InstallResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val updates = (context.applicationContext as KalistoApp).container.updates
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
                if (confirm == null) {
                    updates.onInstallResult(PackageInstaller.STATUS_FAILURE)
                    return
                }
                try {
                    context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: ActivityNotFoundException) {
                    updates.onInstallResult(PackageInstaller.STATUS_FAILURE)
                }
            }
            else -> updates.onInstallResult(status)
        }
    }
}
