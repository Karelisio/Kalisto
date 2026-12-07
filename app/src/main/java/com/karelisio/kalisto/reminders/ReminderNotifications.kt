package com.karelisio.kalisto.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.karelisio.kalisto.MainActivity
import com.karelisio.kalisto.R
import com.karelisio.kalisto.domain.Session

/** Notification de rappel (canal « Rappels ») : toucher → Séances ; action « Démarrer » → [next]. */
class ReminderNotifications(private val context: Context) {

    fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = context.getString(R.string.reminder_channel_desc) }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    fun show(next: Session?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel()
        val b = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(context.getString(R.string.reminder_notif_title))
            .setContentText(
                next?.let { context.getString(R.string.reminder_notif_text, it.name) } ?: context.getString(R.string.reminder_notif_text_none),
            )
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(activityIntent(REQUEST_OPEN, Intent().putExtra(MainActivity.EXTRA_OPEN_SESSIONS, true)))
        if (next != null) {
            b.addAction(
                R.drawable.ic_play,
                context.getString(R.string.reminder_notif_start),
                activityIntent(REQUEST_START, Intent().putExtra(MainActivity.EXTRA_START_SESSION, next.id)),
            )
        }
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, b.build())
    }

    private fun activityIntent(request: Int, extras: Intent): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .putExtras(extras)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(context, request, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    companion object {
        const val CHANNEL_ID = "reminders"
        const val NOTIFICATION_ID = 43
        private const val REQUEST_OPEN = 7101
        private const val REQUEST_START = 7102

        /** Retire le rappel affiché (séance démarrée depuis l'action). */
        fun cancel(context: Context) = NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
