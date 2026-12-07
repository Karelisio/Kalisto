package com.karelisio.kalisto

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.karelisio.kalisto.ui.KalistoRoot
import com.karelisio.kalisto.ui.theme.KalistoTheme

class MainActivity : ComponentActivity() {

    /** Séance à afficher dans le lecteur (toucher de la notification de séance). */
    private val openPlayer = mutableStateOf<String?>(null)
    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        container = (application as KalistoApp).container
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            KalistoTheme {
                KalistoRoot(
                    appVersion = container.appVersion,
                    viewModelFactory = container.viewModelFactory,
                    openPlayerSessionId = openPlayer.value,
                    onOpenPlayerHandled = { openPlayer.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_PLAYER, false) != true) return
        openPlayer.value = container.player.state.value?.session?.id
    }

    companion object {
        const val EXTRA_OPEN_PLAYER = "com.karelisio.kalisto.OPEN_PLAYER"
    }
}
