package com.switchcontrol.app.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.switchcontrol.app.input.SwitchInputHandler
import com.switchcontrol.app.navigation.AppNavHost
import com.switchcontrol.app.ui.settings.SettingsViewModel

/**
 * Root of the Compose tree. Also captures switch key presses while the app is
 * in the foreground (the accessibility service handles them globally when
 * enabled; only one of the two ever consumes a given press).
 */
@Composable
fun SwitchControlRoot(settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val latestSettings by rememberUpdatedState(settings)
    val inputHandler = remember { SwitchInputHandler { latestSettings } }
    val focusRequester = remember { FocusRequester() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event -> inputHandler.onKeyEvent(event.nativeKeyEvent) }
    ) {
        AppNavHost(navController = navController, settingsViewModel = settingsViewModel)
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }
}
