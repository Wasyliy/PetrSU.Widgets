package dev.petrsu.widgets.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import kotlin.concurrent.thread

class DayScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdater.updateAllFromCache(context)
        val pending = goAsync()
        thread {
            try {
                WidgetUpdater.refreshAllFromNetwork(context)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WidgetUpdater.ACTION_REFRESH) {
            val pending = goAsync()
            thread {
                try {
                    WidgetUpdater.refreshAllFromNetwork(context)
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
