package com.karelisio.kalisto

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import android.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.karelisio.kalisto.domain.ThemeMode
import com.karelisio.kalisto.reminders.ReminderNotifications
import com.karelisio.kalisto.transfer.ImportIntents
import com.karelisio.kalisto.ui.KalistoRoot
import com.karelisio.kalisto.ui.ReminderNav
import com.karelisio.kalisto.ui.theme.KalistoTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    /** Séance à afficher dans le lecteur (toucher de la notification de séance). */
    private val openPlayer = mutableStateOf<String?>(null)

    /** Rappel touché : onglet Séances, ou séance à démarrer (action « Démarrer »). */
    private val reminderNav = mutableStateOf<ReminderNav?>(null)
    private lateinit var container: AppContainer

    /** Présentation terminée ? null tant que DataStore n'a pas répondu (écran de démarrage gardé). */
    private val onboardingDone = MutableStateFlow<Boolean?>(null)

    /** Thème choisi dans les Réglages ; null tant qu'inconnu (pas de flash du mauvais thème). */
    private val theme = MutableStateFlow<ThemeMode?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        container = (application as KalistoApp).container
        splash.setKeepOnScreenCondition { onboardingDone.value == null || theme.value == null }
        lifecycleScope.launch { container.preferences.onboardingDone.collect { onboardingDone.value = it } }
        lifecycleScope.launch { container.repository.settings.collect { theme.value = it.theme } }
        if (savedInstanceState == null) {
            handleIntent(intent)
            container.updates.checkOnLaunch()
            container.checkWhatsNew()
        }
        setContent {
            val done by onboardingDone.collectAsStateWithLifecycle()
            val pendingImport by container.importInbox.pending.collectAsStateWithLifecycle()
            val mode by theme.collectAsStateWithLifecycle()
            val dark = (mode ?: ThemeMode.SYSTEM).isDark(isSystemInDarkTheme())
            // Icônes des barres système accordées au thème choisi (pas seulement à celui du système).
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { dark },
                )
                onDispose {}
            }
            val whatsNewAuto by container.whatsNewPending.collectAsStateWithLifecycle()
            KalistoTheme(darkTheme = dark) {
                KalistoRoot(
                    appVersion = container.appVersion,
                    viewModelFactory = container.viewModelFactory,
                    onboardingDone = done,
                    onOnboardingFinished = { lifecycleScope.launch { container.preferences.setOnboardingDone(true) } },
                    pendingImport = pendingImport != null,
                    updates = container.updates,
                    openPlayerSessionId = openPlayer.value,
                    onOpenPlayerHandled = { openPlayer.value = null },
                    reminderNav = reminderNav.value,
                    onReminderNavHandled = { reminderNav.value = null },
                    whatsNewAuto = whatsNewAuto,
                    onWhatsNewDismissed = container::dismissWhatsNew,
                    whatsNewNotes = container::whatsNewNotes,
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
        handleReminder(intent)
        if (intent?.getBooleanExtra(EXTRA_OPEN_PLAYER, false) != true) return
        openPlayer.value = container.player.state.value?.session?.id
    }

    private fun handleReminder(intent: Intent?) {
        intent ?: return
        val start = intent.getStringExtra(EXTRA_START_SESSION)
        val sessions = intent.getBooleanExtra(EXTRA_OPEN_SESSIONS, false)
        if (start == null && !sessions) return
        ReminderNotifications.cancel(this)
        // Une séance tourne déjà : on la rouvre plutôt que de la remplacer.
        val running = container.player.state.value?.takeIf { !it.isFinished }?.session?.id
        reminderNav.value = when {
            running != null -> ReminderNav.StartSession(running)
            start != null -> ReminderNav.StartSession(start)
            else -> ReminderNav.OpenSessions
        }
        // Consommés : pas de nouveau déclenchement à la recréation de l'activité.
        intent.removeExtra(EXTRA_START_SESSION)
        intent.removeExtra(EXTRA_OPEN_SESSIONS)
    }

    companion object {
        const val EXTRA_OPEN_PLAYER = "com.karelisio.kalisto.OPEN_PLAYER"
        const val EXTRA_OPEN_SESSIONS = "com.karelisio.kalisto.OPEN_SESSIONS"
        const val EXTRA_START_SESSION = "com.karelisio.kalisto.START_SESSION"

        /** Voiles de la barre de navigation à 3 boutons (valeurs par défaut d'`enableEdgeToEdge`). */
        private val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        private val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
