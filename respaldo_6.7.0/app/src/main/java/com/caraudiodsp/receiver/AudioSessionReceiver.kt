package com.caraudiodsp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect
import com.caraudiodsp.audio.CarAudioEngine
import com.caraudiodsp.widget.WidgetUpdateHelper

/**
 * BroadcastReceiver to intercept Android audio sessions opened by external
 * media playback apps, allowing real-time equalization.
 */
class AudioSessionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val action = intent.action ?: return
        val sessionId = intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, -1)
        val packageName = intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME) ?: "Reproductor"

        val engine = CarAudioEngine.getInstance(context)

        when (action) {
            AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION -> {
                if (sessionId >= 0) {
                    engine.onExternalSessionOpened(sessionId, packageName)
                    WidgetUpdateHelper.notifyWidgetsUpdated(context)
                }
            }
            AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION -> {
                if (sessionId >= 0) {
                    engine.onExternalSessionClosed(sessionId)
                    WidgetUpdateHelper.notifyWidgetsUpdated(context)
                }
            }
        }
    }
}
