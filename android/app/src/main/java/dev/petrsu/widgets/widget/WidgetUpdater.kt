package dev.petrsu.widgets.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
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
        val bundle = if (group.isNotBlank()) PetrsuRepository.getCachedBundle(context, group) else null
        renderAll(context, group, bundle)
    }

    fun refreshAllFromNetwork(context: Context) {
        val group = PetrsuRepository.getSelectedGroup(context)
        val bundle = if (group.isNotBlank()) {
            runCatching { PetrsuRepository.fetchBundle(context, group) }
                .getOrElse { PetrsuRepository.getCachedBundle(context, group) }
        } else null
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

    /**
     * Генерирует фон виджета: сплошной, прозрачный, градиентный или «Жидкое стекло» (Liquid Glass)
     * с полупрозрачным стеклом, верхним световым бликом и тонкой кромкой.
     */
    private fun renderWidgetBackgroundBitmap(cfg: WidgetConfig, widthPx: Int = 520, heightPx: Int = 300): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val r = (cfg.cornerRadius * 2.2f).coerceIn(12f, 72f)
        val rect = RectF(2f, 2f, widthPx - 2f, heightPx - 2f)

        val baseInt = cfg.bgColor.toInt()
        val effectiveAlpha = when (cfg.style) {
            "transparent" -> (cfg.bgAlpha.coerceAtMost(30) * 255 / 100)
            "glass" -> (cfg.bgAlpha.coerceIn(14, 65) * 255 / 100)
            else -> (cfg.bgAlpha * 255 / 100)
        }.coerceIn(0, 255)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (cfg.style) {
            "glass" -> {
                // Liquid Glass: сложный световой градиент + внутренний блик
                val topColor = Color.argb(
                    (effectiveAlpha + 36).coerceAtMost(230),
                    (Color.red(baseInt) + 38).coerceAtMost(255),
                    (Color.green(baseInt) + 42).coerceAtMost(255),
                    (Color.blue(baseInt) + 52).coerceAtMost(255),
                )
                val botColor = Color.argb(
                    effectiveAlpha,
                    Color.red(baseInt),
                    Color.green(baseInt),
                    Color.blue(baseInt),
                )
                fillPaint.shader = LinearGradient(0f, 0f, widthPx.toFloat() * 0.4f, heightPx.toFloat(), topColor, botColor, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(rect, r, r, fillPaint)

                // Верхний стеклянный блик
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG)
                sheen.shader = LinearGradient(
                    0f, 0f, 0f, heightPx * 0.46f,
                    Color.argb(58, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Shader.TileMode.CLAMP,
                )
                canvas.save()
                val clipPath = Path().apply { addRoundRect(rect, r, r, Path.Direction.CW) }
                canvas.clipPath(clipPath)
                canvas.drawRect(0f, 0f, widthPx.toFloat(), heightPx * 0.46f, sheen)
                canvas.restore()
            }
            "gradient" -> {
                val c1 = Color.argb(effectiveAlpha, Color.red(baseInt), Color.green(baseInt), Color.blue(baseInt))
                val c2 = Color.argb(
                    effectiveAlpha,
                    (Color.red(baseInt) * 0.62f).toInt(),
                    (Color.green(baseInt) * 0.62f).toInt(),
                    (Color.blue(baseInt) * 0.72f).toInt(),
                )
                fillPaint.shader = LinearGradient(0f, 0f, widthPx.toFloat(), heightPx.toFloat(), c1, c2, Shader.TileMode.CLAMP)
                canvas.drawRoundRect(rect, r, r, fillPaint)
            }
            else -> {
                if (effectiveAlpha > 0) {
                    fillPaint.color = Color.argb(effectiveAlpha, Color.red(baseInt), Color.green(baseInt), Color.blue(baseInt))
                    canvas.drawRoundRect(rect, r, r, fillPaint)
                }
            }
        }

        // Тонкая стеклянная/контурная рамка
        val borderA = when (cfg.style) {
            "glass" -> ((cfg.borderAlpha.coerceAtLeast(35)) * 255 / 100).coerceIn(0, 220)
            else -> (cfg.borderAlpha * 255 / 100).coerceIn(0, 220)
        }
        if (borderA > 6) {
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (cfg.style == "glass") 3.2f else 2.2f
                shader = LinearGradient(
                    0f, 0f, widthPx.toFloat(), heightPx.toFloat(),
                    Color.argb(borderA, 255, 255, 255),
                    Color.argb((borderA * 0.35f).toInt(), 255, 255, 255),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRoundRect(rect, r, r, strokePaint)
        }
        return bmp
    }

    private fun buildNextLessonViews(
        context: Context,
        group: String,
        bundle: ScheduleBundle?,
        cfg: WidgetConfig,
        subgroups: Map<String, String>,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_next_lesson)
        views.setImageViewBitmap(R.id.w_bg_img, renderWidgetBackgroundBitmap(cfg, 540, 310))
        views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
        views.setOnClickPendingIntent(R.id.w_delta, refreshIntent(context, NextLessonWidgetProvider::class.java))

        val fgPrimary = cfg.textColor.toInt()
        val fgMuted = cfg.mutedColor.toInt()
        val noteColor = cfg.accentColor.toInt()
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

        if (group.isBlank() || bundle == null) {
            views.setTextViewText(R.id.w_status, if (group.isBlank()) "ПетрГУ" else "ПетрГУ · гр. $group")
            views.setTextViewText(R.id.w_delta, "Обновить ↻")
            views.setTextViewText(R.id.w_title, if (group.isBlank()) "Выберите группу в приложении" else "Нажмите, чтобы загрузить пары")
            views.setTextViewText(R.id.w_meta, "Откройте PetrSU.Widgets")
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
        if (cfg.showType && l.type.isNotBlank() && !cfg.compact) metaParts.add(l.type.substringBefore(" ИСиТ").trim())
        if (cfg.showLecturer && l.lecturer.isNotBlank()) metaParts.add(shortLecturer(l.lecturer))
        if (metaParts.isEmpty()) {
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
        views.setImageViewBitmap(R.id.dw_bg_img, renderWidgetBackgroundBitmap(cfg, 540, 420))
        views.setOnClickPendingIntent(R.id.day_widget_root, openAppIntent(context))
        views.setOnClickPendingIntent(R.id.dw_refresh, refreshIntent(context, DayScheduleWidgetProvider::class.java))

        val fgPrimary = cfg.textColor.toInt()
        val fgMuted = cfg.mutedColor.toInt()
        val accent = cfg.accentColor.toInt()
        val rowIds = listOf(R.id.dw_row_1, R.id.dw_row_2, R.id.dw_row_3, R.id.dw_row_4)

        views.setTextColor(R.id.dw_header, fgPrimary)
        views.setTextColor(R.id.dw_sub, fgMuted)
        views.setTextColor(R.id.dw_refresh, accent)
        for (rid in rowIds) views.setTextColor(rid, fgPrimary)

        views.setTextViewText(R.id.dw_header, if (group.isBlank()) "Сегодня · ПетрГУ" else "Сегодня · гр. $group")

        if (group.isBlank() || bundle == null) {
            views.setTextViewText(R.id.dw_sub, if (group.isBlank()) "Выберите группу в приложении" else "Нажмите ↻ для загрузки")
            views.setTextViewText(R.id.dw_row_1, "Откройте PetrSU.Widgets для настройки")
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
                val lectPart = if (cfg.showLecturer && l.lecturer.isNotBlank()) " · ${shortLecturer(l.lecturer)}" else ""
                val note = if (cfg.showNote) PetrsuRepository.getNote(context, l.noteKey()) else null
                val notePart = if (note != null && !cfg.compact) " [${note.text}]" else ""
                views.setTextViewText(rowIds[i], "${l.startTime}  ${l.title}$roomPart$lectPart$notePart")
            } else {
                views.setViewVisibility(rowIds[i], View.GONE)
            }
        }
        return views
    }

    private fun shortLecturer(full: String): String {
        val parts = full.trim().split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (parts.size < 2) return full.trim()
        val initials = parts.drop(1).take(2).mapNotNull { it.firstOrNull()?.let { c -> "$c." } }.joinToString(" ")
        return "${parts[0]} $initials".trim()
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
