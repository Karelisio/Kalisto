package com.karelisio.kalisto.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.karelisio.kalisto.KalistoApp
import com.karelisio.kalisto.MainActivity
import com.karelisio.kalisto.exchange.TestSupport
import com.karelisio.kalisto.player.SessionPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Test de fumée de l'interface sur la JVM (Robolectric, pas d'émulateur) : vraie activité,
 * vraie base Room (fichier temporaire du test) et vrai DataStore.
 *
 * La présentation (onboarding) est marquée terminée avant le lancement : elle a son propre
 * test ([TransferFlowTest]).
 */
@RunWith(RobolectricTestRunner::class)
class AppSmokeTest {

    val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Avant l'activité : présentation déjà vue (DataStore de cette application de test) et
     * échauffement automatique désactivé (activé par défaut, comme la version material-design) :
     * le parcours du lecteur démarre ainsi directement sur la première série de la séance.
     */
    private val onboardingDone = object : ExternalResource() {
        override fun before() {
            val app = ApplicationProvider.getApplicationContext<KalistoApp>()
            runBlocking {
                app.container.preferences.setOnboardingDone(true)
                // Nouveautés de cette version déjà vues : pas de feuille par-dessus les onglets.
                app.container.preferences.setLastSeenVersion(app.container.appVersion.toString())
                app.container.repository.updateSettings { it.copy(warmup = false) }
            }
        }
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(onboardingDone).around(compose)

    private val container get() = (compose.activity.application as KalistoApp).container
    private val player: SessionPlayer get() = container.player

    @OptIn(ExperimentalTestApi::class)
    private fun waitForText(text: String, timeoutMs: Long = 15_000) {
        compose.waitUntilAtLeastOneExists(hasText(text), timeoutMs)
    }

    /** Petit écran Robolectric : la liste défile jusqu'à l'exercice avant de le chercher. */
    @OptIn(ExperimentalTestApi::class)
    private fun libraryShows(name: String) {
        compose.waitUntilAtLeastOneExists(hasTestTag("exercises-list"), 15_000)
        compose.onNodeWithTag("exercises-list").performScrollToNode(hasText(name))
        waitForText(name)
    }

    private fun tab(name: String): SemanticsNodeInteraction = compose.onNodeWithTag("tab-$name")

    @Test
    fun `seances par defaut, onglets, editeur, lecteur et bilan enregistre`() {
        // ---- Onglet Séances : les 6 séances par défaut, semées au premier lancement.
        val defaults = TestSupport.library.defaultSessions
        waitForText(defaults.first().name)
        // Puce 🔥 de l'échauffement automatique (désactivé pour ce test) ; durée sans échauffement.
        waitForText("🔥 Échauff. + étir. · OFF")
        defaults.forEach { s ->
            compose.onNodeWithTag("sessions-list").performScrollToNode(hasText(s.name))
            compose.onNodeWithText(s.name).assertIsDisplayed()
        }

        // ---- Chaque onglet s'affiche.
        tab("Exercises").performClick()
        libraryShows("Pompes")
        // Bibliothèque à 3 onglets : échauffement et étirements de la version material-design.
        compose.onNodeWithTag("libtab-WARMUP").performClick()
        libraryShows("Montées de genoux")
        compose.onNodeWithTag("libtab-STRETCH").performClick()
        libraryShows("Étirement pectoraux (au mur)")
        compose.onNodeWithTag("libtab-EXOS").performClick()
        libraryShows("Pompes")
        tab("Tracking").performClick()
        waitForText("Aucune séance enregistrée")
        tab("Stats").performClick()
        waitForText("Pas encore de statistiques")
        tab("Settings").performClick()
        waitForText("Annonces vocales")
        tab("Sessions").performClick()

        // ---- Éditeur d'une séance (toucher la carte), puis retour.
        val fullBody = defaults.first { it.id == "s_full" }
        compose.onNodeWithTag("sessions-list").performScrollToNode(hasText(fullBody.name))
        compose.onNodeWithText(fullBody.name).performClick()
        waitForText("Modifier la séance")
        compose.onNodeWithContentDescription("Retour").performClick()
        waitForText(fullBody.name)

        // ---- Lecteur : première série à répétitions, « Série faite » → repos, Passer → série 2.
        compose.onNodeWithTag("sessions-list").performScrollToNode(hasTestTag("start-s_full"))
        compose.onNodeWithTag("start-s_full").performClick()
        waitForText("Série 1 / 3")
        compose.onNodeWithText(fullBody.exos.first().name).assertIsDisplayed()
        compose.onNodeWithTag("player-set-done").performClick()
        waitForText("REPOS")
        compose.onNodeWithTag("player-toggle").assertIsDisplayed()
        compose.onNodeWithText("−15 s").performClick()
        compose.onNodeWithContentDescription("Passer le repos").performClick()
        waitForText("Série 2 / 3")
        assertEquals(1, compose.runOnIdle { player.state.value!!.stepIndex }) // une étape par série (travail + repos)

        // ---- Quitter avec confirmation : la séance est abandonnée.
        compose.onNodeWithContentDescription("Quitter la séance").performClick()
        compose.onNodeWithText("Quitter").performClick()
        waitForText(fullBody.name)
        compose.runOnIdle { assertNull(player.state.value) }

        // ---- Séance menée jusqu'au bilan, enregistrée dans le suivi.
        compose.onNodeWithTag("sessions-list").performScrollToNode(hasTestTag("start-s_full"))
        compose.onNodeWithTag("start-s_full").performClick()
        waitForText("Série 1 / 3")
        compose.runOnIdle { while (player.state.value?.isFinished == false) player.skip() }
        waitForText("Séance terminée !")
        compose.onNodeWithTag("review-save").performClick()
        waitForText("Séance enregistrée dans ton suivi ✓")
        val logs = runBlocking { container.repository.logs.first() }
        assertEquals(listOf(fullBody.name), logs.map { it.sessionName })
        assertEquals(fullBody.exos.size, logs.single().exercises.size)
        // Format material-design, relu depuis Room : « comme prévu » = reps null, bilan sans ressenti ni note.
        assertTrue(logs.single().exercises.all { it.completed && it.hasReps && it.reps == null && it.actualSets == null })
        assertEquals(com.karelisio.kalisto.domain.LogReview(null, ""), logs.single().review)

        tab("Tracking").performClick()
        waitForText(fullBody.name)
        compose.onNodeWithText("Aucune séance enregistrée").assertDoesNotExist()

        // ---- Stats : la séance du jour compte (série en cours, calendrier).
        tab("Stats").performClick()
        waitForText("Séance faite aujourd’hui ✓")
        compose.onNodeWithTag("stats-streak").assertExists()
    }
}
