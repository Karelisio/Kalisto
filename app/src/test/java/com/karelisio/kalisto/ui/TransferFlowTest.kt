package com.karelisio.kalisto.ui

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.karelisio.kalisto.KalistoApp
import com.karelisio.kalisto.MainActivity
import com.karelisio.kalisto.exchange.TestSupport
import com.karelisio.kalisto.transfer.ImportIntents
import com.karelisio.kalisto.transfer.ImportSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Premier lancement par le lien de transfert de la version web (`kalisto://import` + extra
 * `payload` réel de la PWA) : écran d'import direct, résumé, import, puis présentation reprise
 * et parcourue jusqu'au bout ; les séances importées sont visibles avec le bandeau d'annulation.
 */
@RunWith(RobolectricTestRunner::class)
class TransferFlowTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<KalistoApp>()

    @OptIn(ExperimentalTestApi::class)
    private fun waitForTag(tag: String, timeoutMs: Long = 15_000) = compose.waitUntilAtLeastOneExists(hasTestTag(tag), timeoutMs)

    @OptIn(ExperimentalTestApi::class)
    private fun waitForText(text: String, timeoutMs: Long = 15_000) = compose.waitUntilAtLeastOneExists(hasText(text), timeoutMs)

    @Test
    fun `lien de transfert au premier lancement, import puis presentation complete`() {
        val payload = TestSupport.resource("/fixtures/pwa_export.b64gz.txt").trim()
        val expected = app.container.repository.parseImport(payload)
        val names = expected.data.sessions!!.map { it.name }

        val intent = Intent(app, MainActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .setData(Uri.parse("kalisto://import"))
            .putExtra(ImportIntents.EXTRA_PAYLOAD, payload)

        ActivityScenario.launch<MainActivity>(intent).use {
            // ---- Écran d'import directement au résumé (avant la présentation).
            waitForTag("import-summary")
            compose.onNodeWithTag("import-summary").assertTextEquals(expected.summary)
            assertEquals("9 séances, 3 exercices perso, 42 entrées de suivi", expected.summary)

            // Appli neuve (séances par défaut) : un seul bouton « Importer ».
            compose.onNodeWithTag("import-confirm").performClick()
            waitForText("Données importées ✓")

            // ---- La présentation reprend après l'import ; on la parcourt jusqu'au bout.
            waitForTag("onboarding")
            var guard = 0
            while (true) {
                val done = compose.onAllNodesWithText("C’est parti").fetchSemanticsNodes().any()
                compose.onNodeWithTag("onboarding-next").performClick()
                compose.waitForIdle()
                if (done) break
                check(++guard < 20) { "présentation sans fin" }
            }

            // ---- Séances importées, bandeau d'annulation visible.
            waitForText(names.first())
            compose.onNodeWithTag("import-undo-banner").assertExists()
            names.forEach { name ->
                compose.onNodeWithTag("sessions-list").performScrollToNode(hasText(name))
                compose.onNodeWithText(name).assertExists()
            }
            val prefs = app.container.preferences
            assertTrue(runBlocking { prefs.onboardingDone.first() })
            assertEquals(names, runBlocking { app.container.repository.sessions.first() }.map { it.name })

            // ---- « Garder » masque le bandeau.
            compose.onNodeWithTag("sessions-list").performScrollToIndex(0) // le bandeau est le 1er élément
            compose.onNodeWithTag("import-keep").performClick()
            compose.waitUntil(5_000) { compose.onAllNodesWithTag("import-undo-banner").fetchSemanticsNodes().isEmpty() }
        }
    }

    /**
     * Lien de l'appli material-design : `kalisto://import?payload=…` ouvert par un simple
     * startActivity(ACTION_VIEW) — sans catégorie BROWSABLE — doit atteindre MainActivity
     * (le filtre exige DEFAULT, qu'Android ajoute à tout startActivity implicite), puis
     * mener à l'écran d'import avec la charge lue dans l'URI.
     */
    @Test
    fun `lien material-design avec la charge dans l URI - resolu sans BROWSABLE puis import`() {
        val payload = TestSupport.resource("/fixtures/pwa_export.b64gz.txt").trim()
        val uri = Uri.parse("kalisto://import?payload=$payload")
        val view = Intent(Intent.ACTION_VIEW, uri)
        assertTrue(Intent.CATEGORY_BROWSABLE !in view.categories.orEmpty())
        val resolved = app.packageManager.queryIntentActivities(view, PackageManager.MATCH_DEFAULT_ONLY)
        assertTrue("MainActivity introuvable : $resolved", resolved.any { it.activityInfo.name == MainActivity::class.java.name })
        val browsable = Intent(view).addCategory(Intent.CATEGORY_BROWSABLE)
        assertTrue(app.packageManager.queryIntentActivities(browsable, PackageManager.MATCH_DEFAULT_ONLY).any { it.activityInfo.name == MainActivity::class.java.name })
        assertEquals(ImportSource.Payload(payload), ImportIntents.parse(view))
        assertEquals(ImportSource.Payload(payload), ImportIntents.parse(Intent(Intent.ACTION_VIEW, Uri.parse("kalisto://import#payload=$payload"))))

        val expected = app.container.repository.parseImport(payload)
        ActivityScenario.launch<MainActivity>(Intent(view).setClass(app, MainActivity::class.java)).use {
            waitForTag("import-summary")
            compose.onNodeWithTag("import-summary").assertTextEquals(expected.summary)
        }
    }
}
