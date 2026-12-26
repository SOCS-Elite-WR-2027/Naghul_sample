package com.switchcontrol.app.data

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDirection
import com.switchcontrol.app.domain.model.ScanMode
import com.switchcontrol.app.domain.model.ScanStrategy
import com.switchcontrol.app.domain.model.SwitchSource
import com.switchcontrol.app.domain.model.ThemeMode
import com.switchcontrol.app.settings.SettingsKeys
import com.switchcontrol.app.settings.toAppSettings
import com.switchcontrol.app.settings.writeAppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure-JVM tests of the DataStore mapping. They prove that preferences survive
 * a write/read cycle and that corrupt or out-of-range values are clamped
 * instead of reaching the scanning engine.
 */
class SettingsPersistenceTest {

    @Test
    fun `missing preferences fall back to the documented defaults`() {
        assertEquals(AppSettings(), emptyPreferences().toAppSettings())
    }

    @Test
    fun `every setting round trips through preferences`() {
        val original = AppSettings(
            displayName = "Alex",
            pinSalt = "salt-value",
            pinHash = "hash-value",
            scanIntervalMs = 3_000L,
            scanMode = ScanMode.MANUAL,
            scanStrategy = ScanStrategy.ROW_COLUMN,
            scanDirection = ScanDirection.BACKWARD,
            rowColumnColumns = 3,
            groupSize = 6,
            appScanningEnabled = false,
            highlightColorArgb = 0xFFF59E0B,
            highlightThicknessDp = 6,
            soundFeedback = false,
            vibrationFeedback = false,
            audioGuidance = true,
            speechRate = 1.5f,
            speechVolume = 0.6f,
            themeMode = ThemeMode.DARK,
            fontScale = 1.25f,
            buttonScale = 1.3f,
            highContrast = true,
            reducedMotion = true,
            switchKeyCode = 66,
            switchKeyLabel = "Enter",
            switchSource = SwitchSource.USB,
            debounceMs = 800,
            onboardingCompleted = true,
            emergencyContactName = "Alex",
            emergencyContactNumber = "+15551234567",
            favoriteNumbers = setOf("+15551234567"),
            customPhrases = setOf("I need a drink.", "Please open the window."),
            favoritePhrases = setOf("Hello."),
            smartHomeUrl = "https://homeassistant.local:8123",
            smartHomeToken = "token-123",
            smartHomeDemoMode = false
        )

        val preferences = mutablePreferencesOf()
        preferences.writeAppSettings(original)

        assertEquals(original, preferences.toAppSettings())
    }

    @Test
    fun `out of range values are clamped on read`() {
        val preferences = mutablePreferencesOf(
            SettingsKeys.SCAN_INTERVAL to 99_999L,
            SettingsKeys.DEBOUNCE_MS to 1,
            SettingsKeys.ROW_COLUMN_COLUMNS to 99,
            SettingsKeys.GROUP_SIZE to 99,
            SettingsKeys.FONT_SCALE to 5f,
            SettingsKeys.BUTTON_SCALE to 5f,
            SettingsKeys.SPEECH_RATE to 9f,
            SettingsKeys.SPEECH_VOLUME to 9f,
            SettingsKeys.HIGHLIGHT_THICKNESS to 0
        )

        val settings = preferences.toAppSettings()

        assertEquals(10_000L, settings.scanIntervalMs)
        assertEquals(150, settings.debounceMs)
        assertEquals(4, settings.rowColumnColumns)
        assertEquals(8, settings.groupSize)
        assertEquals(1.6f, settings.fontScale, 0.0001f)
        assertEquals(1.4f, settings.buttonScale, 0.0001f)
        assertEquals(2f, settings.speechRate, 0.0001f)
        assertEquals(1f, settings.speechVolume, 0.0001f)
        assertEquals(1, settings.highlightThicknessDp)
    }

    @Test
    fun `oversized or blank phrases and names are cleaned`() {
        val preferences = mutablePreferencesOf(
            SettingsKeys.CUSTOM_PHRASES to setOf("  ", "  hello  ", "x".repeat(500)),
            SettingsKeys.DISPLAY_NAME to "y".repeat(500)
        )

        val settings = preferences.toAppSettings()

        assertEquals(60, settings.displayName.length)
        assertEquals(setOf("hello", "x".repeat(200)), settings.customPhrases)
    }

    @Test
    fun `unknown enum names fall back instead of crashing`() {
        val preferences = mutablePreferencesOf(
            SettingsKeys.THEME_MODE to "NEON",
            SettingsKeys.SCAN_STRATEGY to "MAGIC",
            SettingsKeys.SCAN_DIRECTION to "SIDEWAYS"
        )

        val settings = preferences.toAppSettings()

        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(ScanStrategy.SEQUENTIAL, settings.scanStrategy)
        assertEquals(ScanDirection.FORWARD, settings.scanDirection)
    }

    @Test
    fun `favourite numbers survive a write and read cycle`() {
        val preferences = mutablePreferencesOf()
        preferences.writeAppSettings(
            AppSettings(favoriteNumbers = setOf("+15551234567", "112"))
        )

        val restored = preferences.toAppSettings().favoriteNumbers

        assertEquals(2, restored.size)
        assertTrue("+15551234567" in restored)
        assertTrue("112" in restored)
    }
}
