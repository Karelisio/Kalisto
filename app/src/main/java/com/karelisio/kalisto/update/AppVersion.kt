package com.karelisio.kalisto.update

/**
 * Version sémantique de l'application (MAJEUR.MINEUR.CORRECTIF).
 *
 * Sert à afficher la version et, plus tard, à la comparer au tag de la dernière
 * GitHub Release (format `vX.Y.Z`) pour proposer une mise à jour.
 */
data class AppVersion(val major: Int, val minor: Int, val patch: Int) : Comparable<AppVersion> {

    init {
        require(major >= 0 && minor >= 0 && patch >= 0) { "Version négative : $major.$minor.$patch" }
    }

    /** Forme affichée : `0.1.0`. */
    override fun toString(): String = "$major.$minor.$patch"

    /** Nom du tag Git / GitHub Release : `v0.1.0`. */
    val tag: String get() = "v$this"

    override fun compareTo(other: AppVersion): Int =
        compareValuesBy(this, other, AppVersion::major, AppVersion::minor, AppVersion::patch)

    companion object {
        private val PATTERN = Regex("""^v?(\d+)\.(\d+)\.(\d+)(?:[-+].*)?$""")

        /** Lit `0.1.0`, `v0.1.0` ou `0.1.0-debug` ; retourne null si le format est invalide. */
        fun parseOrNull(raw: String): AppVersion? {
            val match = PATTERN.matchEntire(raw.trim()) ?: return null
            val (major, minor, patch) = match.destructured
            return runCatching { AppVersion(major.toInt(), minor.toInt(), patch.toInt()) }.getOrNull()
        }

        fun parse(raw: String): AppVersion =
            parseOrNull(raw) ?: throw IllegalArgumentException("Version invalide : « $raw »")
    }
}
