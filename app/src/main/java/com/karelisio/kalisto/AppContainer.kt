package com.karelisio.kalisto

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.karelisio.kalisto.data.FileBackupStore
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.data.RoomDataStorage
import com.karelisio.kalisto.data.db.KalistoDatabase
import com.karelisio.kalisto.data.prefs.PreferencesStore
import com.karelisio.kalisto.health.HealthConnectManager
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.library.ExerciseLibrary
import com.karelisio.kalisto.player.PlayerFeedback
import com.karelisio.kalisto.player.PlayerService
import com.karelisio.kalisto.player.SessionPlayer
import com.karelisio.kalisto.reminders.Reminders
import com.karelisio.kalisto.ui.reminders.RemindersViewModel
import com.karelisio.kalisto.ui.stats.StatsViewModel
import com.karelisio.kalisto.ui.customexo.CustomExoEditorViewModel
import com.karelisio.kalisto.ui.editor.SessionEditorViewModel
import com.karelisio.kalisto.ui.equipment.EquipmentViewModel
import com.karelisio.kalisto.ui.exercises.ExercisesViewModel
import com.karelisio.kalisto.ui.player.PlayerViewModel
import com.karelisio.kalisto.ui.sessions.SessionsViewModel
import com.karelisio.kalisto.ui.settings.SettingsViewModel
import com.karelisio.kalisto.transfer.ImportInbox
import com.karelisio.kalisto.transfer.ImportReader
import com.karelisio.kalisto.ui.tracking.TrackingViewModel
import com.karelisio.kalisto.ui.transfer.ImportViewModel
import com.karelisio.kalisto.update.AppVersion
import com.karelisio.kalisto.update.Changelog
import com.karelisio.kalisto.update.WhatsNew
import com.karelisio.kalisto.update.UpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.karelisio.kalisto.widget.KalistoWidgets
import com.karelisio.kalisto.widget.WidgetData
import java.io.File
import java.time.ZonedDateTime

/**
 * Conteneur de dépendances manuel, unique pour toute l'application.
 *
 * Une instance par processus : c'est elle qui possède l'unique DataStore ([preferences]).
 */
class AppContainer(context: Context, private val scope: CoroutineScope) {

    val appContext: Context = context.applicationContext

    /** Version installée, issue du fichier VERSION à la racine du dépôt. */
    val appVersion: AppVersion = AppVersion.parse(BuildConfig.VERSION_NAME)

    /** Exercices intégrés et séances par défaut (assets/library.json). */
    val library: ExerciseLibrary by lazy { ExerciseLibrary.fromAssets(appContext) }

    private val database: KalistoDatabase by lazy { KalistoDatabase.build(appContext) }

    /** Réglages, équipement et indicateurs (onboarding, mise à jour, annulation d'import). */
    val preferences: PreferencesStore = PreferencesStore(appContext)

    /** Imports reçus par l'activité (lien de la version web, fichier, texte partagé). */
    val importInbox = ImportInbox()

    /** Mise à jour in-app depuis les GitHub Releases (vérification automatique en release seulement). */
    val updates: UpdateManager by lazy {
        UpdateManager(appContext, preferences, appVersion, scope, automatic = !BuildConfig.DEBUG)
    }

    /** CHANGELOG.md du dépôt, embarqué en asset au build (tâche Gradle `copyChangelogAsset`). */
    private val changelogText: String by lazy {
        runCatching { appContext.assets.open(CHANGELOG_ASSET).bufferedReader().use { it.readText() } }.getOrDefault("")
    }

    /** Notes de la version installée (section `## X.Y.Z` du changelog), null si absentes. */
    fun whatsNewNotes(): String? = Changelog.section(changelogText, appVersion.toString())

    private val _whatsNewPending = MutableStateFlow(false)

    /** Vrai pour ouvrir « ✨ Nouveautés » d'elles-mêmes, une fois après une mise à jour. */
    val whatsNewPending: StateFlow<Boolean> = _whatsNewPending.asStateFlow()

