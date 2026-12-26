package com.switchcontrol.app.settings

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.messages.PhraseBank
import com.switchcontrol.app.messages.TextLimits
import com.switchcontrol.app.domain.model.ScanMode
import com.switchcontrol.app.domain.model.ScanStrategy
import com.switchcontrol.app.domain.model.SwitchSource
import com.switchcontrol.app.domain.model.ThemeMode

/**
 * Keys and pure mapping between [AppSettings] and DataStore preferences.
 * The mapping functions are intentionally free of Android dependencies so they
 * can be unit tested on the JVM.
 */
object SettingsKeys {
    val DISPLAY_NAME = stringPreferencesKey("display_name")
    val PIN_SALT = stringPreferencesKey("pin_salt")
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val SCAN_INTERVAL = longPreferencesKey("scan_interval_ms")
    val SCAN_MODE = stringPreferencesKey("scan_mode")
    val SCAN_STRATEGY = stringPreferencesKey("scan_strategy")
    val SCAN_DIRECTION = stringPreferencesKey("scan_direction")
    val ROW_COLUMN_COLUMNS = intPreferencesKey("row_column_columns")
    val GROUP_SIZE = intPreferencesKey("group_size")
    val APP_SCANNING_ENABLED = booleanPreferencesKey("app_scanning_enabled")
    val HIGHLIGHT_COLOR = longPreferencesKey("highlight_color")
    val HIGHLIGHT_THICKNESS = intPreferencesKey("highlight_thickness")
    val SOUND_FEEDBACK = booleanPreferencesKey("sound_feedback")
    val VIBRATION_FEEDBACK = booleanPreferencesKey("vibration_feedback")
    val AUDIO_GUIDANCE = booleanPreferencesKey("audio_guidance")
    val SPEECH_RATE = floatPreferencesKey("speech_rate")
    val SPEECH_VOLUME = floatPreferencesKey("speech_volume")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val FONT_SCALE = floatPreferencesKey("font_scale")
    val BUTTON_SCALE = floatPreferencesKey("button_scale")
    val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
    val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    val SWITCH_KEY_CODE = intPreferencesKey("switch_key_code")
    val SWITCH_KEY_LABEL = stringPreferencesKey("switch_key_label")
    val SWITCH_SOURCE = stringPreferencesKey("switch_source")
    val DEBOUNCE_MS = intPreferencesKey("debounce_ms")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val EMERGENCY_CONTACT_NAME = stringPreferencesKey("emergency_contact_name")
    val EMERGENCY_CONTACT_NUMBER = stringPreferencesKey("emergency_contact_number")
    val FAVORITE_NUMBERS = stringSetPreferencesKey("favorite_numbers")
    val CUSTOM_PHRASES = stringSetPreferencesKey("custom_phrases")
    val FAVORITE_PHRASES = stringSetPreferencesKey("favorite_phrases")
    val SMART_HOME_URL = stringPreferencesKey("smart_home_url")
    val SMART_HOME_TOKEN = stringPreferencesKey("smart_home_token")
    val SMART_HOME_DEMO = booleanPreferencesKey("smart_home_demo")
}

private inline fun <reified T : Enum<T>> Preferences.enumOrDefault(
    key: Preferences.Key<String>,
    default: T
): T = this[key]?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: default

