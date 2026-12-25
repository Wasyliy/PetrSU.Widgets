package dev.petrsu.widgets.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import dev.petrsu.widgets.MainActivity
import dev.petrsu.widgets.R
import dev.petrsu.widgets.data.*

object WidgetUpdater {
    const val ACTION_REFRESH = "dev.petrsu.widgets.ACTION_REFRESH"

    fun updateAllFromCache(context: Context) {
        val group = PetrsuRepository.getSelectedGroup(context)
        val bundle = PetrsuRepository.getCachedBundle(context, group)
        renderAll(context, group, bundle)
    }

    fun refreshAllFromNetwork(context: Context) {
        val group = PetrsuRepository.getSelectedGroup(context)
        val bundle = runCatching { PetrsuRepository.fetchBundle(context, group) }
            .getOrElse { PetrsuRepository.getCachedBundle(context, group) }
        renderAll(context, group, bundle)
    }

    private fun renderAll(context: Context, group: String, bundle: ScheduleBundle?) {
        val mgr = AppWidgetManager.getInstance(context)
        val cfg = PetrsuRepository.getWidgetConfig(context)
        val subgroups = PetrsuRepository.getSubjectSubgroups(context)

        val nextIds = mgr.getAppWidgetIds(ComponentName(context, NextLessonWidgetProvider::class.java))
        for (id in nextIds) {
            mgr.updateAppWidget(id, buildNextLessonViews(context, group, bundle, cfg, subgroups))
        }

        val dayIds = mgr.getAppWidgetIds(ComponentName(context, DayScheduleWidgetProvider::class.java))
        for (id in dayIds) {
            mgr.updateAppWidget(id, buildDayScheduleViews(context, group, bundle, cfg, subgroups))
        }
    }

    private fun themeBgRes(theme: String): Int = when (theme) {
        "graphite" -> R.drawable.widget_bg_dark
        "emerald" -> R.drawable.widget_bg_emerald
        "plum" -> R.drawable.widget_bg_plum
        "light" -> R.drawable.widget_bg_light
        else -> R.drawable.widget_bg_cobalt
    }

    private fun buildNextLessonViews(
        context: Context,
        group: String,
        bundle: ScheduleBundle?,
        cfg: WidgetConfig,
        subgroups: Map<String, String>,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_next_lesson)
        views.setInt(R.id.widget_root, "setBackgroundResource", themeBgRes(cfg.theme))
        views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
        views.setOnClickPendingIntent(R.id.w_delta, refreshIntent(context, NextLessonWidgetProvider::class.java))

        val isLight = cfg.theme == "light"
        val fgPrimary = if (isLight) Color.parseColor("#141720") else Color.WHITE
        val fgMuted = if (isLight) Color.parseColor("#555D6E") else Color.parseColor("#C8D6F7")
        val noteColor = if (isLight) Color.parseColor("#9A5B00") else Color.parseColor("#FFE09E")
        val gravity = if (cfg.alignCenter) Gravity.CENTER_HORIZONTAL else Gravity.START

        views.setTextColor(R.id.w_status, fgMuted)
        views.setTextColor(R.id.w_delta, fgPrimary)
        views.setTextColor(R.id.w_title, fgPrimary)
        views.setTextColor(R.id.w_meta, fgMuted)
        views.setTextColor(R.id.w_room, fgPrimary)
        views.setTextColor(R.id.w_note, noteColor)
        views.setInt(R.id.w_title, "setGravity", gravity)
        views.setInt(R.id.w_meta, "setGravity", gravity)
        views.setInt(R.id.w_note, "setGravity", gravity)

        if (bundle == null) {
            views.setTextViewText(R.id.w_status, "ПетрГУ · гр. $group")
            views.setTextViewText(R.id.w_delta, "Обновить ↻")
            views.setTextViewText(R.id.w_title, "Нажмите, чтобы загрузить пары")
            views.setTextViewText(R.id.w_meta, "Нет сохранённых данных")
            views.setTextViewText(R.id.w_room, "—")
            views.setTextViewText(R.id.w_time, "—")
            views.setViewVisibility(R.id.w_note, View.GONE)
            return views
        }

        val state = PetrsuRepository.findCurrentOrNext(bundle, subgroups)
        if (state == null) {
            views.setTextViewText(R.id.w_status, "ПетрГУ · гр. $group")
            views.setTextViewText(R.id.w_delta, "↻")
            views.setTextViewText(R.id.w_title, "Ближайших пар нет")
            views.setTextViewText(R.id.w_meta, if (cfg.showWeek) weekRu(bundle.week) else "Свободное время")
            views.setTextViewText(R.id.w_room, "Отдых")
            views.setTextViewText(R.id.w_time, weekRu(bundle.week))
            views.setViewVisibility(R.id.w_note, View.GONE)
            return views
        }

