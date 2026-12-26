package com.switchcontrol.app.scanner

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanDirection
import com.switchcontrol.app.domain.model.ScanMode
import com.switchcontrol.app.domain.model.ScanStrategy
import com.switchcontrol.app.input.SwitchCommand
import com.switchcontrol.app.input.SwitchInputRouter
import com.switchcontrol.app.utils.FeedbackManager
import com.switchcontrol.app.utils.SpeechAnnouncer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect

/**
 * Observable state of the in-app scanner. It wraps a pure [ScanSequence] and
 * exposes Compose state so any screen can render the highlight.
 */
@Stable
class SwitchScannerState internal constructor() {

    private var sequence: ScanSequence = createScanSequence(ScanStrategy.SEQUENTIAL, 0, 2)
    private var strategy: ScanStrategy = ScanStrategy.SEQUENTIAL
    private var columns: Int = 2
    private var groupSize: Int = 4

    var itemCount by mutableIntStateOf(0)
        private set
    var intervalMs by mutableLongStateOf(2_000L)
        private set
    var autoMode by mutableStateOf(true)
        private set
    var direction by mutableStateOf(ScanDirection.FORWARD)
        private set
    var paused by mutableStateOf(false)
        private set
    var enabled by mutableStateOf(false)
        private set
    var highlight by mutableStateOf(ScanHighlight())
        private set

    val isRowColumn: Boolean get() = strategy == ScanStrategy.ROW_COLUMN

    fun configure(count: Int, settings: AppSettings, isEnabled: Boolean) {
        enabled = isEnabled
        intervalMs = settings.scanIntervalMs
        autoMode = settings.scanMode == ScanMode.AUTO
        direction = settings.scanDirection
        val layoutChanged = count != itemCount ||
            settings.scanStrategy != strategy ||
            settings.rowColumnColumns != columns ||
            settings.groupSize != groupSize
        if (layoutChanged) {
            strategy = settings.scanStrategy
            columns = settings.rowColumnColumns
            groupSize = settings.groupSize
            itemCount = count
            sequence = createScanSequence(strategy, count, columns, groupSize)
            highlight = sequence.highlight()
        }
    }

    fun isHighlighted(index: Int): Boolean = index in highlight.itemIndices

    fun next() {
        sequence.next()
        highlight = sequence.highlight()
    }

    fun previous() {
        sequence.previous()
        highlight = sequence.highlight()
    }

    /** Returns the index to activate, or null if this press only locked a row. */
    fun select(): Int? {
        val selected = sequence.select()
        highlight = sequence.highlight()
        return selected
    }

    fun togglePause() {
        paused = !paused
    }

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
    }

    fun reset() {
        sequence.reset()
        highlight = sequence.highlight()
        paused = false
    }
}

/**
 * Creates and drives the reusable in-app scanner for one screen.
 *
 * Responsibilities (shared by every feature screen):
 *  - advance the highlight on the configured interval,
 *  - react to the single switch through [SwitchInputRouter],
 *  - give audio/haptic feedback,
 *  - stop when the screen leaves composition,
 *  - tell the accessibility service not to handle the same press twice.
 *
 * @param itemCount number of scannable options currently on screen.
 * @param enabled whether scanning should run on this screen.
 * @param settings current user settings (interval, strategy, feedback).
 * @param labels spoken labels for audio guidance, indexed like the items.
 * @param onSelect invoked with the index the user activated.
 */
@Composable
fun rememberSwitchScanner(
    itemCount: Int,
    enabled: Boolean,
    settings: AppSettings,
    labels: List<String> = emptyList(),
    onSelect: (Int) -> Unit
): SwitchScannerState {
    val context = LocalContext.current
    val state = remember { SwitchScannerState() }
    val feedback = remember { FeedbackManager(context) }
    val announcer = remember { SpeechAnnouncer(context) }
    val activationGuard = remember { ActivationGuard() }

    val latestSettings by rememberUpdatedState(settings)
    val latestSelect by rememberUpdatedState(onSelect)
    val latestLabels by rememberUpdatedState(labels)

    LaunchedEffect(itemCount, enabled, settings) {
        state.configure(itemCount, settings, enabled)
    }

    // Automatic timer. Restarts when speed, pause state or mode changes.
    LaunchedEffect(
        state.enabled,
        state.paused,
        state.autoMode,
        state.intervalMs,
        state.itemCount,
        state.direction
    ) {
        if (!state.enabled || state.paused || !state.autoMode) return@LaunchedEffect
        while (true) {
            delay(state.intervalMs)
            // Only the screen in front advances, so a transition never runs
            // two scanning timers with audible feedback at the same time.
            if (!SwitchInputRouter.isActiveScanner(state)) continue
            if (state.direction == ScanDirection.BACKWARD) state.previous() else state.next()
            feedback.tick(latestSettings)
        }
    }

    // Single switch input.
    LaunchedEffect(state.enabled) {
        if (!state.enabled) return@LaunchedEffect
        SwitchInputRouter.commands.collect { command ->
            if (!SwitchInputRouter.isActiveScanner(state)) return@collect
            if (state.paused) {
                // Any switch press resumes a paused scan instead of selecting.
                state.resume()
                feedback.tick(latestSettings)
                return@collect
            }
            when (command) {
                SwitchCommand.Select -> {
                    // Ignore a duplicate activation inside the cooldown window
                    // completely: no second sound and no second action.
                    if (!activationGuard.allow(SystemClock.elapsedRealtime())) {
                        return@collect
                    }
                    val selected = state.select()
                    if (selected != null) {
                        feedback.confirm(latestSettings)
                        latestSelect(selected)
                    } else {
                        // Row was locked; keep scanning inside it.
                        feedback.tick(latestSettings)
                    }
                }

                SwitchCommand.Next -> {
                    state.next()
                    feedback.tick(latestSettings)
                }

                SwitchCommand.Previous -> {
                    state.previous()
                    feedback.tick(latestSettings)
                }
            }
        }
    }

    // Optional spoken description of the highlighted item. Keyed on the
    // highlight, not on the labels list: screens rebuild that list on every
    // recomposition, which used to re-trigger speech for the same item.
    LaunchedEffect(state.highlight, settings.audioGuidance) {
        if (!latestSettings.audioGuidance) return@LaunchedEffect
        val index = state.highlight.itemIndices.firstOrNull() ?: return@LaunchedEffect
        val label = latestLabels.getOrNull(index) ?: return@LaunchedEffect
        val prefix = when (state.highlight.phase) {
            ScanPhase.ROW -> "Row. "
            ScanPhase.COLUMN -> "Item. "
            ScanPhase.ITEM -> ""
        }
        announcer.speak(
            prefix + label,
            rate = latestSettings.speechRate,
            volume = latestSettings.speechVolume
        )
    }

    // One press must be handled by exactly one scanner.
    DisposableEffect(state.enabled) {
        val unregister = if (state.enabled) SwitchInputRouter.registerInAppScanner(state) else null
        onDispose { unregister?.invoke() }
    }

    DisposableEffect(Unit) {
        onDispose {
            feedback.release()
            announcer.release()
        }
    }

    return state
}
