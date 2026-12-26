package com.switchcontrol.app.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Shared settings state and mutation entry point for every screen. */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ServiceLocator.settingsRepository

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    val settings: StateFlow<AppSettings> = repository.settings
        .onEach { _ready.value = true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { repository.update(transform) }
    }

    fun setScanInterval(intervalMs: Long) {
        val clamped = intervalMs.coerceIn(ScanDefaults.MIN_INTERVAL_MS, ScanDefaults.MAX_INTERVAL_MS)
        update { it.copy(scanIntervalMs = clamped) }
    }

    fun reset() {
        viewModelScope.launch { repository.reset() }
    }

    /** Clears only the personal profile data, keeping accessibility settings. */
    fun resetProfile() {
        update { it.copy(displayName = "", customPhrases = emptySet()) }
    }
}
