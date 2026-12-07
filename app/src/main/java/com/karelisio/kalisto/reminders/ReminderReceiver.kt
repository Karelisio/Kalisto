package com.karelisio.kalisto.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.karelisio.kalisto.KalistoApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Rappels : déclenchement de l'alarme ([ACTION_FIRE], récepteur non exporté) et
 * reprogrammation après redémarrage, mise à jour de l'appli ou changement d'heure / de fuseau
 * ([ReminderBootReceiver], qui ne reçoit que ces diffusions système protégées).
 */
open class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? KalistoApp ?: return
        val reminders = app.container.reminders
        // Le récepteur exporté ne déclenche jamais de rappel : il ne fait que reprogrammer.
        val fire = intent.action == ACTION_FIRE && this !is ReminderBootReceiver
        val pending = goAsync()
        scope.launch {
            try {
                if (fire) reminders.fire() else reminders.reschedule()
            } catch (e: Exception) {
                Log.w(TAG, "rappel : ${intent.action}", e)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_FIRE = "com.karelisio.kalisto.REMINDER_FIRE"
        private const val TAG = "KalistoReminders"
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}

/** Diffusions système (BOOT_COMPLETED, MY_PACKAGE_REPLACED, TIME_SET, TIMEZONE_CHANGED) → reprogrammation. */
class ReminderBootReceiver : ReminderReceiver()
