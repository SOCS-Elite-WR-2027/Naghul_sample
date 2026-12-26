package com.switchcontrol.app.input

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The router must hand a single switch press to exactly one in-app scanner,
 * even while two screens are briefly composed during a navigation transition.
 */
class SwitchInputRouterTest {

    @Test
    fun `only the most recently registered scanner is active`() {
        val first = Any()
        val second = Any()

        val unregisterFirst = SwitchInputRouter.registerInAppScanner(first)
        try {
            val unregisterSecond = SwitchInputRouter.registerInAppScanner(second)
            try {
                assertTrue(SwitchInputRouter.inAppScanActive)
                assertFalse(SwitchInputRouter.isActiveScanner(first))
                assertTrue(SwitchInputRouter.isActiveScanner(second))
            } finally {
                unregisterSecond()
            }
            assertTrue(SwitchInputRouter.isActiveScanner(first))
        } finally {
            unregisterFirst()
        }

        assertFalse(SwitchInputRouter.inAppScanActive)
    }
}
