package com.karelisio.kalisto.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.karelisio.kalisto.ui.theme.LocalReduceMotion

/**
 * Célébration de fin de séance : confettis en formes Material 3 (cookie, cœur, trèfle…) aux
 * couleurs du thème, ~2 s, une seule fois par bilan. Le temps est lu dans la phase de dessin
 * (aucune recomposition par image) et les tracés sont préparés une fois (`drawWithCache`).
 * Rien si les animations sont réduites. Ne capte aucun toucher.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Celebration(key: String, modifier: Modifier = Modifier) {
    if (LocalReduceMotion.current) return
    var played by rememberSaveable(key) { mutableStateOf(false) }
    if (played) return
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(key) {
        val start = withFrameNanos { it }
        while (time.floatValue < Confetti.DURATION_S) {
            withFrameNanos { now -> time.floatValue = (now - start) / NANOS_PER_SECOND }
        }
        played = true
    }
    val confetti = remember { Confetti(seed = key.hashCode()) }
    val scheme = MaterialTheme.colorScheme
    val colors = remember(scheme) {
        listOf(scheme.primary, scheme.secondary, scheme.tertiary, scheme.primaryContainer, scheme.tertiaryContainer, scheme.error)
    }
    Box(
        modifier
            .fillMaxSize()
            .testTag("celebration")
            .drawWithCache {
                // Tracés unitaires centrés sur l'origine : translation + rotation + échelle au dessin.
                val paths = SHAPES.map { shape -> Morph(shape, shape).toPath(0f).apply { translate(Offset(-0.5f, -0.5f)) } }
                val base = PARTICLE_SIZE.toPx()
                onDrawBehind {
                    val t = time.floatValue
                    val alpha = Confetti.alpha(t)
                    if (alpha <= 0f) return@onDrawBehind
                    val w = size.width
                    val h = size.height
                    for (i in 0 until confetti.count) {
                        val y = confetti.y(i, t) * h
                        if (y > h + base) continue
                        translate(confetti.x(i, t) * w, y) {
                            rotate(confetti.rotation(i, t), pivot = Offset.Zero) {
                                scale(base * confetti.scale[i], pivot = Offset.Zero) {
                                    drawPath(paths[confetti.shape[i] % paths.size], colors[confetti.color[i] % colors.size], alpha)
                                }
                            }
                        }
                    }
                }
            },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val SHAPES = listOf(
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Heart,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Triangle,
    MaterialShapes.Pill,
    MaterialShapes.Sunny,
    MaterialShapes.Diamond,
    MaterialShapes.SoftBurst,
)

private val PARTICLE_SIZE = 14.dp
private const val NANOS_PER_SECOND = 1_000_000_000f
