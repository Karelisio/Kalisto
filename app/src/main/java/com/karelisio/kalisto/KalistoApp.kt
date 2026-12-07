package com.karelisio.kalisto

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Point d'entrée de l'application : crée le conteneur de dépendances (DI manuelle). */
class KalistoApp : Application() {

    lateinit var container: AppContainer
        private set

    /** Portée des travaux qui doivent survivre aux écrans (semis initial…). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, applicationScope)
        // Séances par défaut au premier lancement (une seule fois).
        applicationScope.launch { container.repository.ensureInitialized() }
        container.syncWidgets()
        // Rappels : reprogrammés à chaque lancement (filet si une alarme a été perdue, ex. arrêt forcé).
        applicationScope.launch {
            runCatching { container.reminders.reschedule() }.onFailure { Log.w("KalistoReminders", "reprogrammation", it) }
        }
    }
}
