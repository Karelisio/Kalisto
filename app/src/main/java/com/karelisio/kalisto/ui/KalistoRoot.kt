package com.karelisio.kalisto.ui

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.karelisio.kalisto.R
import com.karelisio.kalisto.ui.customexo.CustomExoEditorScreen
import com.karelisio.kalisto.ui.editor.SessionEditorScreen
import com.karelisio.kalisto.ui.equipment.EquipmentScreen
import com.karelisio.kalisto.ui.exercises.ExercisesScreen
import com.karelisio.kalisto.ui.navigation.CustomExoEditorRoute
import com.karelisio.kalisto.ui.navigation.EquipmentRoute
import com.karelisio.kalisto.ui.navigation.ExercisesRoute
import com.karelisio.kalisto.ui.navigation.ImportRoute
import com.karelisio.kalisto.ui.navigation.OnboardingRoute
import com.karelisio.kalisto.ui.navigation.PermissionsRoute
import com.karelisio.kalisto.ui.navigation.LocalNavAnimatedVisibilityScope
import com.karelisio.kalisto.ui.navigation.LocalSharedTransitionScope
import com.karelisio.kalisto.ui.navigation.PlayerRoute
import com.karelisio.kalisto.ui.navigation.RemindersRoute
import com.karelisio.kalisto.ui.navigation.SessionEditorRoute
import com.karelisio.kalisto.ui.navigation.SessionsRoute
import com.karelisio.kalisto.ui.navigation.SettingsRoute
import com.karelisio.kalisto.ui.navigation.StatsRoute
import com.karelisio.kalisto.ui.navigation.TopLevelDestination
import com.karelisio.kalisto.ui.navigation.TrackingRoute
import com.karelisio.kalisto.ui.onboarding.OnboardingScreen
import com.karelisio.kalisto.ui.permissions.PermissionsScreen
import com.karelisio.kalisto.ui.permissions.openSettings
import com.karelisio.kalisto.ui.player.PlayerScreen
import com.karelisio.kalisto.ui.reminders.RemindersScreen
import com.karelisio.kalisto.ui.sessions.SessionsScreen
import com.karelisio.kalisto.ui.settings.SettingsActions
import com.karelisio.kalisto.ui.settings.SettingsScreen
import com.karelisio.kalisto.ui.stats.StatsScreen
import com.karelisio.kalisto.ui.theme.LocalReduceMotion
import com.karelisio.kalisto.ui.tracking.TrackingScreen
import com.karelisio.kalisto.ui.transfer.ImportScreen
import com.karelisio.kalisto.ui.update.UpdateSheet
import com.karelisio.kalisto.ui.update.WhatsNewSheet
import com.karelisio.kalisto.ui.update.UpdateSheetActions
import com.karelisio.kalisto.update.AppVersion
import com.karelisio.kalisto.update.UpdateCheckResult
import com.karelisio.kalisto.update.UpdateManager
import kotlinx.coroutines.launch

/** Navigation demandée par un rappel (notification). */
sealed interface ReminderNav {
    data object OpenSessions : ReminderNav
    data class StartSession(val sessionId: String) : ReminderNav
}

private fun NavDestination?.isTopLevel(): Boolean =
    this?.hierarchy?.any { d -> TopLevelDestination.entries.any { d.hasRoute(it.routeClass) } } == true

/** Écrans empilés qui glissent latéralement (les autres utilisent la transformation de conteneur). */
private fun NavDestination.slides(): Boolean =
    hasRoute(EquipmentRoute::class) || hasRoute(CustomExoEditorRoute::class) || hasRoute(ImportRoute::class) || hasRoute(PermissionsRoute::class) ||
        hasRoute(RemindersRoute::class)

/** Écrans où la feuille de mise à jour attend (séance en cours, présentation, import). */
private fun NavDestination?.defersUpdateSheet(): Boolean =
    this != null && (hasRoute(PlayerRoute::class) || hasRoute(OnboardingRoute::class) || hasRoute(ImportRoute::class))

/** Dépile seulement si l'entrée est encore au premier plan (évite un double retour). */
private fun NavHostController.popFrom(entry: NavBackStackEntry) {
    if (entry.lifecycle.currentState == Lifecycle.State.RESUMED) popBackStack()
}

