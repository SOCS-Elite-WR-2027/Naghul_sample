package com.switchcontrol.app.utils

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Optional spoken labels for the in-app scanner ("audio guidance"). Uses the
 * platform TextToSpeech engine; when none is installed it stays silent instead
 * of failing.
 */
class SpeechAnnouncer(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: String? = null
    private var released = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                runCatching { tts?.language = Locale.getDefault() }
                pending?.let { text ->
                    pending = null
                    speak(text)
                }
            }
        }
    }

    fun speak(
        text: String,
        interrupt: Boolean = true,
        rate: Float = 1f,
        volume: Float = 1f
    ) {
        if (released || text.isBlank()) return
        if (!ready) {
            pending = text
            return
        }
        runCatching {
            tts?.setSpeechRate(rate.coerceIn(0.5f, 2f))
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
            }
            tts?.speak(
                text,
                if (interrupt) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                params,
                "switchcontrol-${text.hashCode()}"
            )
        }
    }

    fun release() {
        released = true
        pending = null
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
    }
}
