package com.switchcontrol.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.input.SwitchInputManager
import com.switchcontrol.app.service.ScanForegroundService
import com.switchcontrol.app.service.ScanSession
import com.switchcontrol.app.utils.FeedbackManager
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

/**
 * The heart of SwitchControl's cross-app scanning.
 *
 * While enabled it:
 *  - inspects the active window and enumerates interactive elements,
 *  - draws the scanning highlight,
 *  - activates the selected element (click / long click / focus / scroll),
 *  - performs system navigation actions,
 *  - filters key events from an external USB/Bluetooth switch.
 *
 * It never tries to bypass Android's permission model: everything relies on the
 * accessibility APIs the user explicitly enables in system settings.
 */
class SwitchAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: SwitchAccessibilityService? = null
            private set

        val isConnected: Boolean
            get() = instance != null
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val latestSettings = AtomicReference(AppSettings())
    private var initialized = false
    private var settingsJob: Job? = null

    private lateinit var scanner: NodeScanner
    private lateinit var overlay: HighlightOverlay
    private lateinit var controller: ScanController
    private lateinit var feedback: FeedbackManager
    private lateinit var inputManager: SwitchInputManager

    override fun onServiceConnected() {
        super.onServiceConnected()
        if (initialized) return
        instance = this
        feedback = FeedbackManager(this)
        scanner = NodeScanner(this)
        overlay = HighlightOverlay(this)
        controller = ScanController(
            scanner = scanner,
            overlay = overlay,
            feedback = feedback,
            scope = scope,
            onScanningActiveChanged = { active ->
                if (active) ScanForegroundService.start(this) else ScanForegroundService.stop(this)
            }
        )
        inputManager = SwitchInputManager(this) { latestSettings.get() }
        inputManager.start()
        ScanSession.attach(controller, scope)
        settingsJob = scope.launch {
            ServiceLocator.settingsRepository.settings.collect { settings ->
                latestSettings.set(settings)
                controller.onSettingsChanged(settings)
            }
        }
        initialized = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!initialized) return
        event ?: return
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            AccessibilityEvent.TYPE_VIEW_SCROLLED,
            AccessibilityEvent.TYPE_VIEW_CLICKED,
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> controller.onScreenChanged()

            else -> Unit
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (!initialized) return false
        // Hardware switch presses (USB / Bluetooth keyboards) arrive here when
        // flagRequestFilterKeyEvents is enabled in the service config.
        return inputManager.onKeyEvent(event)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        cleanup()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cleanup()
        super.onDestroy()
    }

    private fun cleanup() {
        if (!initialized) return
        initialized = false
        instance = null
        ScanSession.detach()
        controller.shutdown()
        overlay.hide()
        feedback.release()
        settingsJob?.cancel()
        inputManager.stop()
        scope.cancel()
        runCatching { ScanForegroundService.stop(this) }
    }
}
