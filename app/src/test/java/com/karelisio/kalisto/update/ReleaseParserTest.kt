package com.karelisio.kalisto.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseParserTest {

    private fun release(tag: String, assets: String, extra: String = "") = """
        {"tag_name":"$tag","name":"Kalisto $tag","draft":false,"prerelease":false,$extra
         "body":"## 0.2.0\n- Import","assets":[$assets],"html_url":"https://github.com/x"}
    """.trimIndent()

    private fun asset(name: String, size: Long = 1234) =
        """{"name":"$name","size":$size,"content_type":"application/vnd.android.package-archive",
            "browser_download_url":"https://github.com/Karelisio/Kalisto/releases/download/v0.2.0/$name"}"""

    @Test
    fun `lit tag, version, changelog et l'APK`() {
        val info = ReleaseParser.parse(release("v0.2.0", asset("kalisto-v0.2.0.apk", 5_000_000)))!!
        assertEquals("v0.2.0", info.tag)
        assertEquals(AppVersion(0, 2, 0), info.version)
        assertEquals("## 0.2.0\n- Import", info.body)
        assertEquals(ReleaseAsset("kalisto-v0.2.0.apk", "https://github.com/Karelisio/Kalisto/releases/download/v0.2.0/kalisto-v0.2.0.apk", 5_000_000), info.asset)
    }

    @Test
    fun `choisit l'APK du tag parmi plusieurs fichiers`() {
        val info = ReleaseParser.parse(release("v0.2.0", listOf(asset("notes.txt"), asset("kalisto-v0.1.9.apk"), asset("kalisto-v0.2.0.apk")).joinToString(",")))!!
        assertEquals("kalisto-v0.2.0.apk", info.asset?.name)
        val other = ReleaseParser.parse(release("v0.2.0", listOf(asset("app-release.apk"), asset("kalisto-v0.2.0-arm64.apk")).joinToString(",")))!!
        assertEquals("kalisto-v0.2.0-arm64.apk", other.asset?.name)
    }

    @Test
    fun `sans APK kalisto, asset nul`() {
        assertNull(ReleaseParser.parse(release("v0.2.0", asset("app-release.apk")))!!.asset)
        assertNull(ReleaseParser.parse(release("v0.2.0", ""))!!.asset)
    }

    @Test
    fun `refuse un JSON illisible, un tag hors semver, un brouillon ou une preversion`() {
        assertNull(ReleaseParser.parse("pas du json"))
        assertNull(ReleaseParser.parse("[]"))
        assertNull(ReleaseParser.parse(release("nightly", asset("kalisto-vnightly.apk"))))
        assertNull(ReleaseParser.parse(release("v0.3.0", asset("kalisto-v0.3.0.apk")).replace("\"prerelease\":false", "\"prerelease\":true")))
        assertNull(ReleaseParser.parse(release("v0.3.0", asset("kalisto-v0.3.0.apk")).replace("\"draft\":false", "\"draft\":true")))
    }
}
