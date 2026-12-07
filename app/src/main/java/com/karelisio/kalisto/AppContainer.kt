package com.karelisio.kalisto

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.karelisio.kalisto.data.FileBackupStore
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.data.RoomDataStorage
import com.karelisio.kalisto.data.db.KalistoDatabase
import com.karelisio.kalisto.data.prefs.PreferencesStore
import com.karelisio.kalisto.library.ExerciseLibrary
import com.karelisio.kalisto.ui.customexo.CustomExoEditorViewModel
import com.karelisio.kalisto.ui.editor.SessionEditorViewModel
import com.karelisio.kalisto.ui.equipment.EquipmentViewModel
import com.karelisio.kalisto.ui.exercises.ExercisesViewModel
import com.karelisio.kalisto.ui.player.PlayerViewModel
import com.karelisio.kalisto.ui.sessions.SessionsViewModel
import com.karelisio.kalisto.ui.settings.SettingsViewModel
import com.karelisio.kalisto.update.AppVersion
import java.io.File

/**
 * Conteneur de dépendances manuel, unique pour toute l'application.
 *
 * L'import/export (transfer/) et la vérification de mise à jour (update/) y seront
 * ajoutés au fil des jalons.
 */
class AppContainer(context: Context) {

    val appContext: Context = context.applicationContext

    /** Version installée, issue du fichier VERSION à la racine du dépôt. */
    val appVersion: AppVersion = AppVersion.parse(BuildConfig.VERSION_NAME)

    /** Exercices intégrés et séances par défaut (assets/library.json). */
    val library: ExerciseLibrary by lazy { ExerciseLibrary.fromAssets(appContext) }

    private val database: KalistoDatabase by lazy { KalistoDatabase.build(appContext) }

    /** Données de l'appli : séances, exercices perso, suivi, réglages, import/export. */
    val repository: KalistoRepository by lazy {
        KalistoRepository(
            storage = RoomDataStorage(database, PreferencesStore(appContext)),
            backup = FileBackupStore(File(appContext.filesDir, FileBackupStore.FILE_NAME)),
            library = library,
        )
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
            initializer { PlayerViewModel(repository, createSavedStateHandle()) }
            initializer { ExercisesViewModel(repository) }
            initializer { CustomExoEditorViewModel(repository, createSavedStateHandle()) }
            initializer { EquipmentViewModel(repository) }
            initializer { SettingsViewModel(repository) }
        }
    }
}
