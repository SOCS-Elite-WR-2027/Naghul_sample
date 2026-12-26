package com.switchcontrol.app.navigation

/** All destinations of the app. */
sealed class Route(val path: String) {
    data object Splash : Route("splash")
    data object Login : Route("login")
    data object PinSetup : Route("pin_setup")
    data object Onboarding : Route("onboarding")
    data object Dashboard : Route("dashboard")
    data object Calls : Route("calls")
    data object Messages : Route("messages")
    data object Media : Route("media")
    data object SmartHome : Route("smart_home")
    data object Emergency : Route("emergency")
    data object Settings : Route("settings")
    data object Profile : Route("profile")
    data object AccessibilitySetup : Route("accessibility_setup")
    data object SwitchConfig : Route("switch_config")
    data object ScanControl : Route("scan_control")
    data object ScanSpeed : Route("scan_speed")
    data object Appearance : Route("appearance")
    data object Help : Route("help")
    data object About : Route("about")
}