/** Maps persisted preferences onto the typed settings model, clamping bad values. */
fun Preferences.toAppSettings(): AppSettings {
    val defaults = AppSettings()
    return AppSettings(
        displayName = (this[SettingsKeys.DISPLAY_NAME] ?: defaults.displayName)
            .trim()
            .take(TextLimits.MAX_DISPLAY_NAME),
        pinSalt = this[SettingsKeys.PIN_SALT] ?: defaults.pinSalt,
        pinHash = this[SettingsKeys.PIN_HASH] ?: defaults.pinHash,
        scanIntervalMs = (this[SettingsKeys.SCAN_INTERVAL] ?: defaults.scanIntervalMs)
            .coerceIn(ScanDefaults.MIN_INTERVAL_MS, ScanDefaults.MAX_INTERVAL_MS),
        scanMode = enumOrDefault(SettingsKeys.SCAN_MODE, defaults.scanMode),
        scanStrategy = enumOrDefault(SettingsKeys.SCAN_STRATEGY, defaults.scanStrategy),
        scanDirection = enumOrDefault(SettingsKeys.SCAN_DIRECTION, defaults.scanDirection),
        rowColumnColumns = (this[SettingsKeys.ROW_COLUMN_COLUMNS] ?: defaults.rowColumnColumns)
            .coerceIn(1, 4),
        groupSize = (this[SettingsKeys.GROUP_SIZE] ?: defaults.groupSize)
            .coerceIn(ScanDefaults.MIN_GROUP_SIZE, ScanDefaults.MAX_GROUP_SIZE),
        appScanningEnabled = this[SettingsKeys.APP_SCANNING_ENABLED] ?: defaults.appScanningEnabled,
        highlightColorArgb = this[SettingsKeys.HIGHLIGHT_COLOR] ?: defaults.highlightColorArgb,
        highlightThicknessDp = (this[SettingsKeys.HIGHLIGHT_THICKNESS] ?: defaults.highlightThicknessDp)
            .coerceIn(1, 8),
        soundFeedback = this[SettingsKeys.SOUND_FEEDBACK] ?: defaults.soundFeedback,
        vibrationFeedback = this[SettingsKeys.VIBRATION_FEEDBACK] ?: defaults.vibrationFeedback,
        audioGuidance = this[SettingsKeys.AUDIO_GUIDANCE] ?: defaults.audioGuidance,
        speechRate = (this[SettingsKeys.SPEECH_RATE] ?: defaults.speechRate)
            .coerceIn(ScanDefaults.MIN_SPEECH_RATE, ScanDefaults.MAX_SPEECH_RATE),
        speechVolume = (this[SettingsKeys.SPEECH_VOLUME] ?: defaults.speechVolume)
            .coerceIn(ScanDefaults.MIN_SPEECH_VOLUME, ScanDefaults.MAX_SPEECH_VOLUME),
        themeMode = enumOrDefault(SettingsKeys.THEME_MODE, defaults.themeMode),
        fontScale = (this[SettingsKeys.FONT_SCALE] ?: defaults.fontScale)
            .coerceIn(ScanDefaults.MIN_FONT_SCALE, ScanDefaults.MAX_FONT_SCALE),
        buttonScale = (this[SettingsKeys.BUTTON_SCALE] ?: defaults.buttonScale)
            .coerceIn(ScanDefaults.MIN_BUTTON_SCALE, ScanDefaults.MAX_BUTTON_SCALE),
        highContrast = this[SettingsKeys.HIGH_CONTRAST] ?: defaults.highContrast,
        reducedMotion = this[SettingsKeys.REDUCED_MOTION] ?: defaults.reducedMotion,
        switchKeyCode = this[SettingsKeys.SWITCH_KEY_CODE] ?: defaults.switchKeyCode,
        switchKeyLabel = this[SettingsKeys.SWITCH_KEY_LABEL] ?: defaults.switchKeyLabel,
        switchSource = enumOrDefault(SettingsKeys.SWITCH_SOURCE, defaults.switchSource),
        debounceMs = (this[SettingsKeys.DEBOUNCE_MS] ?: defaults.debounceMs)
            .coerceIn(ScanDefaults.MIN_DEBOUNCE_MS, ScanDefaults.MAX_DEBOUNCE_MS),
        onboardingCompleted = this[SettingsKeys.ONBOARDING_COMPLETED] ?: defaults.onboardingCompleted,
        emergencyContactName = this[SettingsKeys.EMERGENCY_CONTACT_NAME] ?: defaults.emergencyContactName,
        emergencyContactNumber = this[SettingsKeys.EMERGENCY_CONTACT_NUMBER] ?: defaults.emergencyContactNumber,
        favoriteNumbers = this[SettingsKeys.FAVORITE_NUMBERS] ?: defaults.favoriteNumbers,
        customPhrases = PhraseBank.sanitize(
            this[SettingsKeys.CUSTOM_PHRASES] ?: defaults.customPhrases
        ).toSet(),
        favoritePhrases = this[SettingsKeys.FAVORITE_PHRASES] ?: defaults.favoritePhrases,
        smartHomeUrl = this[SettingsKeys.SMART_HOME_URL] ?: defaults.smartHomeUrl,
        smartHomeToken = this[SettingsKeys.SMART_HOME_TOKEN] ?: defaults.smartHomeToken,
        smartHomeDemoMode = this[SettingsKeys.SMART_HOME_DEMO] ?: defaults.smartHomeDemoMode
    )
}