/** Ouvre un onglet comme la barre de navigation (pile de l'onglet conservée). */
private fun NavHostController.openTab(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Squelette de l'appli : barre de navigation à 5 onglets (masquée sur les écrans empilés),
 * NavHost dans un SharedTransitionLayout (transformation carte de séance → éditeur / lecteur).
 *
 * [onboardingDone] : null tant qu'inconnu ; faux au premier lancement → présentation par-dessus
 * les Séances. [pendingImport] : un import reçu attend → écran d'import (même pendant ou avant
 * la présentation, qui reprend ensuite). [openPlayerSessionId] : séance en cours à afficher
 * (toucher de la notification du lecteur) ; [onOpenPlayerHandled] est appelé une fois traitée.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun KalistoRoot(
    appVersion: AppVersion,
    viewModelFactory: ViewModelProvider.Factory,
    onboardingDone: Boolean? = true,
    onOnboardingFinished: () -> Unit = {},
    pendingImport: Boolean = false,
    updates: UpdateManager? = null,
    openPlayerSessionId: String? = null,
    onOpenPlayerHandled: () -> Unit = {},
    reminderNav: ReminderNav? = null,
    onReminderNavHandled: () -> Unit = {},
    whatsNewAuto: Boolean = false,
    onWhatsNewDismissed: () -> Unit = {},
    whatsNewNotes: () -> String? = { null },
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBar = currentDestination == null || currentDestination.isTopLevel()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    // Présentation au premier lancement (une fois par lancement), puis import reçu par-dessus.
    var onboardingOpened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(onboardingDone, pendingImport, currentDestination) {
        if (currentDestination == null || onboardingDone == null) return@LaunchedEffect
        if (!onboardingDone && !onboardingOpened) {
            onboardingOpened = true
            navController.navigate(OnboardingRoute) { launchSingleTop = true }
        }
        if (pendingImport && !currentDestination.hasRoute(ImportRoute::class)) {
            navController.navigate(ImportRoute) { launchSingleTop = true }
        }
    }

    LaunchedEffect(openPlayerSessionId, currentDestination) {
        val id = openPlayerSessionId ?: return@LaunchedEffect
        if (currentDestination == null) return@LaunchedEffect // graphe pas encore prêt
        if (!currentDestination.hasRoute(PlayerRoute::class)) {
            navController.navigate(PlayerRoute(id)) { launchSingleTop = true }
        }
        onOpenPlayerHandled()
    }

    LaunchedEffect(reminderNav, currentDestination) {
        val nav = reminderNav ?: return@LaunchedEffect
        if (currentDestination == null) return@LaunchedEffect
        when (nav) {
            ReminderNav.OpenSessions -> if (!currentDestination.hasRoute(PlayerRoute::class)) {
                navController.openTab(TopLevelDestination.Sessions)
            }
            is ReminderNav.StartSession -> if (!currentDestination.hasRoute(PlayerRoute::class)) {
                navController.navigate(PlayerRoute(nav.sessionId)) { launchSingleTop = true }
            }
        }
        onReminderNavHandled()
    }

    /** Après « Enregistrer dans le suivi » : confirmation, avec accès direct au suivi. */
    fun confirmSaved() {
        scope.launch {
            val result = snackbar.showSnackbar(
                message = resources.getString(R.string.review_saved),
                actionLabel = resources.getString(R.string.review_saved_action),
                withDismissAction = true,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) navController.openTab(TopLevelDestination.Tracking)
        }
    }

    val reduceMotion = LocalReduceMotion.current
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when {
            reduceMotion -> EnterTransition.None
            targetState.destination.slides() -> slideInHorizontally(spatial) { it / 4 } + fadeIn(effects)
            else -> fadeIn(effects)
        }
    }
    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (reduceMotion) ExitTransition.None else fadeOut(effects)
    }
    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when {
            reduceMotion -> ExitTransition.None
            initialState.destination.slides() -> slideOutHorizontally(spatial) { it / 4 } + fadeOut(effects)
            else -> fadeOut(effects)
        }
    }
    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (reduceMotion) EnterTransition.None else fadeIn(effects)
    }

    val context = LocalContext.current
    if (updates != null) {
        val updateState by updates.state.collectAsStateWithLifecycle()
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { updates.onResume() }
        LaunchedEffect(updates) {
            updates.manualCheckResults.collect { result ->
                snackbar.showSnackbar(
                    resources.getString(if (result == UpdateCheckResult.UP_TO_DATE) R.string.update_up_to_date else R.string.update_check_failed),
                )
            }
        }
        if (!currentDestination.defersUpdateSheet()) {
            UpdateSheet(
                state = updateState,
                installedVersion = appVersion.toString(),
                actions = UpdateSheetActions(
                    onUpdate = updates::start,
                    onLater = updates::later,
                    onDismiss = updates::dismiss,
                    onOpenInstallSettings = { context.openSettings(updates.installPermissionIntent()) },
                ),
            )
        }
    }

    // « ✨ Nouveautés » : d'elles-mêmes après une mise à jour, ou depuis les Réglages.
    var whatsNewOpen by rememberSaveable { mutableStateOf(false) }
    if ((whatsNewAuto || whatsNewOpen) && !currentDestination.defersUpdateSheet()) {
        val notes = remember { whatsNewNotes() }
        WhatsNewSheet(
            version = appVersion.toString(),
            notes = notes,
            auto = whatsNewAuto && !whatsNewOpen,
            onDismiss = {
                whatsNewOpen = false
                onWhatsNewDismissed()
            },
        )
    }

    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            Scaffold(
                // Pas d'inset haut ici : chaque écran gère la barre d'état via sa barre d'application.
                contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                bottomBar = {
                    AnimatedVisibility(
                        visible = showBar,
                        enter = if (reduceMotion) EnterTransition.None else expandVertically() + fadeIn(),
                        exit = if (reduceMotion) ExitTransition.None else shrinkVertically() + fadeOut(),
                    ) {
                        NavigationBar {
                            TopLevelDestination.entries.forEach { destination ->
                                val selected = currentDestination?.hierarchy?.any { it.hasRoute(destination.routeClass) } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navController.openTab(destination) },
                                    modifier = Modifier.testTag("tab-${destination.name}"),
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
                    }
                },
                snackbarHost = { SnackbarHost(snackbar) },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = SessionsRoute,
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                    enterTransition = enter,
                    exitTransition = exit,
                    popEnterTransition = popEnter,
                    popExitTransition = popExit,
                ) {
                    composable<SessionsRoute> {
                        Provide(this) {
                            SessionsScreen(
                                viewModel = viewModel(factory = viewModelFactory),
                                onCreate = { navController.navigate(SessionEditorRoute()) },
                                onOpen = { id -> navController.navigate(SessionEditorRoute(id)) },
                                onStart = { id -> navController.navigate(PlayerRoute(id)) },
                            )
                        }
                    }
                    composable<SessionEditorRoute> { entry ->
                        Provide(this) {
                            SessionEditorScreen(
                                viewModel = viewModel(factory = viewModelFactory),
                                onClose = { navController.popFrom(entry) },
                                onStart = { id -> navController.navigate(PlayerRoute(id)) },
                                onManageEquipment = { navController.navigate(EquipmentRoute) },
                            )
                        }
                    }
                    composable<PlayerRoute> { entry ->
                        Provide(this) {
                            PlayerScreen(
                                viewModel = viewModel(factory = viewModelFactory),
                                onExit = { saved ->
                                    navController.popFrom(entry)
                                    if (saved) confirmSaved()
                                },
                                onManageEquipment = { navController.navigate(EquipmentRoute) },
                            )
                        }
                    }
                    composable<ExercisesRoute> {
                        Provide(this) {
                            ExercisesScreen(
                                viewModel = viewModel(factory = viewModelFactory),
                                onCreateCustom = { navController.navigate(CustomExoEditorRoute()) },
                                onEditCustom = { id -> navController.navigate(CustomExoEditorRoute(id)) },
                                onManageEquipment = { navController.navigate(EquipmentRoute) },
                            )
                        }
                    }
                    composable<CustomExoEditorRoute> { entry ->
                        Provide(this) {
                            CustomExoEditorScreen(viewModel = viewModel(factory = viewModelFactory), onClose = { navController.popFrom(entry) })
                        }
                    }
                    composable<TrackingRoute> { Provide(this) { TrackingScreen(viewModel = viewModel(factory = viewModelFactory)) } }
                    composable<StatsRoute> { Provide(this) { StatsScreen(viewModel = viewModel(factory = viewModelFactory)) } }
                    composable<SettingsRoute> {
                        Provide(this) {
                            SettingsScreen(
                                viewModel = viewModel(factory = viewModelFactory),
                                appVersion = appVersion,
                                actions = SettingsActions(
                                    onOpenEquipment = { navController.navigate(EquipmentRoute) },
                                    onImport = { navController.navigate(ImportRoute) { launchSingleTop = true } },
                                    onOpenPermissions = { navController.navigate(PermissionsRoute) },
                                    onOpenReminders = { navController.navigate(RemindersRoute) },
                                    onReplayOnboarding = { navController.navigate(OnboardingRoute) { launchSingleTop = true } },
                                    onCheckUpdate = { updates?.checkNow() },
                                    onWhatsNew = { whatsNewOpen = true },
                                ),
                            )
                        }
                    }
                    composable<ImportRoute> { entry ->
                        Provide(this) {
                            ImportScreen(
                                viewModel = viewModel(factory = viewModelFactory),
                                onClose = { navController.popFrom(entry) },
                                onImported = {
                                    if (entry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                                        // Présentation pas finie : elle reprend (elle est dessous) ; sinon, retour aux Séances.
                                        if (onboardingDone == true) {
                                            navController.popBackStack(SessionsRoute, inclusive = false)
                                        } else {
                                            navController.popBackStack()
                                        }
                                    }
                                },
                            )
                        }
                    }
                    composable<OnboardingRoute> { entry ->
                        Provide(this) {
                            OnboardingScreen(
                                onImport = { navController.navigate(ImportRoute) { launchSingleTop = true } },
                                onFinish = {
                                    onOnboardingFinished()
                                    navController.popFrom(entry)
                                },
                            )
                        }
                    }
                    composable<PermissionsRoute> { entry ->
                        Provide(this) { PermissionsScreen(onBack = { navController.popFrom(entry) }) }
                    }
                    composable<RemindersRoute> { entry ->
                        Provide(this) {
                            RemindersScreen(viewModel = viewModel(factory = viewModelFactory), onBack = { navController.popFrom(entry) })
                        }
                    }
                    composable<EquipmentRoute> { entry ->
                        Provide(this) {
                            EquipmentScreen(viewModel = viewModel(factory = viewModelFactory), onBack = { navController.popFrom(entry) })
                        }
                    }
                }
            }
        }
    }
}

/** Expose la portée d'animation de la destination aux transitions partagées. */
@Composable
private fun Provide(scope: AnimatedContentScope, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides scope, content = content)
}
