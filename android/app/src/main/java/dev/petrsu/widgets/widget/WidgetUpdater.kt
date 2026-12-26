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
    const val ACTION_APPLY_STYLE = "dev.petrsu.widgets.ACTION_APPLY_STYLE"

    fun activeWidgetsCount(context: Context): Int {
        val mgr = AppWidgetManager.getInstance(context)
        val n1 = mgr.getAppWidgetIds(ComponentName(context, NextLessonWidgetProvider::class.java)).size
        val n2 = mgr.getAppWidgetIds(ComponentName(context, DayScheduleWidgetProvider::class.java)).size
        return n1 + n2
    }

    fun updateAllFromCache(context: Context) {
        val group = PetrsuRepository.getSelectedGroup(context)
        val bundle = if (group.isNotBlank()) PetrsuRepository.getCachedBundle(context, group) else null
        renderAll(context, group, bundle)
    }

    fun forcePushStyleToLauncher(context: Context) {
        updateAllFromCache(context)
        for (cls in listOf(NextLessonWidgetProvider::class.java, DayScheduleWidgetProvider::class.java)) {
            val intent = Intent(context, cls).apply { action = ACTION_APPLY_STYLE }
            context.sendBroadcast(intent)
        }
    }

    fun refreshAllFromNetwork(context: Context) {
        val group = PetrsuRepository.getSelectedGroup(context)
        val bundle = if (group.isNotBlank()) {
            runCatching { PetrsuRepository.fetchBundle(context, group) }
                .getOrElse { PetrsuRepository.getCachedBundle(context, group) }
        } else null
        renderAll(context, group, bundle)
    }

    private fun resolveWidgetDimensionsPx(
        context: Context,
        mgr: AppWidgetManager,
        widgetId: Int,
        defaultW: Int,
        defaultH: Int,
    ): Pair<Int, Int> {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 4f)
        val opts = runCatching { mgr.getAppWidgetOptions(widgetId) }.getOrNull() ?: return defaultW to defaultH
        val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        if (wDp <= 40 || hDp <= 40) return defaultW to defaultH
        val wPx = (wDp * density).toInt().coerceIn(320, 960)
        val hPx = (hDp * density).toInt().coerceIn(180, 960)
        return wPx to hPx
    }

    private fun renderAll(context: Context, group: String, bundle: ScheduleBundle?) {
        val mgr = AppWidgetManager.getInstance(context)
        val cfg = PetrsuRepository.getWidgetConfig(context)
        val subgroups = PetrsuRepository.getSubjectSubgroups(context)

        val nextIds = mgr.getAppWidgetIds(ComponentName(context, NextLessonWidgetProvider::class.java))
        for (id in nextIds) {
            val (w, h) = resolveWidgetDimensionsPx(context, mgr, id, 560, 310)
            mgr.updateAppWidget(id, buildNextLessonViews(context, group, bundle, cfg, subgroups, w, h))
        }

        val dayIds = mgr.getAppWidgetIds(ComponentName(context, DayScheduleWidgetProvider::class.java))
        for (id in dayIds) {
            val (w, h) = resolveWidgetDimensionsPx(context, mgr, id, 560, 430)
            mgr.updateAppWidget(id, buildDayScheduleViews(context, group, bundle, cfg, subgroups, w, h))
        }
    }

    fun pillInkColorFor(accentColorInt: Int): Int {
        val r = Color.red(accentColorInt)
        val g = Color.green(accentColorInt)
        val b = Color.blue(accentColorInt)
        val lum = 0.299 * r + 0.587 * g + 0.114 * b
        return if (lum > 145.0) Color.rgb(14, 26, 54) else Color.WHITE
    }

    fun renderPillBitmap(accentColorInt: Int, widthPx: Int = 256, heightPx: Int = 74): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(255, Color.red(accentColorInt), Color.green(accentColorInt), Color.blue(accentColorInt))
        }
        val radius = heightPx / 2f
        canvas.drawRoundRect(RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat()), radius, radius, paint)
        return bmp
    }

    /**
     * Единый генератор фона виджета для рабочего стола Android и Live-превью в Конструкторе (100% WYSIWYG).
     * Точно соблюдает заданную пользователем непрозрачность (bgAlpha 0..100%) без скрытого зажатия ползунка.
     */
    fun renderWidgetBackgroundBitmap(
        cfg: WidgetConfig,
        widthPx: Int = 560,
        heightPx: Int = 310,
        densityScale: Float = 2.4f,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val r = (cfg.cornerRadius * densityScale).coerceIn(12f, minOf(widthPx, heightPx) * 0.42f)
        val inset = 2.5f
        val rect = RectF(inset, inset, widthPx - inset, heightPx - inset)

        val baseInt = cfg.bgColor.toInt()
        val accentInt = cfg.accentColor.toInt()
        val effectiveAlpha = (cfg.bgAlpha.coerceIn(0, 100) * 255 / 100).coerceIn(0, 255)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (cfg.style) {
            "glass" -> {
                if (effectiveAlpha > 0) {
                    val topColor = Color.argb(
                        (effectiveAlpha + 34).coerceAtMost(242),
                        (Color.red(baseInt) + 40).coerceAtMost(255),
                        (Color.green(baseInt) + 38).coerceAtMost(255),
                        (Color.blue(baseInt) + 46).coerceAtMost(255),
                    )
                    val botColor = Color.argb(
                        effectiveAlpha,
                        Color.red(baseInt),
                        Color.green(baseInt),
                        Color.blue(baseInt),
                    )
                    fillPaint.shader = LinearGradient(
                        0f, 0f, widthPx * 0.45f, heightPx.toFloat(),
                        topColor, botColor, Shader.TileMode.CLAMP,
                    )
                    canvas.drawRoundRect(rect, r, r, fillPaint)
                }

                // Стеклянный верхний блик с лёгким оттенком выбранного фона/акцента
                val sheenAlpha = if (effectiveAlpha == 0) 28 else 54
                val tintR = ((255 * 3 + Color.red(baseInt)) / 4).coerceIn(0, 255)
                val tintG = ((255 * 3 + Color.green(baseInt)) / 4).coerceIn(0, 255)
                val tintB = ((255 * 3 + Color.blue(baseInt)) / 4).coerceIn(0, 255)
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, 0f, heightPx * 0.48f,
                        Color.argb(sheenAlpha, tintR, tintG, tintB),
                        Color.argb(0, tintR, tintG, tintB),
                        Shader.TileMode.CLAMP,
                    )
                }
                canvas.save()
                val clipPath = Path().apply { addRoundRect(rect, r, r, Path.Direction.CW) }
                canvas.clipPath(clipPath)
                canvas.drawRect(0f, 0f, widthPx.toFloat(), heightPx * 0.48f, sheen)
                canvas.restore()
            }
            "gradient" -> {
                if (effectiveAlpha > 0) {
                    val c1 = Color.argb(effectiveAlpha, Color.red(baseInt), Color.green(baseInt), Color.blue(baseInt))
                    val c2 = Color.argb(
                        effectiveAlpha,
                        ((Color.red(baseInt) * 0.58f) + (Color.red(accentInt) * 0.16f)).toInt().coerceIn(0, 255),
                        ((Color.green(baseInt) * 0.58f) + (Color.green(accentInt) * 0.16f)).toInt().coerceIn(0, 255),
                        ((Color.blue(baseInt) * 0.64f) + (Color.blue(accentInt) * 0.16f)).toInt().coerceIn(0, 255),
                    )
                    fillPaint.shader = LinearGradient(0f, 0f, widthPx.toFloat(), heightPx.toFloat(), c1, c2, Shader.TileMode.CLAMP)
                    canvas.drawRoundRect(rect, r, r, fillPaint)
                }
            }
            else -> {
                if (effectiveAlpha > 0) {
                    fillPaint.color = Color.argb(effectiveAlpha, Color.red(baseInt), Color.green(baseInt), Color.blue(baseInt))
                    canvas.drawRoundRect(rect, r, r, fillPaint)
                }
            }
        }

        // Стеклянная / контурная рамка (слегка подкрашенная акцентом при включённой рамке)
        val borderA = (cfg.borderAlpha.coerceIn(0, 80) * 255 / 100).coerceIn(0, 230)
        if (borderA > 5) {
            val rimR = ((255 * 2 + Color.red(accentInt)) / 3).coerceIn(0, 255)
            val rimG = ((255 * 2 + Color.green(accentInt)) / 3).coerceIn(0, 255)
            val rimB = ((255 * 2 + Color.blue(accentInt)) / 3).coerceIn(0, 255)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (cfg.style == "glass") 3.0f else 2.2f
                shader = LinearGradient(
                    0f, 0f, widthPx.toFloat(), heightPx.toFloat(),
                    Color.argb(borderA, rimR, rimG, rimB),
                    Color.argb((borderA * 0.35f).toInt(), rimR, rimG, rimB),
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
        widthPx: Int,
        heightPx: Int,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_next_lesson)
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 4f)
        views.setImageViewBitmap(R.id.w_bg_img, renderWidgetBackgroundBitmap(cfg, widthPx, heightPx, density))
        views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
        views.setOnClickPendingIntent(R.id.w_delta, refreshIntent(context, NextLessonWidgetProvider::class.java))

        val fgPrimary = cfg.textColor.toInt()
        val fgMuted = cfg.mutedColor.toInt()
        val accentInt = cfg.accentColor.toInt()
        val pillInk = pillInkColorFor(accentInt)
        val gravity = if (cfg.alignCenter) Gravity.CENTER_HORIZONTAL else Gravity.START

        views.setImageViewBitmap(R.id.w_time_bg, renderPillBitmap(accentInt))
        views.setTextColor(R.id.w_time, pillInk)
        views.setTextColor(R.id.w_status, fgMuted)
        views.setTextColor(R.id.w_delta, fgPrimary)
        views.setTextColor(R.id.w_title, fgPrimary)
        views.setTextColor(R.id.w_meta, fgMuted)
        views.setTextColor(R.id.w_room, fgPrimary)
        views.setTextColor(R.id.w_note, accentInt)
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
        if (cfg.showLecturer && l.lecturer.isNotBlank()) metaParts.add(PetrsuRepository.shortLecturerName(l.lecturer))
        if (metaParts.isEmpty()) {
            views.setViewVisibility(R.id.w_meta, View.GONE)
        } else {
            views.setViewVisibility(R.id.w_meta, View.VISIBLE)
            views.setTextViewText(R.id.w_meta, metaParts.joinToString(" · "))
        }

        views.setViewVisibility(R.id.w_room, if (cfg.showRoom) View.VISIBLE else View.GONE)
        views.setTextViewText(R.id.w_room, l.cleanClassroom().ifBlank { "—" })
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
        widthPx: Int,
        heightPx: Int,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_day_schedule)
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 4f)
        views.setImageViewBitmap(R.id.dw_bg_img, renderWidgetBackgroundBitmap(cfg, widthPx, heightPx, density))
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
                val cleanRoom = l.cleanClassroom()
                val roomPart = if (cfg.showRoom && cleanRoom.isNotBlank()) " · $cleanRoom" else ""
                val lectPart = if (cfg.showLecturer && l.lecturer.isNotBlank()) " · ${PetrsuRepository.shortLecturerName(l.lecturer)}" else ""
                val note = if (cfg.showNote) PetrsuRepository.getNote(context, l.noteKey()) else null
                val notePart = if (note != null && !cfg.compact) " [${note.text}]" else ""
                views.setTextViewText(rowIds[i], "${l.startTime}  ${l.title}$roomPart$lectPart$notePart")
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
