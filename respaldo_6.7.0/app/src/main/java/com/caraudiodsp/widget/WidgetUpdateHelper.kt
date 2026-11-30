package com.caraudiodsp.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object WidgetUpdateHelper {
    const val EXTRA_TARGET_SECTION = "extra_target_section"

    fun notifyWidgetsUpdated(context: Context) {
        val appContext = context.applicationContext
        val manager = runCatching { AppWidgetManager.getInstance(appContext) }.getOrNull() ?: return

        val musicComponent = ComponentName(appContext, MusicControlWidgetProvider::class.java)
        val musicIds = runCatching { manager.getAppWidgetIds(musicComponent) }.getOrNull() ?: IntArray(0)
        if (musicIds.isNotEmpty()) {
            MusicControlWidgetProvider.updateWidgets(appContext, manager, musicIds)
        }

        val dspComponent = ComponentName(appContext, DspControlWidgetProvider::class.java)
        val dspIds = runCatching { manager.getAppWidgetIds(dspComponent) }.getOrNull() ?: IntArray(0)
        if (dspIds.isNotEmpty()) {
            DspControlWidgetProvider.updateWidgets(appContext, manager, dspIds)
        }
    }
}
