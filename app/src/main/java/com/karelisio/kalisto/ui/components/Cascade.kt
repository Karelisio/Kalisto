package com.karelisio.kalisto.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

/**
 * Mémorise les éléments déjà apparus : seuls ceux du premier affichage entrent en cascade
 * (décalage par index), ceux révélés ensuite par le défilement apparaissent sans délai.
 */
class CascadeTracker internal constructor() {
    private val seen = HashSet<Any>()
    private val createdAt = SystemClock.uptimeMillis()

    internal fun firstTime(key: Any): Boolean = seen.add(key)
    internal fun delayFor(index: Int): Long =
        if (SystemClock.uptimeMillis() - createdAt > INITIAL_WINDOW_MS) 0L else index.coerceAtMost(MAX_STAGGERED) * STEP_MS

    private companion object {
        const val INITIAL_WINDOW_MS = 500L
        const val MAX_STAGGERED = 8
        const val STEP_MS = 45L
    }
}

@Composable
fun rememberCascadeTracker(): CascadeTracker = remember { CascadeTracker() }

/**
 * Apparition en cascade (fondu + montée sur ressort). Aucun effet si les animations sont
 * réduites ou si l'élément est déjà apparu.
 */
@Composable
fun CascadeItem(
    key: Any,
    index: Int,
    tracker: CascadeTracker,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val animate = remember(key) { tracker.firstTime(key) } && !reduceMotion
    val progress = remember(key) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(key) {
        if (progress.value < 1f) {
            delay(tracker.delayFor(index))
            progress.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    Box(
        modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 40.dp.toPx()
        },
    ) { content() }
}
