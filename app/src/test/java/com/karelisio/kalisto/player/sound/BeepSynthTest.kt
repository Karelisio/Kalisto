package com.karelisio.kalisto.player.sound

import com.karelisio.kalisto.domain.SoundProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** Générateur de bips : fréquence, forme d'onde, durée, enveloppe et gain des profils. */
class BeepSynthTest {

    private val rate = BeepSynth.SAMPLE_RATE

    /** Fréquence estimée par le nombre de passages par zéro montants sur la partie audible. */
    private fun frequency(pcm: ShortArray, from: Int, to: Int): Double {
        var crossings = 0
        var first = -1
        var last = -1
        for (i in from + 1 until to) {
            if (pcm[i - 1] < 0 && pcm[i] >= 0) {
                if (first < 0) first = i
                last = i
                crossings++
            }
        }
        return (crossings - 1) * rate.toDouble() / (last - first)
    }

    @Test
    fun `profils - valeurs de SOUND_PROFILES`() {
        assertEquals(BeepProfile(1.0, Waveform.SINE, 1.0), BeepProfile.of(SoundProfile.CLASSIC))
        assertEquals(BeepProfile(0.5, Waveform.SINE, 1.15), BeepProfile.of(SoundProfile.LOW))
        assertEquals(BeepProfile(1.6, Waveform.SINE, 0.9), BeepProfile.of(SoundProfile.HIGH))
        assertEquals(BeepProfile(0.75, Waveform.TRIANGLE, 0.95), BeepProfile.of(SoundProfile.SOFT))
        assertEquals(BeepProfile(1.2, Waveform.SQUARE, 0.45), BeepProfile.of(SoundProfile.SHARP))
    }

    @Test
    fun `duree - nombre d echantillons de la sequence`() {
        assertEquals(rate * 120 / 1000, BeepSynth.render(Beeps.COUNTDOWN, BeepProfile.of(SoundProfile.CLASSIC)).size)
        assertEquals(rate * 260 / 1000, BeepSynth.render(Beeps.PHASE_END, BeepProfile.of(SoundProfile.CLASSIC)).size)
        // Fin de séance : 660 à 0, 880 à 160 ms, 1100 à 320 ms (220 ms) → 540 ms.
        assertEquals(540, BeepSynth.durationMs(Beeps.FINISHED))
        assertEquals(rate * 540 / 1000, BeepSynth.render(Beeps.FINISHED, BeepProfile.of(SoundProfile.CLASSIC)).size)
        assertEquals(0, BeepSynth.render(emptyList(), BeepProfile.of(SoundProfile.CLASSIC)).size)
    }

    @Test
    fun `frequence - transposee par le ratio du profil`() {
        val tone = listOf(Tone(880.0, 400, 0.15))
        mapOf(SoundProfile.CLASSIC to 880.0, SoundProfile.LOW to 440.0, SoundProfile.HIGH to 1408.0, SoundProfile.SOFT to 660.0, SoundProfile.SHARP to 1056.0)
            .forEach { (p, expected) ->
                val pcm = BeepSynth.render(tone, BeepProfile.of(p))
                val f = frequency(pcm, 0, rate * 150 / 1000)
                assertEquals("$p", expected, f, expected * 0.01)
            }
    }

    @Test
    fun `sequence - chaque bip a sa frequence et son instant`() {
        val pcm = BeepSynth.render(Beeps.FINISHED, BeepProfile.of(SoundProfile.CLASSIC))
        assertEquals(660.0, frequency(pcm, 0, rate * 60 / 1000), 7.0)
        assertEquals(880.0, frequency(pcm, rate * 160 / 1000, rate * 220 / 1000), 9.0)
        assertEquals(1100.0, frequency(pcm, rate * 320 / 1000, rate * 400 / 1000), 11.0)
        // Silence entre deux bips (150 → 160 ms).
        val gap = (rate * 151 / 1000 until rate * 159 / 1000).maxOf { abs(pcm[it].toInt()) }
        assertEquals(0, gap)
    }

