package com.switchcontrol.app.accessibility

import android.view.accessibility.AccessibilityNodeInfo
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanMode
import com.switchcontrol.app.domain.model.ScanStatus
import com.switchcontrol.app.domain.model.ScanTarget
import com.switchcontrol.app.domain.model.ScanUiState
import com.switchcontrol.app.input.SwitchCommand
import com.switchcontrol.app.input.SwitchInputRouter
import com.switchcontrol.app.utils.FeedbackManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The global scanning engine. Holds the current accessibility element list,
 * moves the highlight on a timer (automatic mode) or on switch presses (manual
 * mode), and activates the highlighted element.
 *
 * It lives inside the accessibility service while that is enabled; the UI
 * observes it through [com.switchcontrol.app.service.ScanSession]. When a
 * screen inside SwitchControl runs its own scanning, [SwitchInputRouter.inAppScanActive]
 * makes this engine stand aside so a single press is never handled twice.
 */
class ScanController(
    private val scanner: NodeScanner,
    private val overlay: HighlightOverlay,
    private val feedback: FeedbackManager,
    private val scope: CoroutineScope,
    private val onScanningActiveChanged: (Boolean) -> Unit = {}
) {

    private val _state = MutableStateFlow(ScanUiState(available = true))
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    private var targets: List<ScanTarget> = emptyList()
    private var nodes: Map<String, AccessibilityNodeInfo> = emptyMap()
    private var index = 0
    private var status = ScanStatus.IDLE
    private var settings = AppSettings()
    private var timerJob: Job? = null
    private var refreshJob: Job? = null
    private var actionInFlight = false
    private var activeNotified = false
    private val commandJob: Job = scope.launch {
        SwitchInputRouter.commands.collect { onCommand(it) }
    }

    fun onSettingsChanged(newSettings: AppSettings) {
        val intervalChanged = settings.scanIntervalMs != newSettings.scanIntervalMs
        val modeChanged = settings.scanMode != newSettings.scanMode
        settings = newSettings
        overlay.configure(newSettings)
        if (status == ScanStatus.SCANNING && (intervalChanged || modeChanged)) startTimer()
        publish()
    }

    private fun onCommand(command: SwitchCommand) {
        if (SwitchInputRouter.inAppScanActive) return
        when (status) {
            ScanStatus.IDLE -> start()
            ScanStatus.PAUSED -> resume()
            ScanStatus.SCANNING -> when (command) {
                SwitchCommand.Select -> select()
                SwitchCommand.Next -> advance(1)
                SwitchCommand.Previous -> advance(-1)
            }
        }
    }

    fun start() {
        index = 0
        reloadTargets()
        status = ScanStatus.SCANNING
        highlightCurrent()
        startTimer()
        notifyActive(true)
        publish()
    }

    fun pause() {
        if (status != ScanStatus.SCANNING) return
        timerJob?.cancel()
        timerJob = null
        status = ScanStatus.PAUSED
        publish()
    }

    fun resume() {
        if (status != ScanStatus.PAUSED) return
        status = ScanStatus.SCANNING
        highlightCurrent()
        startTimer()
        publish()
    }

    fun stop() {
        timerJob?.cancel()
        timerJob = null
        refreshJob?.cancel()
        status = ScanStatus.IDLE
        overlay.hide()
        notifyActive(false)
        publish()
    }

    fun next() {
        if (targets.isEmpty()) reloadTargets()
        advance(1)
    }

    fun previous() = advance(-1)

    fun select() {
        when (status) {
            ScanStatus.IDLE -> {
                start()
                return
            }

            ScanStatus.PAUSED -> {
                resume()
                return
            }

            ScanStatus.SCANNING -> Unit
        }
        if (actionInFlight) return
        val target = targets.getOrNull(index) ?: return
        actionInFlight = true
        val success = try {
            if (target.action.isGlobal) {
                scanner.performGlobal(target.action)
            } else {
                val node = nodes[target.id]
                node != null && scanner.perform(node, target.action)
            }
        } finally {
            actionInFlight = false
        }

        if (success) {
            feedback.confirm(settings)
        } else {
            feedback.error(settings)
            publish(message = "\"${target.label}\" can't be activated here")
        }
        // Screens usually change after an activation; re-read the tree shortly after.
        scheduleRefresh(400)
    }

    /** Called by the accessibility service when the screen content changes. */
    fun onScreenChanged() {
        if (status == ScanStatus.IDLE) return
        scheduleRefresh(250)
    }

    fun refreshNow() {
        if (status == ScanStatus.IDLE) return
        reloadTargets()
        highlightCurrent()
        publish()
    }

    fun shutdown() {
        timerJob?.cancel()
        refreshJob?.cancel()
        commandJob.cancel()
        overlay.hide()
        notifyActive(false)
        targets = emptyList()
        nodes = emptyMap()
    }

    private fun notifyActive(active: Boolean) {
        if (active == activeNotified) return
        activeNotified = active
        runCatching { onScanningActiveChanged(active) }
    }

    private fun reloadTargets() {
        val collected = runCatching { scanner.collect() }
            .getOrElse { NodeScanner.Collected(emptyList(), emptyMap()) }
        targets = collected.targets
        nodes = collected.nodes
        index = if (targets.isEmpty()) 0 else index.coerceIn(0, targets.lastIndex)
    }

    private fun advance(delta: Int) {
        if (targets.isEmpty()) {
            reloadTargets()
            if (targets.isEmpty()) return
        }
        val size = targets.size
        index = ((index + delta) % size + size) % size
        highlightCurrent()
        feedback.tick(settings)
        publish()
    }

    private fun highlightCurrent() {
        val target = targets.getOrNull(index)
        if (target == null) overlay.hide() else overlay.show(target)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = null
        if (status != ScanStatus.SCANNING || settings.scanMode != ScanMode.AUTO) return
        timerJob = scope.launch {
            while (isActive) {
                delay(settings.scanIntervalMs)
                if (status != ScanStatus.SCANNING) break
                advance(1)
            }
        }
    }

    private fun scheduleRefresh(delayMs: Long) {
        refreshJob?.cancel()
        refreshJob = scope.launch {
            delay(delayMs)
            if (status == ScanStatus.SCANNING || status == ScanStatus.PAUSED) {
                reloadTargets()
                highlightCurrent()
                publish()
            }
        }
    }

    private fun publish(message: String? = null) {
        val current = targets.getOrNull(index)
        _state.value = ScanUiState(
            available = true,
            status = status,
            mode = settings.scanMode,
            intervalMs = settings.scanIntervalMs,
            currentLabel = current?.label,
            currentAction = current?.action,
            position = if (targets.isEmpty()) 0 else index + 1,
            total = targets.size,
            targets = targets,
            message = message
        )
    }
}
