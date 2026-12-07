package com.karelisio.kalisto.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.content.getSystemService
import com.karelisio.kalisto.MainActivity
import java.time.ZonedDateTime

/**
 * Programme le prochain rappel (une seule alarme à la fois ; [ReminderReceiver] reprogramme la
 * suivante à chaque déclenchement).
 *
 * Alarme exacte : `setAlarmClock` quand l'appli peut programmer des alarmes exactes (Android
 * < 12, ou autorisation « Alarmes et rappels » accordée) : c'est le type que Doze et les
 * surcouches agressives (Honor / MagicOS) respectent le mieux. Sinon repli sur
 * `setAndAllowWhileIdle` (inexacte, quelques minutes de retard possibles).
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? get() = context.getSystemService()

    fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager?.canScheduleExactAlarms() == true

    /** Annule l'alarme en cours puis programme la prochaine occurrence ; renvoie sa date (null si aucune). */
    fun schedule(settings: ReminderSettings, now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? {
        val am = alarmManager ?: return null
        val pending = fireIntent()
        am.cancel(pending)
        val next = ReminderSchedule.next(settings, now) ?: return null
        val at = next.toInstant().toEpochMilli()
        try {
            if (canScheduleExact()) {
                am.setAlarmClock(AlarmManager.AlarmClockInfo(at, showIntent()), pending)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            }
        } catch (e: SecurityException) {
            // Autorisation retirée entre la vérification et l'appel : repli inexact.
            Log.w(TAG, "alarme exacte refusée, repli inexact", e)
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }
        return next
    }

    private fun fireIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_FIRE,
        Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_FIRE),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Toucher de l'alarme dans l'écran de verrouillage / la barre d'état : ouvre les Séances. */
    private fun showIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        REQUEST_SHOW,
        Intent(context, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_SESSIONS, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private companion object {
        const val TAG = "KalistoReminders"
        const val REQUEST_FIRE = 7001
        const val REQUEST_SHOW = 7002
    }
}
