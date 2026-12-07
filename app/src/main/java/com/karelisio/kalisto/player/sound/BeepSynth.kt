package com.karelisio.kalisto.player.sound

import com.karelisio.kalisto.domain.SoundProfile
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin

/** Forme d'onde d'un oscillateur (`OscillatorNode.type` de la PWA). */
enum class Waveform { SINE, TRIANGLE, SQUARE }

/**
 * Sonorité (`SOUND_PROFILES` de la version material-design) : [ratio] transpose toutes les
 * fréquences, [gain] compense le volume perçu (une onde carrée sonne bien plus fort).
 */
data class BeepProfile(val ratio: Double, val wave: Waveform, val gain: Double) {
    companion object {
        fun of(profile: SoundProfile): BeepProfile = when (profile) {
            SoundProfile.CLASSIC -> BeepProfile(1.0, Waveform.SINE, 1.0)
            SoundProfile.LOW -> BeepProfile(0.5, Waveform.SINE, 1.15)
            SoundProfile.HIGH -> BeepProfile(1.6, Waveform.SINE, 0.9)
            SoundProfile.SOFT -> BeepProfile(0.75, Waveform.TRIANGLE, 0.95)
            SoundProfile.SHARP -> BeepProfile(1.2, Waveform.SQUARE, 0.45)
        }
    }
}

/** Un bip `beep(freq, dur, vol)` de la PWA, joué [offsetMs] après le début de la séquence. */
data class Tone(val freqHz: Double, val durationMs: Int, val volume: Double, val offsetMs: Int = 0)

/** Bips du lecteur, fréquences de base de la PWA (avant transposition par le profil). */
object Beeps {
    /** 3-2-1 avant la fin d'un décompte. */
    val COUNTDOWN = listOf(Tone(880.0, 120, 0.12))

    /** Fin d'un décompte (travail chronométré ou repos). */
    val PHASE_END = listOf(Tone(1200.0, 260, 0.18))

    /** « Série faite ». */
    val SET_DONE = listOf(Tone(1200.0, 220, 0.18))

    /** « Changez de côté ». */
    val SIDE_SWITCH = listOf(Tone(700.0, 150, 0.15))

    /** Fin de la pause de côté approchant, ou décompte de reprise après les conseils. */
    val TICK = listOf(Tone(700.0, 90, 0.1))

    /** Reprise du chrono après la pause de côté. */
    val SIDE_RESUME = listOf(Tone(1000.0, 150, 0.15))

    /** Fin de séance : trois bips montants. */
    val FINISHED = listOf(Tone(660.0, 150, 0.15, 0), Tone(880.0, 150, 0.15, 160), Tone(1100.0, 220, 0.18, 320))

    /** Écoute d'un profil dans les réglages. */
    val PREVIEW = listOf(Tone(880.0, 140, 0.14, 0), Tone(1200.0, 180, 0.16, 170))
}

/**
 * Synthèse PCM 16 bits mono des bips (remplace ToneGenerator) : oscillateur à la fréquence
 * transposée, enveloppe d'attaque courte (anti-clic) puis décroissance exponentielle jusqu'à
 * 0,0001 sur la durée du bip (`exponentialRampToValueAtTime`), gain du profil. Pur et testé.
 */
object BeepSynth {

    const val SAMPLE_RATE = 44_100

    /** Attaque linéaire : évite le clic d'une onde qui démarre à pleine amplitude. */
    const val ATTACK_MS = 4.0

    /** Volume web (0,1–0,18) → amplitude PCM : 0,18 donne ~80 % de la pleine échelle. */
    const val LOUDNESS = 4.5

    private const val MAX_AMPLITUDE = 0.95
    private const val FLOOR = 0.0001

    /** Valeur de [wave] à la phase [cycles] (en périodes), entre -1 et 1 ; démarre à 0 (sinus, triangle). */
    fun wave(wave: Waveform, cycles: Double): Double {
        val f = cycles - floor(cycles)
        return when (wave) {
            Waveform.SINE -> sin(2 * PI * f)
            Waveform.TRIANGLE -> 1 - 4 * abs(((f + 0.25) - floor(f + 0.25)) - 0.5)
            Waveform.SQUARE -> if (f < 0.5) 1.0 else -1.0
        }
    }

    /** Enveloppe à l'instant [tMs] d'un bip de [durationMs] : attaque puis décroissance exponentielle. */
    fun envelope(tMs: Double, durationMs: Int): Double {
        if (tMs < 0 || tMs >= durationMs) return 0.0
        val attack = if (tMs < ATTACK_MS) tMs / ATTACK_MS else 1.0
        return attack * exp(ln(FLOOR) * tMs / durationMs)
    }

    /** Nombre d'échantillons de la séquence (fin du dernier bip). */
    fun sampleCount(tones: List<Tone>, sampleRate: Int = SAMPLE_RATE): Int =
        tones.maxOfOrNull { ((it.offsetMs + it.durationMs) * sampleRate / 1000.0).roundToInt() } ?: 0

    /** Durée de la séquence en ms. */
    fun durationMs(tones: List<Tone>): Int = tones.maxOfOrNull { it.offsetMs + it.durationMs } ?: 0

    /** Séquence [tones] jouée avec [profile], en échantillons signés 16 bits. */
    fun render(tones: List<Tone>, profile: BeepProfile, sampleRate: Int = SAMPLE_RATE): ShortArray {
        val n = sampleCount(tones, sampleRate)
        val mix = DoubleArray(n)
        tones.forEach { tone ->
            val freq = tone.freqHz * profile.ratio
            val amplitude = (tone.volume * profile.gain * LOUDNESS).coerceIn(0.0, MAX_AMPLITUDE)
            val start = (tone.offsetMs * sampleRate / 1000.0).roundToInt()
            val count = (tone.durationMs * sampleRate / 1000.0).roundToInt()
            for (i in 0 until count) {
                val at = start + i
                if (at >= n) break
                val tMs = i * 1000.0 / sampleRate
                mix[at] += amplitude * envelope(tMs, tone.durationMs) * wave(profile.wave, freq * i / sampleRate)
            }
        }
        return ShortArray(n) { (mix[it].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).roundToInt().toShort() }
    }
}
