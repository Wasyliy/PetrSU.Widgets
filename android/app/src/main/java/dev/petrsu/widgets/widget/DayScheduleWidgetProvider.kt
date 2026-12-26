package dev.petrsu.widgets.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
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

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetUpdater.updateAllFromCache(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetUpdater.ACTION_APPLY_STYLE -> WidgetUpdater.updateAllFromCache(context)
            WidgetUpdater.ACTION_REFRESH -> {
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
}
