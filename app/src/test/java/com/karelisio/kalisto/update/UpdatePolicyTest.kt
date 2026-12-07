package com.karelisio.kalisto.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePolicyTest {

    private val hour = 60 * 60 * 1000L
    private val now = 1_800_000_000_000L
    private val installed = AppVersion(0, 2, 0)

    private fun release(tag: String, withApk: Boolean = true) = ReleaseInfo(
        tag = tag,
        version = AppVersion.parse(tag),
        body = "",
        asset = if (withApk) ReleaseAsset("kalisto-$tag.apk", "https://x/kalisto-$tag.apk", 10) else null,
    )

    @Test
    fun `verifie au plus toutes les 6 heures`() {
        assertTrue(UpdatePolicy.shouldCheck(lastCheckMs = 0, nowMs = now))
        assertFalse(UpdatePolicy.shouldCheck(now - 5 * hour, now))
        assertFalse(UpdatePolicy.shouldCheck(now - 6 * hour + 1, now))
        assertTrue(UpdatePolicy.shouldCheck(now - 6 * hour, now))
        assertTrue(UpdatePolicy.shouldCheck(now + hour, now)) // horloge reculée
        assertTrue(UpdatePolicy.shouldCheck(now - hour, now, force = true))
    }

    @Test
    fun `propose seulement une version plus recente avec APK`() {
        assertTrue(UpdatePolicy.shouldOffer(release("v0.2.1"), installed, null))
        assertTrue(UpdatePolicy.shouldOffer(release("v0.10.0"), AppVersion(0, 9, 9), null))
        assertFalse(UpdatePolicy.shouldOffer(release("v0.2.0"), installed, null))
        assertFalse(UpdatePolicy.shouldOffer(release("v0.1.9"), installed, null))
        assertFalse(UpdatePolicy.shouldOffer(release("v0.3.0", withApk = false), installed, null))
    }

    @Test
    fun `version ignoree jusqu'a la suivante, sauf recherche forcee`() {
        assertFalse(UpdatePolicy.shouldOffer(release("v0.3.0"), installed, ignoredTag = "v0.3.0"))
        assertTrue(UpdatePolicy.shouldOffer(release("v0.3.1"), installed, ignoredTag = "v0.3.0"))
        assertTrue(UpdatePolicy.shouldOffer(release("v0.3.0"), installed, ignoredTag = "v0.3.0", force = true))
        assertTrue(UpdatePolicy.shouldOffer(release("v0.3.0"), installed, ignoredTag = "illisible"))
    }

    @Test
    fun `compare la version installee en debug`() {
        assertEquals(AppVersion(0, 2, 0), AppVersion.parse("0.2.0-debug"))
        assertTrue(UpdatePolicy.shouldOffer(release("v0.2.1"), AppVersion.parse("0.2.0-debug"), null))
    }
}
