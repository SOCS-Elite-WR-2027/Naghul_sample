package com.switchcontrol.app.service

import com.switchcontrol.app.accessibility.ScanController
import com.switchcontrol.app.domain.model.ScanUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Bridge between the accessibility-hosted scanning engine and the app UI /
 * foreground notification. When the accessibility service is not enabled the
 * session is simply unavailable and the UI explains how to enable it.
 */
object ScanSession {

    private val _state = MutableStateFlow(ScanUiState(available = false))
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    private var controller: ScanController? = null
    private var linkJob: Job? = null

    val isAvailable: Boolean
        get() = controller != null

    fun attach(controller: ScanController, scope: CoroutineScope) {
        this.controller = controller
        linkJob?.cancel()
        linkJob = scope.launch {
            controller.state.collect { state -> _state.value = state }
        }
    }

    fun detach() {
        linkJob?.cancel()
        linkJob = null
        controller = null
        _state.value = ScanUiState(available = false)
    }

    fun start() = controller?.start()
    fun pause() = controller?.pause()
    fun resume() = controller?.resume()
    fun stop() = controller?.stop()
    fun next() = controller?.next()
    fun previous() = controller?.previous()
    fun select() = controller?.select()
    fun refresh() = controller?.refreshNow()
}
