package com.karelisio.kalisto.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.karelisio.kalisto.R
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

/** Routes typées (navigation-compose + kotlinx.serialization). */
@Serializable data object SessionsRoute
@Serializable data object TrackingRoute
@Serializable data object StatsRoute
@Serializable data object SettingsRoute

/** Les 4 onglets de la barre de navigation. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    @DrawableRes val selectedIcon: Int,
    @DrawableRes val unselectedIcon: Int,
) {
    Sessions(SessionsRoute, SessionsRoute::class, R.string.tab_sessions, R.drawable.ic_tab_sessions, R.drawable.ic_tab_sessions),
    Tracking(TrackingRoute, TrackingRoute::class, R.string.tab_tracking, R.drawable.ic_tab_tracking, R.drawable.ic_tab_tracking_outlined),
    Stats(StatsRoute, StatsRoute::class, R.string.tab_stats, R.drawable.ic_tab_stats, R.drawable.ic_tab_stats_outlined),
    Settings(SettingsRoute, SettingsRoute::class, R.string.tab_settings, R.drawable.ic_tab_settings, R.drawable.ic_tab_settings_outlined),
}
