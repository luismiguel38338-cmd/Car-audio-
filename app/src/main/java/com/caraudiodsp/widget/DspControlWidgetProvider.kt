package com.caraudiodsp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.caraudiodsp.MainActivity
import com.caraudiodsp.R
import com.caraudiodsp.audio.CarAudioEngine
import com.caraudiodsp.data.LocalPreferencesStore
import com.caraudiodsp.model.AppSection
import com.caraudiodsp.model.BassMode

class DspControlWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        val store = LocalPreferencesStore(context)
        val engine = CarAudioEngine.getInstance(context)
        val eq = store.loadEqualizerSettings()
        val currentDsp = store.loadDspSettings()

        when (action) {
            ACTION_DSP_TOGGLE -> {
                val updated = currentDsp.copy(dspMasterEnabled = !currentDsp.dspMasterEnabled)
                store.saveDspSettings(updated)
                engine.applyDspSettings(updated, eq)
            }
            ACTION_BASS_CYCLE -> {
                val currentMode = store.loadBassMode()
                val nextMode = when (currentMode) {
                    BassMode.NORMAL -> BassMode.POWERFUL
                    BassMode.POWERFUL -> BassMode.EXTREME
                    BassMode.EXTREME -> BassMode.NORMAL
                }
                store.saveBassMode(nextMode)
                val updated = currentDsp.copy(
                    dspMasterEnabled = true,
                    bassBoostEnabled = true,
                    bassBoostDb = nextMode.defaultBoostDb,
                    bassBoostFreqHz = nextMode.defaultCenterHz,
                    subBassEnabled = true,
                    subBassBoostDb = nextMode.defaultSubBassDb,
                    bassPunchLevel = nextMode.defaultPunch,
                    limiterEnabled = if (nextMode.forceLimiter) true else currentDsp.limiterEnabled
                )
                store.saveDspSettings(updated)
                engine.applyDspSettings(updated, eq)
            }
            ACTION_WIDGET_REFRESH -> {
                engine.refreshOutputDeviceStatus()
            }
            else -> return
        }

        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(context, DspControlWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            updateWidgets(context, manager, ids)
        }
    }

    companion object {
        const val ACTION_DSP_TOGGLE = "com.caraudiodsp.widget.ACTION_DSP_TOGGLE"
        const val ACTION_BASS_CYCLE = "com.caraudiodsp.widget.ACTION_BASS_CYCLE"
        const val ACTION_WIDGET_REFRESH = "com.caraudiodsp.widget.ACTION_WIDGET_REFRESH"

        fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val store = LocalPreferencesStore(context)
            val engine = CarAudioEngine.getInstance(context)
            val dsp = store.loadDspSettings()
            val eq = store.loadEqualizerSettings()
            val bassMode = store.loadBassMode()
            val dspOn = dsp.dspMasterEnabled

            val titleText = if (dspOn) "PROCESADOR DSP • ACTIVO" else "PROCESADOR DSP • BYPASS"
            val statusText = "${eq.activePresetName} • Graves: ${bassMode.label}"
            val outputText = engine.outputDeviceStatus.label

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_dsp_control)
                views.setTextViewText(R.id.widget_dsp_title, titleText)
                views.setTextViewText(R.id.widget_dsp_status, statusText)
                views.setTextViewText(R.id.widget_dsp_output, outputText)
                views.setTextViewText(R.id.widget_btn_bass_cycle, bassMode.label.uppercase())
                views.setTextViewText(R.id.widget_btn_dsp_toggle, if (dspOn) "DSP ON" else "DSP OFF")

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(WidgetUpdateHelper.EXTRA_TARGET_SECTION, AppSection.DSP.route)
                }
                val openPending = PendingIntent.getActivity(
                    context,
                    500 + widgetId,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_btn_open_dsp, openPending)
                views.setOnClickPendingIntent(
                    R.id.widget_btn_bass_cycle,
                    actionPendingIntent(context, ACTION_BASS_CYCLE, 600 + widgetId)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_btn_dsp_toggle,
                    actionPendingIntent(context, ACTION_DSP_TOGGLE, 700 + widgetId)
                )

                runCatching { appWidgetManager.updateAppWidget(widgetId, views) }
            }
        }

        private fun actionPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, DspControlWidgetProvider::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
