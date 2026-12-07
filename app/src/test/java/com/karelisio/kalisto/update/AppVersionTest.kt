package com.karelisio.kalisto.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionTest {

    @Test
    fun `lit une version simple et la formate`() {
        val version = AppVersion.parse("0.1.0")
        assertEquals(AppVersion(0, 1, 0), version)
        assertEquals("0.1.0", version.toString())
        assertEquals("v0.1.0", version.tag)
    }

    @Test
    fun `accepte le prefixe v, un suffixe et des espaces`() {
        assertEquals(AppVersion(1, 2, 3), AppVersion.parse(" v1.2.3\n"))
        assertEquals(AppVersion(0, 1, 0), AppVersion.parse("0.1.0-debug"))
    }

    @Test
    fun `refuse les formats invalides`() {
        assertNull(AppVersion.parseOrNull("1.2"))
        assertNull(AppVersion.parseOrNull("abc"))
        assertNull(AppVersion.parseOrNull(""))
    }

    @Test
    fun `compare numeriquement et non lexicalement`() {
        assertTrue(AppVersion.parse("0.10.0") > AppVersion.parse("0.9.9"))
        assertTrue(AppVersion.parse("1.0.0") > AppVersion.parse("0.99.99"))
        assertEquals(0, AppVersion.parse("v2.0.0").compareTo(AppVersion.parse("2.0.0")))
    }
}
