package com.switchcontrol.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the width-class decision that drives responsive navigation, so the
 * phone / tablet / desktop layouts are covered without a device.
 */
class NavigationLayoutTest {

    @Test
    fun `phone widths stay compact`() {
        assertEquals(NavigationLayout.COMPACT, navigationLayoutForWidth(320f))
        assertEquals(NavigationLayout.COMPACT, navigationLayoutForWidth(360f))
        assertEquals(NavigationLayout.COMPACT, navigationLayoutForWidth(599f))
    }

    @Test
    fun `tablet widths use the medium layout`() {
        assertEquals(NavigationLayout.MEDIUM, navigationLayoutForWidth(600f))
        assertEquals(NavigationLayout.MEDIUM, navigationLayoutForWidth(720f))
        assertEquals(NavigationLayout.MEDIUM, navigationLayoutForWidth(839f))
    }

    @Test
    fun `desktop and large tablet widths expand`() {
        assertEquals(NavigationLayout.EXPANDED, navigationLayoutForWidth(840f))
        assertEquals(NavigationLayout.EXPANDED, navigationLayoutForWidth(1024f))
        assertEquals(NavigationLayout.EXPANDED, navigationLayoutForWidth(1280f))
    }

    @Test
    fun `side rail is only used above the compact breakpoint`() {
        assertFalse(NavigationLayout.COMPACT.usesSideRail)
        assertTrue(NavigationLayout.MEDIUM.usesSideRail)
        assertTrue(NavigationLayout.EXPANDED.usesSideRail)
    }
}
