package com.karelisio.kalisto.ui.player

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Physique pure des confettis du bilan : trajectoire balistique en forme fermée (gravité,
 * rotation constante, léger balancement), calculée à l'instant t sans état mutable. Positions
 * en fractions de la zone de dessin (x : largeur, y : hauteur), t en secondes.
 */
class Confetti(count: Int = COUNT, seed: Int = 0) {

    val count: Int = count
    private val x0 = FloatArray(count)
    private val y0 = FloatArray(count)
    private val vx = FloatArray(count)
    private val vy = FloatArray(count)
    private val rotation0 = FloatArray(count)
    private val spin = FloatArray(count)
    private val swayPhase = FloatArray(count)

    /** Taille relative (multipliée par la taille de base en px au dessin). */
    val scale = FloatArray(count)

    /** Indice de forme et de couleur (modulo le nombre disponible au dessin). */
    val shape = IntArray(count)
    val color = IntArray(count)

    init {
        val random = Random(seed)
        fun between(a: Float, b: Float) = a + random.nextFloat() * (b - a)
        for (i in 0 until count) {
            // Deux jets symétriques depuis le haut du bilan, vers le haut et l'extérieur.
            val left = i % 2 == 0
            x0[i] = if (left) between(0.25f, 0.45f) else between(0.55f, 0.75f)
            y0[i] = between(0.18f, 0.28f)
            vx[i] = if (left) between(-0.55f, 0.1f) else between(-0.1f, 0.55f)
            vy[i] = between(-0.9f, -0.3f)
            rotation0[i] = between(0f, 360f)
            spin[i] = between(-540f, 540f)
            swayPhase[i] = between(0f, 2f * PI.toFloat())
            scale[i] = between(0.6f, 1.15f)
            shape[i] = random.nextInt(SHAPE_SLOTS)
            color[i] = random.nextInt(COLOR_SLOTS)
        }
    }

    fun x(i: Int, t: Float): Float = x0[i] + vx[i] * t + SWAY * sin(SWAY_FREQUENCY * t + swayPhase[i])

    fun y(i: Int, t: Float): Float = y0[i] + vy[i] * t + 0.5f * GRAVITY * t * t

    fun rotation(i: Int, t: Float): Float = rotation0[i] + spin[i] * t

    companion object {
        const val COUNT = 72
        const val DURATION_S = 2.2f
        const val GRAVITY = 1.0f
        private const val SWAY = 0.02f
        private const val SWAY_FREQUENCY = 6f
        private const val FADE_START = 0.7f
        const val SHAPE_SLOTS = 64
        const val COLOR_SLOTS = 64

        /** Opacité commune : pleine, puis fondu sur les 30 % finaux ; 0 après [DURATION_S]. */
        fun alpha(t: Float): Float {
            val p = t / DURATION_S
            return when {
                p <= FADE_START -> 1f
                p >= 1f -> 0f
                else -> 1f - (p - FADE_START) / (1f - FADE_START)
            }
        }
    }
}
