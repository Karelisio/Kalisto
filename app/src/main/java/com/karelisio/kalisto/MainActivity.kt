package com.karelisio.kalisto

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.karelisio.kalisto.transfer.ImportIntents
import com.karelisio.kalisto.ui.KalistoRoot
import com.karelisio.kalisto.ui.theme.KalistoTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    /** Séance à afficher dans le lecteur (toucher de la notification de séance). */
    private val openPlayer = mutableStateOf<String?>(null)
    private lateinit var container: AppContainer

    /** Présentation terminée ? null tant que DataStore n'a pas répondu (écran de démarrage gardé). */
    private val onboardingDone = MutableStateFlow<Boolean?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        container = (application as KalistoApp).container
        splash.setKeepOnScreenCondition { onboardingDone.value == null }
        lifecycleScope.launch { container.preferences.onboardingDone.collect { onboardingDone.value = it } }
        if (savedInstanceState == null) {
            handleIntent(intent)
            container.updates.checkOnLaunch()
        }
        setContent {
            val done by onboardingDone.collectAsStateWithLifecycle()
            val pendingImport by container.importInbox.pending.collectAsStateWithLifecycle()
            KalistoTheme {
                KalistoRoot(
                    appVersion = container.appVersion,
                    viewModelFactory = container.viewModelFactory,
                    onboardingDone = done,
                    onOnboardingFinished = { lifecycleScope.launch { container.preferences.setOnboardingDone(true) } },
                    pendingImport = pendingImport != null,
                    updates = container.updates,
                    openPlayerSessionId = openPlayer.value,
                    onOpenPlayerHandled = { openPlayer.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        ImportIntents.parse(intent)?.let(container.importInbox::offer)
        if (intent?.getBooleanExtra(EXTRA_OPEN_PLAYER, false) != true) return
        openPlayer.value = container.player.state.value?.session?.id
    }

    companion object {
        const val EXTRA_OPEN_PLAYER = "com.karelisio.kalisto.OPEN_PLAYER"
    }
}
