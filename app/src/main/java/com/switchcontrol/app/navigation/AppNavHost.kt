package com.switchcontrol.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.security.ProfileSession
import com.switchcontrol.app.ui.components.SwitchNavigationRail
import com.switchcontrol.app.ui.screens.about.AboutScreen
import com.switchcontrol.app.ui.screens.accessibility.AccessibilitySetupScreen
import com.switchcontrol.app.ui.screens.appearance.AppearanceScreen
import com.switchcontrol.app.ui.screens.calls.PhoneCallsScreen
import com.switchcontrol.app.ui.screens.dashboard.DashboardScreen
import com.switchcontrol.app.ui.screens.emergency.EmergencyScreen
import com.switchcontrol.app.ui.screens.help.HelpScreen
import com.switchcontrol.app.ui.screens.login.LoginScreen
import com.switchcontrol.app.ui.screens.login.PinSetupScreen
import com.switchcontrol.app.ui.screens.media.MediaControlScreen
import com.switchcontrol.app.ui.screens.messages.MessagesScreen
import com.switchcontrol.app.ui.screens.onboarding.OnboardingScreen
import com.switchcontrol.app.ui.screens.profile.ProfileScreen
import com.switchcontrol.app.ui.screens.scan.ScanningControlScreen
import com.switchcontrol.app.ui.screens.settings.SettingsHubScreen
import com.switchcontrol.app.ui.screens.smarthome.SmartHomeScreen
import com.switchcontrol.app.ui.screens.speed.ScanSpeedScreen
import com.switchcontrol.app.ui.screens.splash.SplashScreen
import com.switchcontrol.app.ui.screens.switchconfig.SwitchConfigScreen
import com.switchcontrol.app.ui.settings.SettingsViewModel

/**
 * Root navigation. On phones the dashboard is the hub and every screen is
 * pushed on top of it. On tablets, unfolded foldables and desktop windows a
 * persistent side rail is shown for the top-level destinations, while focused
 * flows (onboarding, emergency, scan controls...) still take over the full
 * screen.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val ready by settingsViewModel.ready.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val layout = navigationLayoutForWidth(maxWidth.value)
        val showRail = layout.usesSideRail && isTopLevelRoute(currentRoute)

        Row(modifier = Modifier.fillMaxSize()) {
            if (showRail) {
                SwitchNavigationRail(
                    selectedRoute = currentRoute,
                    onNavigate = { route -> navController.navigateTopLevel(route) }
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                SwitchNavGraph(
                    navController = navController,
                    settings = settings,
                    ready = ready,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

/** Moves between top-level destinations without stacking duplicates. */
private fun NavHostController.navigateTopLevel(route: Route) {
    navigate(route.path) {
        popUpTo(Route.Dashboard.path) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun SwitchNavGraph(
    navController: NavHostController,
    settings: AppSettings,
    ready: Boolean,
    settingsViewModel: SettingsViewModel
) {
    NavHost(navController = navController, startDestination = Route.Splash.path) {
        composable(Route.Splash.path) {
            SplashScreen(
                ready = ready,
                onboardingCompleted = settings.onboardingCompleted,
                onFinished = { _ ->
                    val destination = postSplashDestination(
                        locked = !ProfileSession.unlocked,
                        onboardingCompleted = settings.onboardingCompleted
                    )
                    navController.navigate(destination.path) {
                        popUpTo(Route.Splash.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Login.path) {
            LoginScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onCreatePin = { navController.navigate(Route.PinSetup.path) },
                onUnlocked = {
                    val destination = if (settings.onboardingCompleted) {
                        Route.Dashboard
                    } else {
                        Route.Onboarding
                    }
                    navController.navigate(destination.path) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.PinSetup.path) {
            PinSetupScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onDone = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Route.Onboarding.path) {
            OnboardingScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onOpenSettings = { navController.navigate(Route.Appearance.path) },
                onFinish = {
                    settingsViewModel.update { it.copy(onboardingCompleted = true) }
                    navController.navigate(Route.Dashboard.path) {
                        popUpTo(Route.Onboarding.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Dashboard.path) {
            DashboardScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onNavigate = { route -> navController.navigate(route.path) }
            )
        }

        composable(Route.Calls.path) {
            PhoneCallsScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Messages.path) {
            MessagesScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Media.path) {
            MediaControlScreen(settings = settings, onBack = { navController.popBackStack() })
        }

        composable(Route.SmartHome.path) {
            SmartHomeScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Emergency.path) {
            EmergencyScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Settings.path) {
            SettingsHubScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onNavigate = { route -> navController.navigate(route.path) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Profile.path) {
            ProfileScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onNavigate = { route -> navController.navigate(route.path) },
                onSignOut = {
                    ProfileSession.unlocked = false
                    navController.navigate(Route.Login.path) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.AccessibilitySetup.path) {
            AccessibilitySetupScreen(onBack = { navController.popBackStack() })
        }

        composable(Route.SwitchConfig.path) {
            SwitchConfigScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.ScanControl.path) {
            ScanningControlScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onOpenSetup = { navController.navigate(Route.AccessibilitySetup.path) },
                onOpenSpeed = { navController.navigate(Route.ScanSpeed.path) }
            )
        }

        composable(Route.ScanSpeed.path) {
            ScanSpeedScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Appearance.path) {
            AppearanceScreen(
                settings = settings,
                settingsViewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Help.path) {
            HelpScreen(onBack = { navController.popBackStack() })
        }

        composable(Route.About.path) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
