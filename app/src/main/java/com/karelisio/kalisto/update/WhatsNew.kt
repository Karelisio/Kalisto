package com.karelisio.kalisto.update

/**
 * Feuille « ✨ Nouveautés » montrée une fois après une mise à jour (`prepareChangelogNotice` de
 * la version material-design) : la version installée diffère de la dernière vue. Une première
 * installation ne déclenche rien (il n'y a pas d'« avant ») ; une mise à jour depuis une version
 * qui ne notait pas la version vue est reconnue à la présentation déjà faite ([usedBefore]).
 */
object WhatsNew {

    fun shouldShow(lastSeen: String?, current: String, usedBefore: Boolean): Boolean =
        lastSeen != current && (lastSeen != null || usedBefore)
}