    /**
     * Au lancement (`prepareChangelogNotice`) : compare la version installée à la dernière vue,
     * puis note la version installée. Une première installation ne déclenche rien.
     */
    fun checkWhatsNew() {
        scope.launch {
            val current = appVersion.toString()
            val show = WhatsNew.shouldShow(preferences.lastSeenVersion(), current, usedBefore = preferences.onboardingDone.first())
            preferences.setLastSeenVersion(current)
            if (show && whatsNewNotes() != null) _whatsNewPending.value = true
        }
    }

    fun dismissWhatsNew() {
        _whatsNewPending.value = false
    }

    /** Données de l'appli : séances, exercices perso, suivi, réglages, import/export. */
    val repository: KalistoRepository by lazy {
        KalistoRepository(
            storage = RoomDataStorage(database, preferences),
            backup = FileBackupStore(File(appContext.filesDir, FileBackupStore.FILE_NAME)),
            library = library,
        )
    }

    /** Rappels d'entraînement (alarme exacte → notification, reprogrammés au redémarrage). */
    val reminders: Reminders by lazy { Reminders(appContext, preferences) { repository } }

    /** Health Connect (optionnel) : envoi des séances enregistrées. */
    val health: HealthConnectManager by lazy { HealthConnectManager(appContext, preferences) }

    /**
     * Widget d'écran d'accueil : rafraîchi dès que ce qu'il affiche change (séance enregistrée,
     * import, annulation, suppression de suivi, séance modifiée). Le premier état, déjà
     * affiché, est ignoré ; le changement de jour passe par la mise à jour périodique du widget.
     */
    fun syncWidgets() {
        scope.launch {
            combine(repository.sessions, repository.logs) { sessions, logs -> WidgetData.compute(sessions, logs, ZonedDateTime.now()) }
                .distinctUntilChanged()
                .drop(1)
                .collect { KalistoWidgets.refresh(appContext) }
        }
    }

    /** Autorisation Health Connect accordée depuis l'appli : l'option des Réglages s'active. */
    fun enableHealthConnect() {
        scope.launch { health.setEnabled(true) }
    }

    /** Réglages courants, lus sans attendre par le retour sonore du lecteur (chargés dès le lancement). */
    private val settings: StateFlow<Settings> = repository.settings.stateIn(scope, SharingStarted.Eagerly, Settings())

    /** Sons, vibrations et voix du lecteur (aussi l'écoute des sonorités dans les réglages). */
    private val feedback: PlayerFeedback by lazy { PlayerFeedback(appContext) { settings.value } }

    /** Séance en cours (unique) : moteur du lecteur, piloté par l'écran et [PlayerService]. */
    val player: SessionPlayer by lazy {
        SessionPlayer(SystemClock::elapsedRealtime).also { p -> p.effects = feedback }
    }

    /**
     * Fabrique des ViewModels d'écran. Les arguments de route sont lus dans le
     * SavedStateHandle de l'entrée de navigation (`toRoute`).
     */
    val viewModelFactory: ViewModelProvider.Factory by lazy {
        viewModelFactory {
            initializer { SessionsViewModel(repository) }
            initializer {
                SessionEditorViewModel(repository, createSavedStateHandle(), appContext.getString(R.string.editor_default_name))
            }
            initializer {
                PlayerViewModel(
                    repository,
                    player,
                    createSavedStateHandle(),
                    startService = { PlayerService.start(appContext) },
                    onLogSaved = { log, start, end -> scope.launch { health.exportIfEnabled(log, start, end) } },
                )
            }
            initializer { ExercisesViewModel(repository) }
            initializer { CustomExoEditorViewModel(repository, createSavedStateHandle()) }
            initializer { EquipmentViewModel(repository) }
            initializer { SettingsViewModel(repository, health, previewSound = feedback::preview) }
            initializer { StatsViewModel(repository) }
            initializer { RemindersViewModel(reminders) }
            initializer { TrackingViewModel(repository) }
            initializer { ImportViewModel(repository, importInbox, ImportReader(appContext.contentResolver)::read) }
        }
    }

    private companion object {
        const val CHANGELOG_ASSET = "CHANGELOG.md"
    }
}
