package com.switchcontrol.app.navigation

/**
 * Width class of the current window, following the Material 3 window size
 * classes. It decides whether the navigation is rendered as a bottom-hub
 * (compact phones) or as a side rail (tablets, foldables unfolded, desktop).
 *
 * Kept free of Compose types so it can be unit-tested at any width.
 */
enum class NavigationLayout { COMPACT, MEDIUM, EXPANDED }

object NavigationBreakpoints {
    /** Phones below this width stay on the single-column hub layout. */
    const val MEDIUM_MIN_DP = 600f

    /** Large tablets / desktop windows can show a full side rail. */
    const val EXPANDED_MIN_DP = 840f
}

fun navigationLayoutForWidth(widthDp: Float): NavigationLayout = when {
    widthDp < NavigationBreakpoints.MEDIUM_MIN_DP -> NavigationLayout.COMPACT
    widthDp < NavigationBreakpoints.EXPANDED_MIN_DP -> NavigationLayout.MEDIUM
    else -> NavigationLayout.EXPANDED
}

/** True when this layout has enough room for a persistent side rail. */
val NavigationLayout.usesSideRail: Boolean
    get() = this != NavigationLayout.COMPACT

/**
 * Destination shown after the splash screen. An unlocked session (or one with
 * no PIN) goes straight to onboarding or the dashboard; otherwise the local
 * sign-in screen is shown first.
 */
fun postSplashDestination(locked: Boolean, onboardingCompleted: Boolean): Route = when {
    locked -> Route.Login
    !onboardingCompleted -> Route.Onboarding
    else -> Route.Dashboard
}
