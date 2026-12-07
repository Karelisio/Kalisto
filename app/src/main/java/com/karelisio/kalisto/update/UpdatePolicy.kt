package com.karelisio.kalisto.update

/** Règles pures : quand vérifier, quand proposer une mise à jour. */
object UpdatePolicy {

    /** Au plus une vérification automatique toutes les 6 heures. */
    const val CHECK_INTERVAL_MS: Long = 6 * 60 * 60 * 1000L

    /**
     * Vérifier maintenant ? Toujours si forcé (« Rechercher une mise à jour ») ; sinon si la
     * dernière vérification date d'au moins 6 h, ou si l'horloge a reculé.
     */
    fun shouldCheck(lastCheckMs: Long, nowMs: Long, force: Boolean = false): Boolean =
        force || lastCheckMs <= 0L || nowMs < lastCheckMs || nowMs - lastCheckMs >= CHECK_INTERVAL_MS

    /**
     * Proposer la release ? Elle doit être plus récente que la version installée et porter un APK.
     * Une version ignorée (« Plus tard ») n'est reproposée qu'à la suivante, sauf recherche forcée.
     */
    fun shouldOffer(release: ReleaseInfo, installed: AppVersion, ignoredTag: String?, force: Boolean = false): Boolean {
        if (release.asset == null || release.version <= installed) return false
        if (force) return true
        val ignored = ignoredTag?.let(AppVersion::parseOrNull) ?: return true
        return release.version > ignored
    }
}
