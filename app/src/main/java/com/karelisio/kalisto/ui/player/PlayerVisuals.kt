package com.karelisio.kalisto.ui.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import com.karelisio.kalisto.R
import com.karelisio.kalisto.player.engine.Countdown
import com.karelisio.kalisto.player.engine.PlayerEngine
import com.karelisio.kalisto.ui.theme.LocalReduceMotion

/** Couleurs d'une phase : travail = primaire, repos = tertiaire. */
data class PhaseColors(val accent: Color, val container: Color, val onContainer: Color)

@Composable
fun phaseColors(rest: Boolean): PhaseColors {
    val c = MaterialTheme.colorScheme
    val reduceMotion = LocalReduceMotion.current
    val spec = if (reduceMotion) snap() else MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val accent by animateColorAsState(if (rest) c.tertiary else c.primary, spec, label = "accent")
    val container by animateColorAsState(if (rest) c.tertiaryContainer else c.primaryContainer, spec, label = "container")
    val onContainer by animateColorAsState(if (rest) c.onTertiaryContainer else c.onPrimaryContainer, spec, label = "onContainer")
    return PhaseColors(accent, container, onContainer)
}

/**
 * Anneau du minuteur : se vide en continu (recalculé à chaque image depuis l'horloge
 * monotone, sans saut d'une seconde) et pulse sur les 3 dernières secondes. Au centre, le
 * temps restant en chiffres énormes, ou l'objectif de répétitions ([repsTarget]).
 *
 * [onFrame] est appelé à chaque image tant que le décompte tourne : il fait avancer le
 * moteur même si le service n'est pas là (filet de sécurité, le service reste la source).
 */
@Composable
fun TimerRing(
    countdown: Countdown?,
    repsTarget: Int?,
    colors: PhaseColors,
    clock: () -> Long,
    onFrame: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
    centerEmoji: String? = null,
) {
    val reduceMotion = LocalReduceMotion.current
    val cd by rememberUpdatedState(countdown)
    val frame by rememberUpdatedState(onFrame)
    val now = remember { mutableLongStateOf(clock()) }
    LaunchedEffect(countdown?.endAt) {
        now.longValue = clock()
        if (countdown?.endAt == null) return@LaunchedEffect
        while (true) {
            // Animation « infinie » : suspendue par la politique des tests Compose.
            withInfiniteAnimationFrameNanos { }
            now.longValue = clock()
            frame()
        }
    }
    val seconds by remember { derivedStateOf { cd?.secondsAt(now.longValue) ?: 0 } }
    val running = countdown?.running == true

    val pulse = remember { Animatable(1f) }
    LaunchedEffect(seconds, running, reduceMotion) {
        if (!reduceMotion && running && seconds in 1..PlayerEngine.BEEP_SECONDS) {
            pulse.snapTo(PULSE_SCALE)
            pulse.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        } else {
            pulse.snapTo(1f)
        }
    }

    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val timeText = PlayerEngine.formatTime(seconds)
    val description = if (countdown != null) stringResource(R.string.player_time_left, timeText) else null
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val diameter: Dp = minOf(maxWidth, maxHeight)
        Box(
            Modifier
                .size(diameter)
                .graphicsLayer {
                    scaleX = pulse.value
                    scaleY = pulse.value
                }
                .semantics { if (description != null) contentDescription = description },
            contentAlignment = Alignment.Center,
        ) {
            // Géométrie et traits préparés une fois par taille ; l'horloge n'est lue qu'au
            // dessin : aucune recomposition ni allocation par image.
            val accent = colors.accent
            Box(
                Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val stroke = size.minDimension * RING_STROKE
                        val topLeft = Offset(stroke / 2, stroke / 2)
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val trackStroke = Stroke(stroke)
                        val progressStroke = Stroke(stroke, cap = StrokeCap.Round)
                        onDrawBehind {
                            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = trackStroke)
                            val fraction = cd?.fractionAt(now.longValue) ?: 1f
                            if (fraction > 0f) {
                                drawArc(accent, -90f, 360f * fraction, false, topLeft, arcSize, style = progressStroke)
                            }
                        }
                    },
            )
            val inner = diameter * 0.66f
            if (countdown != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    BigDigits(timeText, Modifier.size(width = inner, height = inner * (if (caption != null) 0.4f else 0.5f)))
                    caption?.let { RingCaption(it, inner) }
                }
            } else if (centerEmoji != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(centerEmoji, style = TextStyle(fontSize = (inner.value * 0.3f).sp), maxLines = 1)
                    caption?.let { RingCaption(it, inner) }
                }
            } else if (repsTarget != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    BigDigits(repsTarget.toString(), Modifier.size(width = inner * 0.8f, height = inner * 0.5f))
                    Text(
                        pluralStringResource(R.plurals.reps_unit, repsTarget),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Libellé sous les chiffres de l'anneau (« Changez de côté », reprise après les conseils). */
@Composable
private fun RingCaption(text: String, width: Dp) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 2,
        modifier = Modifier.width(width),
    )
}

/** Chiffres énormes à chasse fixe (`tnum`), ajustés à la place disponible. */
@Composable
fun BigDigits(text: String, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurface
    Box(modifier, contentAlignment = Alignment.Center) {
        BasicText(
            text = text,
            style = MaterialTheme.typography.displayLarge.copy(
                color = color,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = 240.sp, stepSize = 4.sp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Emoji dans une forme M3 qui se transforme (Morph) entre travail (éclat) et repos (cercle),
 * avec bascule de couleur. Sans morphing quand les animations sont réduites.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MorphBadge(emoji: String, rest: Boolean, colors: PhaseColors, size: Dp, modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val morph = remember { Morph(MaterialShapes.SoftBurst, MaterialShapes.Circle) }
    val progress = animateFloatAsState(
        targetValue = if (rest) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "morph",
    )
    val container = colors.container
    Box(
        modifier
            .size(size)
            .drawWithCache {
                val path = Path()
                val matrix = Matrix()
                onDrawBehind {
                    path.rewind()
                    morph.toPath(progress.value, path)
                    matrix.reset()
                    matrix.scale(this.size.width, this.size.height)
                    path.transform(matrix)
                    drawPath(path, container)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, style = TextStyle(fontSize = (size.value * 0.44f).sp), maxLines = 1)
    }
}

private const val PULSE_SCALE = 1.06f
private const val RING_STROKE = 0.065f
