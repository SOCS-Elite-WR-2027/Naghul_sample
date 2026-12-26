package com.switchcontrol.app.domain.repository

import com.switchcontrol.app.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

/**
 * Source of truth for the persisted settings. Implemented in the data layer
 * with DataStore Preferences.
 */
interface SettingsRepository {
    val settings: Flow<AppSettings>

    /** Atomically applies [transform] to the current settings. */
    suspend fun update(transform: (AppSettings) -> AppSettings)

    /** Restores every setting to its default value (onboarding is kept). */
    suspend fun reset()
}
