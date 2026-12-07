package com.karelisio.kalisto.transfer

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Adresse unique de la version web (PWA « Calisthénie Maison »). */
const val PWA_URL = "https://karelisio.github.io/Calisthenie-Maison/"

object WebApp {

    private const val CHROME = "com.android.chrome"

    /**
     * Ouvre la version web, dans Chrome de préférence : c'est là que la PWA installée garde
     * ses données (et que le lien de transfert `intent://` fonctionne). Repli : navigateur par défaut.
     * @return faux si aucun navigateur n'est installé.
     */
    fun open(context: Context): Boolean {
        val view = Intent(Intent.ACTION_VIEW, PWA_URL.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
        return try {
            context.startActivity(Intent(view).setPackage(CHROME))
            true
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(view)
                true
            } catch (_: ActivityNotFoundException) {
                false
            }
        }
    }
}
