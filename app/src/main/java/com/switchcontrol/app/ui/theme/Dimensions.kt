package com.switchcontrol.app.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Shared spacing scale on a 4 dp grid. Screens and components should use these
 * values instead of ad-hoc numbers so padding stays consistent everywhere and
 * grows predictably with the accessibility-first layout.
 */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 40.dp

    /** Horizontal page gutter used by full screens. */
    val screenGutter = xl

    /** Gap between stacked cards / sections. */
    val sectionGap = lg
}

/**
 * Corner radii. Large, soft shapes are part of the product's calm look and also
 * make the touch targets easier to recognise.
 */
object Radius {
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val dialog = 28.dp
    val pill = 50.dp
}

/**
 * Elevation tokens. The interface deliberately stays flat (0 dp) so the
 * highlight border, not a shadow, is what draws attention. Higher values are
 * reserved for transient surfaces such as dialogs.
 */
object Elevation {
    val none = 0.dp
    val low = 1.dp
    val medium = 2.dp
    val dialog = 6.dp
}

/** Sizes that encode the accessibility minimums. */
object Sizes {
    /** Smallest tappable area recommended by Material / WCAG. */
    val minTouchTarget = 48.dp

    /** Minimum height of a primary action. */
    val minAction = 64.dp

    /** Minimum height of a scannable card. */
    val minCard = 88.dp

    /** Thickness of the scan highlight border. */
    val highlightBorder = 4.dp
}

/**
 * Motion tokens. Animations are intentionally short and few: the app must never
 * feel busy or distracting for a user operating it with one switch.
 */
object Motion {
    const val shortMs = 120
    const val mediumMs = 200
}
