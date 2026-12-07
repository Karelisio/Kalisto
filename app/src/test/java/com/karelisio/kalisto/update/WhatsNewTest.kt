package com.karelisio.kalisto.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Feuille « ✨ Nouveautés » : section du changelog et affichage unique après une mise à jour. */
class WhatsNewTest {

    private val md = """
        # Changelog

        Intro.

        ## 0.3.0

        - Bibliothèque à **3 onglets**.
        - Thème clair / sombre.

        ## 0.2.0

        Première version utilisable.

        - Séances.

        ## 0.1.0
    """.trimIndent()

    @Test
    fun `section d une version, jusqu au titre suivant`() {
        assertEquals("- Bibliothèque à **3 onglets**.\n- Thème clair / sombre.", Changelog.section(md, "0.3.0"))
        assertEquals("Première version utilisable.\n\n- Séances.", Changelog.section(md, "0.2.0"))
        // Section vide ou absente ; pas de confusion avec un préfixe (0.3 ≠ 0.3.0).
        assertNull(Changelog.section(md, "0.1.0"))
        assertNull(Changelog.section(md, "0.4.0"))
        assertNull(Changelog.section(md, "0.3"))
        assertEquals("- x", Changelog.section("## v1.0.0\n- x\n", "1.0.0"))
    }

    @Test
    fun `le vrai CHANGELOG contient la version du fichier VERSION`() {
        val root = File(".").canonicalFile.let { if (File(it, "VERSION").exists()) it else it.parentFile }
        val version = File(root, "VERSION").readText().trim()
        val notes = Changelog.section(File(root, "CHANGELOG.md").readText(), version)
        assertNotNull("## $version manquant dans CHANGELOG.md", notes)
        assertTrue(Changelog.parse(notes!!).isNotEmpty())
    }

    @Test
    fun `affichee une fois apres une mise a jour, jamais a la premiere installation`() {
        // Première installation : rien d'avant.
        assertFalse(WhatsNew.shouldShow(lastSeen = null, current = "0.3.0", usedBefore = false))
        // Mise à jour depuis une version qui ne notait pas la version vue (présentation déjà faite).
        assertTrue(WhatsNew.shouldShow(lastSeen = null, current = "0.3.0", usedBefore = true))
        // Mise à jour notée.
        assertTrue(WhatsNew.shouldShow(lastSeen = "0.2.0", current = "0.3.0", usedBefore = true))
        // Déjà vue.
        assertFalse(WhatsNew.shouldShow(lastSeen = "0.3.0", current = "0.3.0", usedBefore = true))
    }
}
