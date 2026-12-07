package com.karelisio.kalisto.ui.theme

import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Lecture du réglage système « Supprimer les animations » (Accessibilité), qui met
 * l'échelle de durée des animations (`ANIMATOR_DURATION_SCALE`) à 0.
 */
object ReduceMotion {

    fun animatorDurationScale(resolver: ContentResolver): Float =
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)

    /** Vrai si les animations doivent être réduites pour cette échelle. */
    fun isReduced(scale: Float): Boolean = scale <= 0f

    fun isReduced(context: Context): Boolean = isReduced(animatorDurationScale(context.contentResolver))
}

/** Vrai quand l'utilisateur a demandé de réduire les animations. Fourni par [KalistoTheme]. */
val LocalReduceMotion = compositionLocalOf { false }

/** Valeur observée en direct : se met à jour si le réglage change pendant que l'appli tourne. */
@Composable
fun rememberReduceMotion(): State<Boolean> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(ReduceMotion.isReduced(context)) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                state.value = ReduceMotion.isReduced(context)
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        state.value = ReduceMotion.isReduced(context)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return state
}
