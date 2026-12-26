package com.switchcontrol.app.media

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** One item of the local demo playlist. */
data class DemoTrack(
    val title: String,
    val artist: String,
    val durationMs: Long
)

data class DemoPlaybackState(
    val tracks: List<DemoTrack> = defaultDemoTracks,
    val trackIndex: Int = 0,
    val playing: Boolean = false,
    val positionMs: Long = 0L
) {
    val track: DemoTrack? get() = tracks.getOrNull(trackIndex)

    val progress: Float
        get() {
            val duration = track?.durationMs ?: return 0f
            if (duration <= 0) return 0f
            return (positionMs.toFloat() / duration).coerceIn(0f, 1f)
        }
}

val defaultDemoTracks: List<DemoTrack> = listOf(
    DemoTrack("Morning Light", "Demo artist", 180_000),
    DemoTrack("Quiet Path", "Demo artist", 210_000),
    DemoTrack("Evening Song", "Demo artist", 165_000)
)

/**
 * Local playback simulation used when no real media source is available.
 * It never produces audio - the UI labels it as a demo - it only exercises the
 * same play/pause/next/previous/progress controls as a real player.
 */
class DemoMediaPlayer(tracks: List<DemoTrack> = defaultDemoTracks) {

    private val _state = MutableStateFlow(DemoPlaybackState(tracks = tracks))
    val state: StateFlow<DemoPlaybackState> = _state.asStateFlow()

    fun togglePlay() = _state.update { it.copy(playing = !it.playing) }

    fun next() = _state.update { current ->
        if (current.tracks.isEmpty()) current
        else current.moveTo((current.trackIndex + 1) % current.tracks.size)
    }

    fun previous() = _state.update { current ->
        if (current.tracks.isEmpty()) current
        else current.moveTo(
            (current.trackIndex - 1 + current.tracks.size) % current.tracks.size
        )
    }

    fun select(index: Int) = _state.update { current ->
        if (index in current.tracks.indices) current.moveTo(index) else current
    }

    fun seekTo(positionMs: Long) = _state.update { current ->
        current.copy(
            positionMs = positionMs.coerceIn(0, current.track?.durationMs ?: 0)
        )
    }

    /** Advances the simulated position; the UI calls this once per second. */
    fun tick(elapsedMs: Long) = _state.update { current ->
        if (!current.playing) return@update current
        val duration = current.track?.durationMs ?: return@update current
        val nextPosition = current.positionMs + elapsedMs
        if (nextPosition >= duration && current.tracks.size > 1) {
            current.copy(
                trackIndex = (current.trackIndex + 1) % current.tracks.size,
                positionMs = 0
            )
        } else {
            current.copy(positionMs = nextPosition.coerceAtMost(duration))
        }
    }

    private fun DemoPlaybackState.moveTo(index: Int) =
        copy(trackIndex = index, positionMs = 0)
}
