package com.switchcontrol.app.ui.theme

import androidx.compose.runtime.compositionLocalOf

/**
 * True when the user asked for reduced motion. Animations should then snap to
 * their final value instead of playing a transition.
 */
val LocalReducedMotion = compositionLocalOf { false }

/**
 * Multiplier applied to the minimum height of buttons and scannable cards, so
 * the user can make the controls bigger without changing the whole layout.
 */
val LocalControlScale = compositionLocalOf { 1f }
