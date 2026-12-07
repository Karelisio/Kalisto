package com.karelisio.kalisto

import android.content.Context
import com.karelisio.kalisto.update.AppVersion

/**
 * Conteneur de dépendances manuel, unique pour toute l'application.
 *
 * Les dépôts (data/), l'import/export (exchange/, transfer/) et la vérification
 * de mise à jour (update/) y seront ajoutés au fil des jalons.
 */
class AppContainer(context: Context) {

    val appContext: Context = context.applicationContext

    /** Version installée, issue du fichier VERSION à la racine du dépôt. */
    val appVersion: AppVersion = AppVersion.parse(BuildConfig.VERSION_NAME)
}
