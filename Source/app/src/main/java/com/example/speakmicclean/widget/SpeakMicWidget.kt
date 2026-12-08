package com.example.speakmicclean.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.speakmicclean.MainActivity
import com.example.speakmicclean.R
import com.example.speakmicclean.cleaning.CleaningMode

/** Home-screen widget with one-tap shortcuts that open the app and start a preset cycle. */
class SpeakMicWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.speakmic_widget).apply {
                setOnClickPendingIntent(R.id.widget_water_eject, startIntent(context, CleaningMode.WATER_EJECT))
                setOnClickPendingIntent(R.id.widget_dust_clean, startIntent(context, CleaningMode.DUST_CLEAN))
                setOnClickPendingIntent(R.id.widget_deep_clean, startIntent(context, CleaningMode.DEEP_CLEAN))
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun startIntent(context: Context, mode: CleaningMode): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction(MainActivity.ACTION_START_MODE)
            .putExtra(MainActivity.EXTRA_MODE, mode.name)
        return PendingIntent.getActivity(
            context,
            mode.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
