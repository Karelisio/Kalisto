package com.karelisio.kalisto.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfettiTest {

    @Test
    fun `deterministe pour une graine`() {
        val a = Confetti(seed = 42)
        val b = Confetti(seed = 42)
        for (i in 0 until a.count) {
            assertEquals(a.x(i, 1.3f), b.x(i, 1.3f), 0f)
            assertEquals(a.y(i, 1.3f), b.y(i, 1.3f), 0f)
            assertEquals(a.rotation(i, 1.3f), b.rotation(i, 1.3f), 0f)
        }
    }

    @Test
    fun `jet vers le haut puis chute par gravite`() {
        val c = Confetti(seed = 7)
        for (i in 0 until c.count) {
            assertTrue("départ dans le haut", c.y(i, 0f) in 0.18f..0.28f)
            assertTrue("monte d'abord", c.y(i, 0.1f) < c.y(i, 0f))
            assertTrue("retombe ensuite", c.y(i, Confetti.DURATION_S) > c.y(i, 0.5f))
        }
    }

    @Test
    fun `fondu final`() {
        assertEquals(1f, Confetti.alpha(0f), 0f)
        assertEquals(1f, Confetti.alpha(Confetti.DURATION_S * 0.7f), 1e-4f)
        assertTrue(Confetti.alpha(Confetti.DURATION_S * 0.85f) in 0.01f..0.99f)
        assertEquals(0f, Confetti.alpha(Confetti.DURATION_S), 0f)
        assertEquals(0f, Confetti.alpha(10f), 0f)
    }
}
