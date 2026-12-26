package com.switchcontrol.app.domain.model

import android.graphics.Rect

/** How the scan highlight advances. */
enum class ScanMode { AUTO, MANUAL }

/** How the scanner walks a set of options. */
enum class ScanStrategy(val label: String) {
    SEQUENTIAL("One by one"),
    ROW_COLUMN("Row then item"),
    GROUP("Group then item")
}

/** Direction the highlight travels while scanning. */
enum class ScanDirection(val label: String) {
    FORWARD("Forward"),
    BACKWARD("Backward")
}

/** Runtime state of the scanning engine. */
enum class ScanStatus { IDLE, SCANNING, PAUSED }

/** User selected theme. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Where the switch input comes from. Most external switches (USB or Bluetooth)
 * enumerate as hardware keyboards, so all of them arrive as key events; the
 * value is kept so the UI can describe the configured source honestly.
 *
 * BREATH and HEAD_TAP hardware must present itself as a keyboard/HID device or
 * through an Android-supported accessibility input. The phone cannot sense
 * breath or head taps on its own.
 */
enum class SwitchSource(val label: String, val requiresExternalHardware: Boolean = false) {
    KEYBOARD("Keyboard / built-in"),
    BLUETOOTH("Bluetooth switch"),
    USB("USB switch"),
    BREATH("Breath switch (HID)", requiresExternalHardware = true),
    HEAD_TAP("Head-tap switch (HID)", requiresExternalHardware = true),
    ON_SCREEN("On-screen controls")
}

/** Action that will be performed when the highlighted element is selected. */
enum class TargetAction {
    CLICK,
    LONG_CLICK,
    FOCUS,
    SCROLL_FORWARD,
    SCROLL_BACKWARD,
    GLOBAL_BACK,
    GLOBAL_HOME,
    GLOBAL_RECENTS,
    GLOBAL_NOTIFICATIONS;

    val isGlobal: Boolean
        get() = name.startsWith("GLOBAL_")
}

/** A single element that can be highlighted by the scanner. */
data class ScanTarget(
    val id: String,
    val label: String,
    val role: String,
    val bounds: Rect?,
    val action: TargetAction
)

/** State exposed by the scanning engine to the UI and the notification. */
data class ScanUiState(
    val available: Boolean = false,
    val status: ScanStatus = ScanStatus.IDLE,
    val mode: ScanMode = ScanMode.AUTO,
    val intervalMs: Long = 1500L,
    val currentLabel: String? = null,
    val currentAction: TargetAction? = null,
    val position: Int = 0,
    val total: Int = 0,
    val targets: List<ScanTarget> = emptyList(),
    val message: String? = null
)

/** Defaults and limits for the configurable scanning interval. */
object ScanDefaults {
    const val MIN_INTERVAL_MS: Long = 500L
    const val MAX_INTERVAL_MS: Long = 10000L
    const val INTERVAL_STEP_MS: Long = 250L
    const val DEFAULT_INTERVAL_MS: Long = 2000L
    const val LONG_PRESS_MS: Long = 700L
    const val DEFAULT_DEBOUNCE_MS: Int = 500
    const val MIN_DEBOUNCE_MS: Int = 150
    const val MAX_DEBOUNCE_MS: Int = 1500

    val INTERVAL_PRESETS_MS: List<Long> = listOf(1000L, 2000L, 3000L, 5000L)

    const val MIN_FONT_SCALE: Float = 0.85f
    const val MAX_FONT_SCALE: Float = 1.6f

    const val MIN_BUTTON_SCALE: Float = 0.85f
    const val MAX_BUTTON_SCALE: Float = 1.4f

    const val MIN_GROUP_SIZE: Int = 2
    const val MAX_GROUP_SIZE: Int = 8

    const val MIN_SPEECH_RATE: Float = 0.5f
    const val MAX_SPEECH_RATE: Float = 2f
    const val MIN_SPEECH_VOLUME: Float = 0f
    const val MAX_SPEECH_VOLUME: Float = 1f
}