    @Test
    fun `formes d onde - sinus, triangle, carre`() {
        assertEquals(0.0, BeepSynth.wave(Waveform.SINE, 0.0), 1e-9)
        assertEquals(1.0, BeepSynth.wave(Waveform.SINE, 0.25), 1e-9)
        assertEquals(0.0, BeepSynth.wave(Waveform.TRIANGLE, 0.0), 1e-9)
        assertEquals(1.0, BeepSynth.wave(Waveform.TRIANGLE, 0.25), 1e-9)
        assertEquals(0.0, BeepSynth.wave(Waveform.TRIANGLE, 0.5), 1e-9)
        assertEquals(-1.0, BeepSynth.wave(Waveform.TRIANGLE, 0.75), 1e-9)
        assertEquals(0.5, BeepSynth.wave(Waveform.TRIANGLE, 1.125), 1e-9) // linéaire, périodique
        assertEquals(1.0, BeepSynth.wave(Waveform.SQUARE, 0.1), 0.0)
        assertEquals(-1.0, BeepSynth.wave(Waveform.SQUARE, 0.6), 0.0)
        // Carré rendu : valeurs symétriques, tout ou rien (à enveloppe près sur une période).
        val pcm = BeepSynth.render(listOf(Tone(500.0, 200, 0.15)), BeepProfile(1.0, Waveform.SQUARE, 1.0))
        val period = rate / 500
        val start = rate * 10 / 1000
        val window = (start until start + period).map { pcm[it].toInt() }
        assertTrue(window.count { it > 0 } in period / 2 - 1..period / 2 + 1)
        // Deux échantillons voisins de même signe : même amplitude (plateau), à l'enveloppe près.
        val plateau = window.zipWithNext().filter { (a, b) -> a > 0 && b > 0 }
        assertTrue(plateau.all { (a, b) -> abs(a - b) < a / 50 })
        // Triangle : pente constante entre deux sommets (différences voisines égales).
        val tri = BeepSynth.render(listOf(Tone(441.0, 200, 0.15)), BeepProfile(1.0, Waveform.TRIANGLE, 1.0))
        val slope = (start + 5 until start + 20).map { tri[it] - tri[it - 1] }
        assertTrue(slope.all { abs(it - slope.first()) <= abs(slope.first()) / 10 + 2 })
    }

    @Test
    fun `enveloppe - attaque sans clic, decroissance jusqu a 0,0001, gain du profil`() {
        assertEquals(0.0, BeepSynth.envelope(0.0, 100), 0.0)
        assertEquals(0.5, BeepSynth.envelope(BeepSynth.ATTACK_MS / 2, 10_000), 0.01) // mi-attaque
        assertTrue(BeepSynth.envelope(99.9, 100) < 0.0002)
        assertEquals(0.0, BeepSynth.envelope(100.0, 100), 0.0)
        val classic = BeepSynth.render(Beeps.PHASE_END, BeepProfile.of(SoundProfile.CLASSIC))
        assertEquals(0, classic.first().toInt())
        assertTrue(abs(classic.last().toInt()) < 10)
        val peak = classic.maxOf { abs(it.toInt()) }
        // 0,18 × 4,5 = 0,81 de la pleine échelle, crête à la fin de l'attaque (déjà un peu décrue).
        val atPeak = BeepSynth.envelope(BeepSynth.ATTACK_MS, 260)
        assertEquals(0.81 * atPeak * Short.MAX_VALUE, peak.toDouble(), 0.04 * Short.MAX_VALUE)
        val sharp = BeepSynth.render(Beeps.PHASE_END, BeepProfile.of(SoundProfile.SHARP))
        assertEquals(0.81 * 0.45 * atPeak * Short.MAX_VALUE, sharp.maxOf { abs(it.toInt()) }.toDouble(), 0.02 * Short.MAX_VALUE)
        // Jamais de saturation, même avec un gain élevé.
        val loud = BeepSynth.render(listOf(Tone(440.0, 50, 1.0)), BeepProfile(1.0, Waveform.SQUARE, 3.0))
        assertTrue(loud.all { abs(it.toInt()) <= (0.95 * Short.MAX_VALUE).toInt() + 1 })
    }
}
