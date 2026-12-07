package com.karelisio.kalisto

import android.app.Application

/** Point d'entrée de l'application : crée le conteneur de dépendances (DI manuelle). */
class KalistoApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
