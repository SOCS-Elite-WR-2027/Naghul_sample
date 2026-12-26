package com.switchcontrol.app.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.switchcontrol.app.domain.model.ScanStatus
import com.switchcontrol.app.input.SwitchInputRouter
import com.switchcontrol.app.service.ScanSession
import com.switchcontrol.app.utils.AccessibilityUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** State shown on the home dashboard. */
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    val scanState: StateFlow<com.switchcontrol.app.domain.model.ScanUiState> = ScanSession.state
    val lastInput = SwitchInputRouter.lastInput

    private val _serviceEnabled = MutableStateFlow(false)
    val serviceEnabled: StateFlow<Boolean> = _serviceEnabled.asStateFlow()

    /** Called whenever the screen resumes (the user may have changed a system setting). */
    fun refresh() {
        _serviceEnabled.value = AccessibilityUtils.isScanningServiceEnabled(getApplication())
    }

    fun toggleScanning() {
        when (scanState.value.status) {
            ScanStatus.SCANNING -> ScanSession.pause()
            ScanStatus.PAUSED -> ScanSession.resume()
            ScanStatus.IDLE -> ScanSession.start()
        }
    }

    fun stopScanning() {
        ScanSession.stop()
    }
}
