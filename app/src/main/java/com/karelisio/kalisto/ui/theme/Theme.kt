package com.karelisio.kalisto.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext

/**
 * Thème Material 3 Expressive de Kalisto.
 *
 * - Couleurs dynamiques (Material You) dès Android 12, sinon schéma maison orange/corail.
 * - Mode sombre automatique (suit le système).
 * - Mouvements « expressive », remplacés par « standard » si l'utilisateur réduit les animations.
 */
@Composable
fun KalistoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> KalistoDarkColors
        else -> KalistoLightColors
    }
    val reduceMotion by rememberReduceMotion()

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = if (reduceMotion) MotionScheme.standard() else MotionScheme.expressive(),
            typography = KalistoTypography,
            content = content,
        )
    }
}
