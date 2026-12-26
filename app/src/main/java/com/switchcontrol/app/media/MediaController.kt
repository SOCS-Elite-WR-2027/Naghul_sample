package com.switchcontrol.app.media

import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent

/**
 * Media controls for the single switch.
 *
 * Play/Pause/Next/Previous are dispatched as standard media key events, which
 * Android routes to whichever app owns the active media session. If no app is
 * playing, nothing happens - the UI says so rather than pretending.
 * Volume uses [AudioManager] directly.
 */
class MediaController(context: Context) {

    private val audioManager: AudioManager? =
        context.applicationContext.getSystemService(AudioManager::class.java)

    fun playPause() = dispatchKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun play() = dispatchKey(KeyEvent.KEYCODE_MEDIA_PLAY)
    fun pause() = dispatchKey(KeyEvent.KEYCODE_MEDIA_PAUSE)
    fun next() = dispatchKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    fun previous() = dispatchKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)

    fun volumeUp(): Int? = adjustVolume(AudioManager.ADJUST_RAISE)
    fun volumeDown(): Int? = adjustVolume(AudioManager.ADJUST_LOWER)

    fun isMuted(): Boolean? = runCatching {
        audioManager?.isStreamMute(AudioManager.STREAM_MUSIC)
    }.getOrNull()

    /** Mutes or unmutes media and returns the resulting state. */
    fun setMuted(muted: Boolean): Boolean? = runCatching {
        val manager = audioManager ?: return null
        manager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (muted) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE,
            AudioManager.FLAG_SHOW_UI
        )
        manager.isStreamMute(AudioManager.STREAM_MUSIC)
    }.getOrNull()

    fun currentVolume(): Int? = runCatching {
        audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC)
    }.getOrNull()

    fun maxVolume(): Int? = runCatching {
        audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    }.getOrNull()

    private fun adjustVolume(direction: Int): Int? = runCatching {
        val manager = audioManager ?: return null
        manager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            direction,
            AudioManager.FLAG_SHOW_UI
        )
        manager.getStreamVolume(AudioManager.STREAM_MUSIC)
    }.getOrNull()

    private fun dispatchKey(keyCode: Int) {
        val manager = audioManager ?: return
        runCatching {
            manager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            manager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }
}