        val l = state.lesson
        val statusPrefix = when {
            state.isNow -> "Сейчас"
            state.dayOffset == 0 -> "Ближайшая"
            state.dayOffset == 1 -> "Завтра"
            else -> l.date
        }
        val statusText = if (cfg.showWeek) "$statusPrefix · гр. $group · ${weekRu(bundle.week)}" else "$statusPrefix · гр. $group"
        views.setTextViewText(R.id.w_status, statusText)
        views.setTextViewText(R.id.w_delta, formatDeltaRu(state.leftMinutes, state.isNow) + " ↻")
        views.setTextViewText(R.id.w_title, l.title)

        val metaParts = mutableListOf<String>()
        if (cfg.showType && l.type.isNotBlank()) metaParts.add(l.type)
        if (cfg.showLecturer && l.lecturer.isNotBlank()) metaParts.add(l.lecturer)
        if (metaParts.isEmpty() || cfg.compact) {
            views.setViewVisibility(R.id.w_meta, View.GONE)
        } else {
            views.setViewVisibility(R.id.w_meta, View.VISIBLE)
            views.setTextViewText(R.id.w_meta, metaParts.joinToString(" · "))
        }

        views.setViewVisibility(R.id.w_room, if (cfg.showRoom) View.VISIBLE else View.GONE)
        views.setTextViewText(R.id.w_room, l.classroom.ifBlank { "—" })
        views.setTextViewText(R.id.w_time, "${l.startTime}–${l.endTime}")

        val note = if (cfg.showNote) PetrsuRepository.getNote(context, l.noteKey()) else null
        if (note != null && note.text.isNotBlank()) {
            val prefix = when (note.tag) {
                "deadline" -> "ДЕДЛАЙН: "
                "exam" -> "КОНТРОЛЬНАЯ: "
                "important" -> "ВАЖНО: "
                else -> "Заметка: "
            }
            views.setViewVisibility(R.id.w_note, View.VISIBLE)
            views.setTextViewText(R.id.w_note, prefix + note.text)
        } else {
            views.setViewVisibility(R.id.w_note, View.GONE)
        }
        return views
    }

    private fun buildDayScheduleViews(
        context: Context,
        group: String,
        bundle: ScheduleBundle?,
        cfg: WidgetConfig,
        subgroups: Map<String, String>,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_day_schedule)
        views.setInt(R.id.day_widget_root, "setBackgroundResource", themeBgRes(cfg.theme))
        views.setOnClickPendingIntent(R.id.day_widget_root, openAppIntent(context))
        views.setOnClickPendingIntent(R.id.dw_refresh, refreshIntent(context, DayScheduleWidgetProvider::class.java))

        val isLight = cfg.theme == "light"
        val fgPrimary = if (isLight) Color.parseColor("#141720") else Color.parseColor("#F1F2F5")
        val fgMuted = if (isLight) Color.parseColor("#555D6E") else Color.parseColor("#989FAB")
        val rowIds = listOf(R.id.dw_row_1, R.id.dw_row_2, R.id.dw_row_3, R.id.dw_row_4)

        views.setTextColor(R.id.dw_header, fgPrimary)
        views.setTextColor(R.id.dw_sub, fgMuted)
        for (rid in rowIds) views.setTextColor(rid, fgPrimary)

        views.setTextViewText(R.id.dw_header, "Сегодня · гр. $group")

        if (bundle == null) {
            views.setTextViewText(R.id.dw_sub, "Нажмите ↻ для загрузки")
            views.setTextViewText(R.id.dw_row_1, "Откройте приложение или обновите виджет")
            for (i in 1 until rowIds.size) views.setViewVisibility(rowIds[i], View.GONE)
            return views
        }

        val (week, today) = PetrsuRepository.todayLessons(bundle, subgroups)
        views.setTextViewText(R.id.dw_sub, if (cfg.showWeek) "${weekRu(week)} · пар: ${today.size}" else "Пар сегодня: ${today.size}")

        if (today.isEmpty()) {
            views.setViewVisibility(R.id.dw_row_1, View.VISIBLE)
            views.setTextViewText(R.id.dw_row_1, "Сегодня пар нет — свободный день")
            for (i in 1 until rowIds.size) views.setViewVisibility(rowIds[i], View.GONE)
            return views
        }

        for (i in rowIds.indices) {
            val l = today.getOrNull(i)
            if (l != null) {
                views.setViewVisibility(rowIds[i], View.VISIBLE)
                val roomPart = if (cfg.showRoom && l.classroom.isNotBlank()) " · ${l.classroom}" else ""
                val note = if (cfg.showNote) PetrsuRepository.getNote(context, l.noteKey()) else null
                val notePart = if (note != null && !cfg.compact) " [${note.text}]" else ""
                views.setTextViewText(rowIds[i], "${l.startTime}  ${l.title}$roomPart$notePart")
            } else {
                views.setViewVisibility(rowIds[i], View.GONE)
            }
        }
        return views
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun refreshIntent(context: Context, cls: Class<*>): PendingIntent {
        val intent = Intent(context, cls).apply { action = ACTION_REFRESH }
        return PendingIntent.getBroadcast(
            context,
            cls.name.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
