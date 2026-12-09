package com.example.bustracker.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bustracker.ui.screens.BusDetailScreen
import com.example.bustracker.ui.screens.BusesRoute
import com.example.bustracker.ui.screens.DriverScreen
import com.example.bustracker.ui.screens.SettingsScreen

/** The three main places in the app. They appear in the bottom bar (phone) or side rail (tablet). */
enum class TopLevelDestination(val route: String, val label: String, val icon: ImageVector) {
    BUSES("buses", "Buses", Icons.Filled.DirectionsBus),
    DRIVER("driver", "Driver", Icons.Filled.Groups),
    SETTINGS("settings", "Settings", Icons.Filled.Settings)
}

private const val DETAIL_ROUTE = "bus/{busId}"
private fun detailRoute(busId: String) = "bus/$busId"

private fun NavController.goTo(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun BusTrackerApp(
    widthSizeClass: WindowWidthSizeClass,
    busViewModel: BusViewModel,
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val state by busViewModel.uiState.collectAsStateWithLifecycle()
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val driverEvents by busViewModel.driverEvents.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        val text = state.message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            busViewModel.dismissMessage()
        }
    }

    // Adaptive navigation: bottom bar on phones, side rail on wider screens.
    val showNavigation = currentRoute != DETAIL_ROUTE
    val useRail = widthSizeClass != WindowWidthSizeClass.Compact

    Row(modifier = Modifier.fillMaxSize()) {
        if (useRail && showNavigation) {
            NavigationRail {
                TopLevelDestination.entries.forEach { destination ->
                    NavigationRailItem(
                        selected = currentRoute == destination.route,
                        onClick = { navController.goTo(destination) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && showNavigation) {
                    NavigationBar {
                        TopLevelDestination.entries.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = { navController.goTo(destination) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = TopLevelDestination.BUSES.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(TopLevelDestination.BUSES.route) {
                    BusesRoute(
                        state = state,
                        widthSizeClass = widthSizeClass,
                        onFilterSelected = busViewModel::setFilter,
                        onRefresh = busViewModel::refresh,
                        onToggleFavourite = busViewModel::toggleFavourite,
                        onOpenDetail = { busId -> navController.navigate(detailRoute(busId)) }
                    )
                }
                composable(
                    route = DETAIL_ROUTE,
                    arguments = listOf(navArgument("busId") { type = NavType.StringType })
                ) { entry ->
                    val busId = entry.arguments?.getString("busId")
                    val ui = state.allBuses.firstOrNull { it.bus.id == busId }
                    BusDetailScreen(
                        ui = ui,
                        onBack = { navController.popBackStack() },
                        onToggleFavourite = { if (ui != null) busViewModel.toggleFavourite(ui) }
                    )
                }
                composable(TopLevelDestination.DRIVER.route) {
                    DriverScreen(
                        state = state,
                        events = driverEvents,
                        onSelectBus = busViewModel::selectDriverBus,
                        onChange = busViewModel::changePassengers,
                        onReset = busViewModel::resetDriverBus
                    )
                }
                composable(TopLevelDestination.SETTINGS.route) {
                    SettingsScreen(
                        settings = settings,
                        onDarkMode = settingsViewModel::setDarkMode,
                        onFullAtPercent = settingsViewModel::setFullAtPercent,
                        onLiveSimulation = settingsViewModel::setLiveSimulation,
                        onSaveServerUrl = busViewModel::saveServerUrlAndRefresh
                    )
                }
            }
        }
    }
}
