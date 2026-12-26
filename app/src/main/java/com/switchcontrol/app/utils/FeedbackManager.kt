package com.switchcontrol.app.utils

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.switchcontrol.app.domain.model.AppSettings

/**
 * Short non-verbal feedback for switch users. Both channels respect the user's
 * sound/vibration preferences and are safe to call from the main thread.
 */
class FeedbackManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }

    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_ACCESSIBILITY, 45)
    }.getOrNull()

    private var released = false

    /** Called every time the highlight moves to another element. */
    fun tick(settings: AppSettings) {
        tone(settings, ToneGenerator.TONE_PROP_BEEP, 30)
        vibrate(settings, 10L)
    }

    /** Called when the highlighted element is activated. */
    fun confirm(settings: AppSettings) {
        tone(settings, ToneGenerator.TONE_PROP_ACK, 80)
        vibrate(settings, 35L)
    }

    /** Called when an action could not be performed. */
    fun error(settings: AppSettings) {
        tone(settings, ToneGenerator.TONE_PROP_NACK, 120)
        vibrate(settings, 60L)
    }

    private fun tone(settings: AppSettings, tone: Int, durationMs: Int) {
        if (!settings.soundFeedback || released) return
        runCatching { toneGenerator?.startTone(tone, durationMs) }
    }

    private fun vibrate(settings: AppSettings, durationMs: Long) {
        if (!settings.vibrationFeedback) return
        val vibrator = vibrator ?: return
        if (!vibrator.hasVibrator()) return
        runCatching {
            vibrator.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        }
    }

    /** Must be called when the owning component goes away. */
    fun release() {
        released = true
        toneGenerator?.release()
        toneGenerator = null
    }
}
