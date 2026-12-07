package com.karelisio.kalisto.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.RoundedPolygon

/** Formes expressives utilisées comme « pastilles » d'emoji, choisies de façon stable. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val BadgeShapes: List<RoundedPolygon> = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Sunny,
    MaterialShapes.Cookie6Sided,
    MaterialShapes.SoftBurst,
    MaterialShapes.Flower,
    MaterialShapes.Puffy,
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Gem,
    MaterialShapes.Clover8Leaf,
)

/** Rôle tonal d'une pastille. */
enum class BadgeTone { Primary, Secondary, Tertiary, Neutral }

/** Index stable (indépendant du processus) pour varier formes et couleurs. */
fun stableIndex(seed: String, modulo: Int): Int = Math.floorMod(seed.hashCode(), modulo)

/**
 * Emoji posé dans une forme MaterialShapes tonale. La forme et la couleur dérivent de
 * [seed] (id de l'exercice ou de la séance) : un même exercice garde toujours la même.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EmojiBadge(
    emoji: String,
    seed: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    shape: RoundedPolygon? = null,
    tone: BadgeTone? = null,
) {
    val polygon = shape ?: BadgeShapes[stableIndex(seed, BadgeShapes.size)]
    val (container, content) = toneColors(tone ?: BadgeTone.entries[stableIndex(seed + "#", 3)])
    Surface(
        shape = polygon.toShape(),
        color = container,
        contentColor = content,
        modifier = modifier.size(size),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = emoji,
                // Taille de l'emoji en sp proportionnelle au conteneur, sans dépendre du zoom police.
                style = TextStyle(fontSize = (size.value * 0.46f).sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun toneColors(tone: BadgeTone): Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (tone) {
        BadgeTone.Primary -> c.primaryContainer to c.onPrimaryContainer
        BadgeTone.Secondary -> c.secondaryContainer to c.onSecondaryContainer
        BadgeTone.Tertiary -> c.tertiaryContainer to c.onTertiaryContainer
        BadgeTone.Neutral -> c.surfaceContainerHighest to c.onSurfaceVariant
    }
}
