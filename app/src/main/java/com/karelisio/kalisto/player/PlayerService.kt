package com.karelisio.kalisto.player

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.karelisio.kalisto.KalistoApp
import com.karelisio.kalisto.player.engine.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Service de premier plan (type `specialUse` : minuteur de séance) qui fait tourner la séance
 * de [SessionPlayer] tant qu'elle est en cours, écran verrouillé compris :
 * - minuteur réveillé à chaque changement de seconde (bips 3-2-1, fins d'étape) ;
 * - partial WakeLock pendant les décomptes, avec délai de sécurité ;
 * - notification de contrôle mise à jour à chaque étape.
 * S'arrête seul à la fin de la séance (bilan) ou à l'abandon.
 */
class PlayerService : Service() {

    private val scope: CoroutineScope = MainScope()
    private lateinit var player: SessionPlayer
    private lateinit var notifications: PlayerNotifications
    private var wakeLock: PowerManager.WakeLock? = null
    private var observing: Job? = null
    private var shownKey: Any? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        player = (application as KalistoApp).container.player
        notifications = PlayerNotifications(this).also { it.ensureChannel() }
        wakeLock = getSystemService(PowerManager::class.java)
            ?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG)
            ?.apply { setReferenceCounted(false) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val state = player.state.value
        // Toujours passer au premier plan (obligatoire après startForegroundService), même pour
        // s'arrêter aussitôt.
        val notification = notifications.build(state, player.now())
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(PlayerNotifications.NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(PlayerNotifications.NOTIFICATION_ID, notification)
            }
        } catch (e: RuntimeException) {
            // Refus du système : le minuteur continue tant que l'écran du lecteur est visible.
            Log.w(TAG, "premier plan refusé", e)
            stopSelf()
            return START_NOT_STICKY
        }
        if (state == null || state.isFinished) {
            finish()
        } else if (observing == null) {
            observing = scope.launch { observe() }
        }
        return START_NOT_STICKY
    }

    private suspend fun observe() {
        scope.launch {
            // Minuteur : relancé à chaque nouveau décompte (étape, reprise, réglage du repos).
            player.state.map { it?.timerEndAt }.distinctUntilChanged().collectLatest { endAt ->
                if (endAt == null) return@collectLatest
                while (true) {
                    val wait = player.millisToNextTick() ?: break
                    delay(wait)
                    player.tick()
                }
            }
        }
        player.state.collect { state ->
            if (state == null || state.isFinished) {
                finish()
            } else {
                update(state)
            }
        }
    }

    private fun update(state: PlayerState) {
        val cd = state.countdown
        val key = listOf(
            state.stepIndex, state.phase, cd?.endAt, if (cd?.running == true) null else cd?.remainingMs,
            state.sideBreak != null, state.awaitingSideSwitch, state.sideHalf, state.enteringRepCount, state.resumeDelay?.endAt,
        )
        if (key == shownKey) return
        shownKey = key
        val now = player.now()
        notifications.notify(notifications.build(state, now))
        val lock = wakeLock ?: return
        if (cd != null && cd.running) {
            lock.acquire(cd.remainingAt(now) + WAKE_LOCK_MARGIN_MS)
        } else if (lock.isHeld) {
            lock.release()
        }
    }

    private fun finish() {
        wakeLock?.let { if (it.isHeld) it.release() }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }

    companion object {
        private const val TAG = "PlayerService"
        private const val WAKE_LOCK_TAG = "Kalisto:minuteur"

        /** Marge du délai de sécurité du WakeLock au-delà de la fin du décompte. */
        private const val WAKE_LOCK_MARGIN_MS = 10_000L

        /** Lance (ou relance) le service ; la séance doit déjà être démarrée dans [SessionPlayer]. */
        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, PlayerService::class.java))
            } catch (e: IllegalStateException) {
                Log.w(TAG, "service du lecteur non démarré", e)
            }
        }
    }
}