/** Writes the complete settings model into [this] preferences map. */
fun MutablePreferences.writeAppSettings(settings: AppSettings) {
    this[SettingsKeys.DISPLAY_NAME] = settings.displayName.trim().take(TextLimits.MAX_DISPLAY_NAME)
    this[SettingsKeys.PIN_SALT] = settings.pinSalt
    this[SettingsKeys.PIN_HASH] = settings.pinHash
    this[SettingsKeys.SCAN_INTERVAL] = settings.scanIntervalMs
    this[SettingsKeys.SCAN_MODE] = settings.scanMode.name
    this[SettingsKeys.SCAN_STRATEGY] = settings.scanStrategy.name
    this[SettingsKeys.SCAN_DIRECTION] = settings.scanDirection.name
    this[SettingsKeys.ROW_COLUMN_COLUMNS] = settings.rowColumnColumns
    this[SettingsKeys.GROUP_SIZE] = settings.groupSize
    this[SettingsKeys.APP_SCANNING_ENABLED] = settings.appScanningEnabled
    this[SettingsKeys.HIGHLIGHT_COLOR] = settings.highlightColorArgb
    this[SettingsKeys.HIGHLIGHT_THICKNESS] = settings.highlightThicknessDp
    this[SettingsKeys.SOUND_FEEDBACK] = settings.soundFeedback
    this[SettingsKeys.VIBRATION_FEEDBACK] = settings.vibrationFeedback
    this[SettingsKeys.AUDIO_GUIDANCE] = settings.audioGuidance
    this[SettingsKeys.SPEECH_RATE] = settings.speechRate
    this[SettingsKeys.SPEECH_VOLUME] = settings.speechVolume
    this[SettingsKeys.THEME_MODE] = settings.themeMode.name
    this[SettingsKeys.FONT_SCALE] = settings.fontScale
    this[SettingsKeys.BUTTON_SCALE] = settings.buttonScale
    this[SettingsKeys.HIGH_CONTRAST] = settings.highContrast
    this[SettingsKeys.REDUCED_MOTION] = settings.reducedMotion
    this[SettingsKeys.SWITCH_KEY_CODE] = settings.switchKeyCode
    this[SettingsKeys.SWITCH_KEY_LABEL] = settings.switchKeyLabel
    this[SettingsKeys.SWITCH_SOURCE] = settings.switchSource.name
    this[SettingsKeys.DEBOUNCE_MS] = settings.debounceMs
    this[SettingsKeys.ONBOARDING_COMPLETED] = settings.onboardingCompleted
    this[SettingsKeys.EMERGENCY_CONTACT_NAME] = settings.emergencyContactName
    this[SettingsKeys.EMERGENCY_CONTACT_NUMBER] = settings.emergencyContactNumber
    this[SettingsKeys.FAVORITE_NUMBERS] = settings.favoriteNumbers
    this[SettingsKeys.CUSTOM_PHRASES] = PhraseBank.sanitize(settings.customPhrases).toSet()
    this[SettingsKeys.FAVORITE_PHRASES] = settings.favoritePhrases
    this[SettingsKeys.SMART_HOME_URL] = settings.smartHomeUrl
    this[SettingsKeys.SMART_HOME_TOKEN] = settings.smartHomeToken
    this[SettingsKeys.SMART_HOME_DEMO] = settings.smartHomeDemoMode
}
