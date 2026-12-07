package com.karelisio.kalisto.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.karelisio.kalisto.ui.navigation.SessionsRoute
import com.karelisio.kalisto.ui.navigation.SettingsRoute
import com.karelisio.kalisto.ui.navigation.StatsRoute
import com.karelisio.kalisto.ui.navigation.TopLevelDestination
import com.karelisio.kalisto.ui.navigation.TrackingRoute
import com.karelisio.kalisto.ui.sessions.SessionsScreen
import com.karelisio.kalisto.ui.settings.SettingsScreen
import com.karelisio.kalisto.ui.stats.StatsScreen
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import com.karelisio.kalisto.ui.tracking.TrackingScreen
import com.karelisio.kalisto.update.AppVersion

/** Squelette de l'appli : barre de navigation à 4 onglets + NavHost. */
@Composable
fun KalistoRoot(appVersion: AppVersion) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val reduceMotion = LocalReduceMotion.current
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val enter: EnterTransition = if (reduceMotion) EnterTransition.None else fadeIn(effectsSpec)
    val exit: ExitTransition = if (reduceMotion) ExitTransition.None else fadeOut(effectsSpec)

    Scaffold(
        // Pas d'inset haut ici : chaque écran gère la barre d'état via sa LargeTopAppBar.
        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any { it.hasRoute(destination.routeClass) } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(if (selected) destination.selectedIcon else destination.unselectedIcon),
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(destination.label)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SessionsRoute,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { enter },
            popExitTransition = { exit },
        ) {
            composable<SessionsRoute> { SessionsScreen() }
            composable<TrackingRoute> { TrackingScreen() }
            composable<StatsRoute> { StatsScreen() }
            composable<SettingsRoute> { SettingsScreen(appVersion = appVersion) }
        }
    }
}
