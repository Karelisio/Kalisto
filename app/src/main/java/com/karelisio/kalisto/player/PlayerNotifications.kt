package com.karelisio.kalisto.player

import android.Manifest
import android.app.Notification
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
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.player.engine.PlayerEngine
import com.karelisio.kalisto.player.engine.PlayerPhase
import com.karelisio.kalisto.player.engine.PlayerState

/**
 * Notification de contrôle de la séance (canal dédié, silencieuse, visible écran verrouillé) :
 * exercice en cours, temps restant par le chronomètre de la notification (décompte), actions
 * Pause / Reprendre, Passer et « Série faite », toucher → lecteur.
 */
class PlayerNotifications(private val context: Context) {

    fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notif_channel_desc)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    /** Notification pour [state] ; [now] = horloge monotone du moteur. */
    fun build(state: PlayerState?, now: Long): Notification {
        val b = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(openPlayerIntent())
        if (state == null || state.isFinished) {
            return b.setContentTitle(context.getString(R.string.notif_title_idle)).build()
        }
        val step = state.step
        val cd = state.countdown
        val r = context.resources
        b.setSubText(state.session.name)
        b.setProgress(state.steps.size, state.stepIndex, false)
        if (state.phase == PlayerPhase.REST) {
            b.setContentTitle(context.getString(R.string.notif_title_rest))
            val next = state.nextStep
            b.setContentText(next?.let { context.getString(R.string.notif_next, "${it.exo.icon} ${it.exo.name}") })
        } else if (state.sideBreak != null || state.awaitingSideSwitch) {
            b.setContentTitle(context.getString(R.string.notif_side_switch))
            b.setContentText("${step.exo.icon} ${step.exo.name}")
        } else {
            b.setContentTitle("${step.exo.icon} ${step.exo.name}")
            val set = when (state.flexKind) {
                FlexKind.WARMUP -> context.getString(R.string.player_phase_warmup_text)
                FlexKind.STRETCH -> context.getString(R.string.player_phase_stretch_text)
                null -> context.getString(R.string.player_set_of, step.setIndex + 1, step.exo.sets)
            }
            val side = state.sideHalf?.let { context.getString(if (it == 2) R.string.player_side_second else R.string.player_side_first) }
            val label = listOfNotNull(set, side).joinToString(" · ")
            b.setContentText(
                if (step.isTimed) label else context.getString(R.string.notif_reps, label, r.getQuantityString(R.plurals.reps_count, step.exo.value, step.exo.value)),
            )
        }
        if (cd != null && cd.running) {
            // Chronomètre système : décompte jusqu'à la fin de l'étape, même écran verrouillé.
            b.setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShowWhen(true)
                .setWhen(System.currentTimeMillis() + cd.remainingAt(now))
        } else {
            b.setShowWhen(false)
            if (state.resumeDelay != null) {
                b.setContentText(context.getString(R.string.player_resume_soon))
            } else if (cd != null) {
                val key = if (state.notStarted) R.string.notif_waiting else R.string.notif_paused
                b.setContentText(context.getString(key, PlayerEngine.formatTime(cd.secondsAt(now))))
            }
        }
        if (cd != null) {
            val (icon, label) = if (cd.running) R.drawable.ic_pause to R.string.player_pause else R.drawable.ic_play to R.string.player_resume
            b.addAction(icon, context.getString(label), actionIntent(PlayerActionReceiver.ACTION_TOGGLE_PAUSE))
        }
        if (state.awaitsSetDone) {
            b.addAction(R.drawable.ic_check, context.getString(R.string.player_set_done), actionIntent(PlayerActionReceiver.ACTION_SET_DONE))
        }
        if (state.awaitingSideSwitch) {
            b.addAction(R.drawable.ic_play, context.getString(R.string.player_side_resume), actionIntent(PlayerActionReceiver.ACTION_SIDE_SWITCH))
        }
        b.addAction(R.drawable.ic_skip_next, context.getString(R.string.player_skip), actionIntent(PlayerActionReceiver.ACTION_SKIP))
        return b.build()
    }

    /** Met à jour la notification affichée (sans effet si les notifications sont refusées). */
    fun notify(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun openPlayerIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_PLAYER, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun actionIntent(action: String): PendingIntent {
        val intent = Intent(context, PlayerActionReceiver::class.java).setAction(action)
        return PendingIntent.getBroadcast(context, action.hashCode(), intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    companion object {
        const val CHANNEL_ID = "player"
        const val NOTIFICATION_ID = 42
    }
}
