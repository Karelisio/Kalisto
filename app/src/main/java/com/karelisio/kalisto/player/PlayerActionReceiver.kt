package com.karelisio.kalisto.player

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.karelisio.kalisto.KalistoApp

/** Actions de la notification (intents explicites, non exporté) : Pause/Reprendre, Passer, Série faite. */
class PlayerActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val player = (context.applicationContext as? KalistoApp)?.container?.player ?: return
        when (intent.action) {
            ACTION_TOGGLE_PAUSE -> player.togglePause()
            ACTION_SKIP -> player.skip()
            ACTION_SET_DONE -> player.completeSet()
        }
    }

    companion object {
        const val ACTION_TOGGLE_PAUSE = "com.karelisio.kalisto.player.TOGGLE_PAUSE"
        const val ACTION_SKIP = "com.karelisio.kalisto.player.SKIP"
        const val ACTION_SET_DONE = "com.karelisio.kalisto.player.SET_DONE"
    }
}
