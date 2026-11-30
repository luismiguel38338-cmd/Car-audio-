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
import com.caraudiodsp.model.AppSection

class MusicControlWidgetProvider : AppWidgetProvider() {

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
        val engine = CarAudioEngine.getInstance(context)
        when (action) {
            ACTION_MEDIA_PLAY_PAUSE -> engine.dispatchMediaPlayPause()
            ACTION_MEDIA_PREVIOUS -> engine.dispatchMediaPrevious()
            ACTION_MEDIA_NEXT -> engine.dispatchMediaNext()
            ACTION_WIDGET_REFRESH -> engine.refreshActivePlaybackSession()
            else -> return
        }
        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(context, MusicControlWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            updateWidgets(context, manager, ids)
        }
    }

    companion object {
        const val ACTION_MEDIA_PLAY_PAUSE = "com.caraudiodsp.widget.ACTION_MEDIA_PLAY_PAUSE"
        const val ACTION_MEDIA_PREVIOUS = "com.caraudiodsp.widget.ACTION_MEDIA_PREVIOUS"
        const val ACTION_MEDIA_NEXT = "com.caraudiodsp.widget.ACTION_MEDIA_NEXT"
        const val ACTION_WIDGET_REFRESH = "com.caraudiodsp.widget.ACTION_WIDGET_REFRESH"

        fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val engine = CarAudioEngine.getInstance(context)
            engine.refreshActivePlaybackSession()
            val session = engine.externalSessionState
            val playing = session.isPlaying
            val statusText = if (playing) {
                "Reproduciendo • ${session.sourceDisplayName}"
            } else {
                "En reposo • Sistema multimedia"
            }
            val substatusText = "${engine.outputDeviceStatus.label} • AudioFX listo"

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_music_control)
                views.setTextViewText(R.id.widget_music_status, statusText)
                views.setTextViewText(R.id.widget_music_substatus, substatusText)
                views.setImageViewResource(
                    R.id.widget_btn_play_pause,
                    if (playing) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
                )

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(WidgetUpdateHelper.EXTRA_TARGET_SECTION, AppSection.PLAYER.route)
                }
                val openPending = PendingIntent.getActivity(
                    context,
                    100 + widgetId,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_btn_open_app, openPending)

                views.setOnClickPendingIntent(
                    R.id.widget_btn_prev,
                    actionPendingIntent(context, ACTION_MEDIA_PREVIOUS, 200 + widgetId)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_btn_play_pause,
                    actionPendingIntent(context, ACTION_MEDIA_PLAY_PAUSE, 300 + widgetId)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_btn_next,
                    actionPendingIntent(context, ACTION_MEDIA_NEXT, 400 + widgetId)
                )

                runCatching { appWidgetManager.updateAppWidget(widgetId, views) }
            }
        }

        private fun actionPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MusicControlWidgetProvider::class.java).apply {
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
