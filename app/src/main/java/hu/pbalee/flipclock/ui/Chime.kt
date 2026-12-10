package hu.pbalee.flipclock.ui

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Retro digitális karóra-szerű csippanás kerek órakor. */
object Chime {
    suspend fun play(double: Boolean) = withContext(Dispatchers.Default) {
        try {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
            try {
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 140)
                delay(260)
                if (double) {
                    tone.startTone(ToneGenerator.TONE_PROP_BEEP, 140)
                    delay(260)
                }
            } finally {
                tone.release()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: RuntimeException) {
            // Egyes eszközökön a ToneGenerator nem hozható létre – ilyenkor csendben kihagyjuk.
        }
    }
}
