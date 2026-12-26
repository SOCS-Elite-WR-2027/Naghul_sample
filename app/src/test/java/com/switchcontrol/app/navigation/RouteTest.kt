package com.switchcontrol.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteTest {

    private val allRoutes = listOf(
        Route.Splash,
        Route.Login,
        Route.PinSetup,
        Route.Onboarding,
        Route.Dashboard,
        Route.Calls,
        Route.Messages,
        Route.Media,
        Route.SmartHome,
        Route.Emergency,
        Route.Settings,
        Route.AccessibilitySetup,
        Route.SwitchConfig,
        Route.ScanControl,
        Route.ScanSpeed,
        Route.Appearance,
        Route.Help,
        Route.About,
        Route.Profile
    )

    @Test
    fun `every destination has a unique path`() {
        assertEquals(allRoutes.size, allRoutes.map { it.path }.toSet().size)
    }

    @Test
    fun `paths are non blank and url safe`() {
        allRoutes.forEach { route ->
            assertTrue(route.path.isNotBlank())
            assertTrue(route.path.none { it == ' ' || it == '/' })
        }
    }

    @Test
    fun `the splash leads to login, onboarding or dashboard`() {
        assertEquals(Route.Login, postSplashDestination(locked = true, onboardingCompleted = true))
        assertEquals(Route.Onboarding, postSplashDestination(locked = false, onboardingCompleted = false))
        assertEquals(Route.Dashboard, postSplashDestination(locked = false, onboardingCompleted = true))
    }
}
