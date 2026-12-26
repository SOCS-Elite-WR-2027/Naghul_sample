package com.switchcontrol.app.domain.model

/**
 * All user preferences of SwitchControl. Everything is stored locally with
 * DataStore in the app's private storage. The only credential kept here is the
 * optional Home Assistant token, which the user enters explicitly.
 */
data class AppSettings(
    // Profile
    val displayName: String = "",
    // Local sign-in. A salted hash, never the PIN itself. This is a
    // convenience lock for the UI, not encryption of the stored data.
    val pinSalt: String = "",
    val pinHash: String = "",

    // Scanning
    val scanIntervalMs: Long = ScanDefaults.DEFAULT_INTERVAL_MS,
    val scanMode: ScanMode = ScanMode.AUTO,
    val scanStrategy: ScanStrategy = ScanStrategy.SEQUENTIAL,
    val scanDirection: ScanDirection = ScanDirection.FORWARD,
    val rowColumnColumns: Int = 2,
    val groupSize: Int = 4,
    val appScanningEnabled: Boolean = true,

    // Highlight & feedback
    val highlightColorArgb: Long = 0xFF2563EB,
    val highlightThicknessDp: Int = 3,
    val soundFeedback: Boolean = true,
    val vibrationFeedback: Boolean = true,
    val audioGuidance: Boolean = false,
    val speechRate: Float = 1f,
    val speechVolume: Float = 1f,

    // Appearance & accessibility
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontScale: Float = 1f,
    val buttonScale: Float = 1f,
    val highContrast: Boolean = false,
    val reducedMotion: Boolean = false,

    // Switch input
    val switchKeyCode: Int = 62, // KeyEvent.KEYCODE_SPACE
    val switchKeyLabel: String = "Space",
    val switchSource: SwitchSource = SwitchSource.KEYBOARD,
    val debounceMs: Int = ScanDefaults.DEFAULT_DEBOUNCE_MS,

    // First-run
    val onboardingCompleted: Boolean = false,

    // Emergency
    val emergencyContactName: String = "",
    val emergencyContactNumber: String = "",

    // Contacts
    val favoriteNumbers: Set<String> = emptySet(),

    // Messaging
    val customPhrases: Set<String> = emptySet(),
    val favoritePhrases: Set<String> = emptySet(),

    // Smart home
    val smartHomeUrl: String = "",
    val smartHomeToken: String = "",
    val smartHomeDemoMode: Boolean = true
)
