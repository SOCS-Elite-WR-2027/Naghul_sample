package com.switchcontrol.app.ui.screens.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.media.DemoMediaPlayer
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.utils.ServiceLocator
import com.switchcontrol.app.utils.formatDuration
import kotlinx.coroutines.delay

private data class MediaAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val perform: () -> Unit
)

@Composable
fun MediaControlScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val media = remember(context) { ServiceLocator.mediaController }
    val maxVolume = remember(media) { media.maxVolume() ?: 0 }
    var volume by remember(media) { mutableIntStateOf(media.currentVolume() ?: 0) }
    var muted by remember(media) { mutableStateOf(media.isMuted() ?: false) }
    var message by remember { mutableStateOf<String?>(null) }

    val demoPlayer = remember { DemoMediaPlayer() }
    val demoState by demoPlayer.state.collectAsStateWithLifecycle()
    var demoMode by remember { mutableStateOf(false) }
    var showTracks by remember { mutableStateOf(false) }

    LaunchedEffect(demoMode, demoState.playing) {
        if (!demoMode || !demoState.playing) return@LaunchedEffect
        while (true) {
            delay(1_000)
            demoPlayer.tick(1_000)
        }
    }

    val actions = listOf(
        MediaAction(
            title = if (demoMode && demoState.playing) "Pause" else "Play / Pause",
            subtitle = if (demoMode) "Demo player" else "Active media app",
            icon = if (demoMode && demoState.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
        ) { if (demoMode) demoPlayer.togglePlay() else media.playPause() },
        MediaAction(
            title = "Next track",
            subtitle = if (demoMode) "Demo playlist" else "Active media app",
            icon = Icons.Rounded.SkipNext
        ) { if (demoMode) demoPlayer.next() else media.next() },
        MediaAction(
            title = "Previous track",
            subtitle = if (demoMode) "Demo playlist" else "Active media app",
            icon = Icons.Rounded.SkipPrevious
        ) { if (demoMode) demoPlayer.previous() else media.previous() },
        MediaAction("Volume up", "Media volume", Icons.Rounded.VolumeUp) {
            volume = media.volumeUp() ?: volume
            message = "Media volume: $volume of $maxVolume"
        },
        MediaAction("Volume down", "Media volume", Icons.Rounded.VolumeDown) {
            volume = media.volumeDown() ?: volume
            message = "Media volume: $volume of $maxVolume"
        },
        MediaAction(
            title = if (muted) "Unmute" else "Mute",
            subtitle = "Media volume",
            icon = if (muted) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff
        ) {
            muted = media.setMuted(!muted) ?: muted
            message = if (muted) "Media muted." else "Media unmuted."
        },
        MediaAction(
            title = if (demoMode) "Demo playback: on" else "Demo playback: off",
            subtitle = "Use the local demo player",
            icon = Icons.Rounded.MusicNote
        ) { demoMode = !demoMode },
        MediaAction(
            title = "Choose demo track",
            subtitle = demoState.track?.title ?: "No track",
            icon = Icons.Rounded.QueueMusic
        ) { showTracks = true }
    )

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = settings.appScanningEnabled && !showTracks,
        settings = settings,
        labels = actions.map { it.title },
        onSelect = { index -> actions.getOrNull(index)?.perform?.invoke() }
    )

    ScreenScaffold(title = "Media control", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "Volume", icon = Icons.Rounded.VolumeUp) {
                    LinearProgressIndicator(
                        progress = { if (maxVolume == 0) 0f else volume.toFloat() / maxVolume },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (muted) "$volume of $maxVolume · muted" else "$volume of $maxVolume",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (demoMode) {
                item {
                    SectionCard(
                        title = "Demo player",
                        subtitle = "Simulated playback - no audio is produced",
                        icon = Icons.Rounded.MusicNote
                    ) {
                        Text(
                            text = demoState.track?.title ?: "No track",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = demoState.track?.artist.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { demoState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${formatDuration(demoState.positionMs)} / " +
                                formatDuration(demoState.track?.durationMs ?: 0L) +
                                if (demoState.playing) " · playing" else " · paused",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { ScanStatusBar(scanner = scanner, labels = actions.map { it.title }) }

            itemsIndexed(actions) { index, action ->
                AccessibleCard(
                    index = index,
                    scanner = scanner,
                    title = action.title,
                    subtitle = action.subtitle,
                    icon = action.icon,
                    onClick = action.perform
                )
            }

            if (message != null) {
                item {
                    SectionCard {
                        Text(message!!, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Text(
                    "Play, pause and track controls are sent as standard media keys to whichever app owns the active media session. If nothing is playing, Android ignores them. The demo player simulates playback locally and is clearly labelled. Volume and mute are adjusted directly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showTracks) {
        SwitchActionDialog(
            title = "Choose demo track",
            message = "Simulated playlist - no audio is played.",
            options = demoState.tracks.map { it.title } + "Cancel",
            settings = settings,
            onDismiss = { showTracks = false },
            onSelect = { index ->
                showTracks = false
                demoPlayer.select(index)
            }
        )
    }
}
