package com.karelisio.kalisto.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.karelisio.kalisto.R
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

// Routes typées (navigation-compose + kotlinx.serialization).

// ---------- Onglets ----------
@Serializable data object SessionsRoute
@Serializable data object ExercisesRoute
@Serializable data object TrackingRoute
@Serializable data object StatsRoute
@Serializable data object SettingsRoute

// ---------- Écrans empilés (sans barre de navigation) ----------
/** Création (`sessionId` nul) ou édition d'une séance. */
@Serializable data class SessionEditorRoute(val sessionId: String? = null)

/** Lecteur de séance (jalon 4 ; écran provisoire pour l'instant). */
@Serializable data class PlayerRoute(val sessionId: String)

/** Création (`exoId` nul) ou édition d'un exercice perso. */
@Serializable data class CustomExoEditorRoute(val exoId: String? = null)

@Serializable data object EquipmentRoute

/** Import des données (Réglages, onboarding, lien ou fichier reçu). */
@Serializable data object ImportRoute

/** Présentation animée (premier lancement, ou relancée depuis les Réglages). */
@Serializable data object OnboardingRoute

/** Autorisations de l'appli (Réglages). */
@Serializable data object PermissionsRoute

/** Rappels d'entraînement (Réglages). */
@Serializable data object RemindersRoute

/** Les 5 onglets de la barre de navigation. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    @DrawableRes val selectedIcon: Int,
    @DrawableRes val unselectedIcon: Int,
) {
    Sessions(SessionsRoute, SessionsRoute::class, R.string.tab_sessions, R.drawable.ic_tab_sessions, R.drawable.ic_tab_sessions),
    Exercises(ExercisesRoute, ExercisesRoute::class, R.string.tab_exercises, R.drawable.ic_tab_exercises, R.drawable.ic_tab_exercises),
    Tracking(TrackingRoute, TrackingRoute::class, R.string.tab_tracking, R.drawable.ic_tab_tracking, R.drawable.ic_tab_tracking_outlined),
    Stats(StatsRoute, StatsRoute::class, R.string.tab_stats, R.drawable.ic_tab_stats, R.drawable.ic_tab_stats_outlined),
    Settings(SettingsRoute, SettingsRoute::class, R.string.tab_settings, R.drawable.ic_tab_settings, R.drawable.ic_tab_settings_outlined),
}
