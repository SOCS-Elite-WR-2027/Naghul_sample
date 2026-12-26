package com.switchcontrol.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.repository.SettingsRepository
import com.switchcontrol.app.settings.SettingsKeys
import com.switchcontrol.app.settings.toAppSettings
import com.switchcontrol.app.settings.writeAppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "switch_control_settings"
)

/**
 * DataStore backed implementation of [SettingsRepository]. All values stay in
 * the app's private storage.
 */
class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    override val settings: Flow<AppSettings> = context.settingsDataStore.data
        .catch { throwable ->
            // A corrupt file must never crash the app: fall back to defaults.
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences -> preferences.toAppSettings() }

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        context.settingsDataStore.edit { preferences ->
            val updated = transform(preferences.toAppSettings())
            preferences.writeAppSettings(updated)
        }
    }

    override suspend fun reset() {
        context.settingsDataStore.edit { preferences ->
            val onboarding = preferences[SettingsKeys.ONBOARDING_COMPLETED] ?: false
            preferences.clear()
            preferences.writeAppSettings(AppSettings(onboardingCompleted = onboarding))
        }
    }
}
