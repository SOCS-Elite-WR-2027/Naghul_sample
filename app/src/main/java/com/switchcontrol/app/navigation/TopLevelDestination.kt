package com.switchcontrol.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * A destination reachable from the persistent navigation (side rail on wide
 * screens, dashboard cards on phones).
 */
data class TopLevelDestination(
    val route: Route,
    val label: String,
    val icon: ImageVector
)

val TopLevelDestinations: List<TopLevelDestination> = listOf(
    TopLevelDestination(Route.Dashboard, "Home", Icons.Rounded.Dashboard),
    TopLevelDestination(Route.Calls, "Calls", Icons.Rounded.Call),
    TopLevelDestination(Route.Messages, "Messages", Icons.Rounded.Chat),
    TopLevelDestination(Route.Media, "Media", Icons.Rounded.PlayCircle),
    TopLevelDestination(Route.SmartHome, "Smart home", Icons.Rounded.Home),
    TopLevelDestination(Route.Settings, "Settings", Icons.Rounded.Settings)
)

/** True for the destinations that the persistent navigation can show. */
fun isTopLevelRoute(route: String?): Boolean =
    route != null && TopLevelDestinations.any { it.route.path == route }
