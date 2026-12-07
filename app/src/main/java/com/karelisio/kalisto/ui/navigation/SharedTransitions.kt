package com.karelisio.kalisto.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.karelisio.kalisto.ui.theme.LocalReduceMotion

/** Portée de transition partagée (SharedTransitionLayout autour du NavHost). */
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** Portée d'animation de la destination courante (fournie par chaque `composable<>`). */
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Clé de transformation de conteneur : carte de séance ↔ éditeur ↔ lecteur. */
fun sessionSharedKey(sessionId: String?): String = "session-${sessionId ?: "new"}"

/**
 * Modificateur « container transform » partagé par la carte de séance et les écrans qu'elle
 * ouvre. Sans effet hors NavHost (previews) ou quand les animations sont réduites.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedSessionBounds(key: String, shape: Shape): Modifier {
    val shared = LocalSharedTransitionScope.current
    val animated = LocalNavAnimatedVisibilityScope.current
    if (shared == null || animated == null || LocalReduceMotion.current) return this
    return with(shared) {
        this@sharedSessionBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = animated,
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}
