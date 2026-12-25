package dev.petrsu.widgets.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class Lesson(
    val number: Int,
    val title: String,
    val lecturer: String,
    val classroom: String,
    val type: String,
    val startTime: String,
    val endTime: String,
    val date: String,
    val group: String,
) {
    fun startMinutes(): Int = parseMinutes(startTime)
    fun endMinutes(): Int = parseMinutes(endTime)
    fun noteKey(overrideDate: String = date): String = "${overrideDate}|${startTime}|${title}"
    fun kindKey(): String {
        val t = type.lowercase()
        return when {
            t.contains("лекц") -> "lecture"
            t.contains("лабор") -> "lab"
            t.contains("практ") -> "practice"
            t.contains("экзамен") || t.contains("зачет") || t.contains("зачёт") -> "exam"
            else -> "lecture"
        }
    }
}

data class LessonNote(
    val text: String,
    val tag: String = "normal", // normal | deadline | exam | important
)

data class ScheduleBundle(
    val group: String,
    val week: String,
    val numerator: List<List<Lesson>>,
    val denominator: List<List<Lesson>>,
)

data class CurrentLessonState(
    val lesson: Lesson,
    val isNow: Boolean,
    val leftMinutes: Int,
    val progress: Float,
    val dayOffset: Int,
)

data class LessonColors(
    val lecture: Long = 0xFF8CB2FF,
    val practice: Long = 0xFFE2B95B,
    val lab: Long = 0xFFB794F6,
    val exam: Long = 0xFFF07B88,
) {
    fun colorFor(lesson: Lesson): Long = when (lesson.kindKey()) {
        "practice" -> practice
        "lab" -> lab
        "exam" -> exam
        else -> lecture
    }
}

data class WidgetConfig(
    val theme: String = "cobalt",
    val style: String = "solid",          // solid | glass | transparent | gradient
    val bgColor: Long = 0xFF243760,
    val bgAlpha: Int = 96,                // 0..100 (%)
    val textColor: Long = 0xFFFFFFFF,
    val mutedColor: Long = 0xFFC8D6F7,
    val accentColor: Long = 0xFFC5D4FF,
    val cornerRadius: Int = 22,           // 8..32 dp
    val borderAlpha: Int = 28,            // 0..80 (%)
    val showLecturer: Boolean = true,
    val showType: Boolean = true,
    val showRoom: Boolean = true,
    val showNote: Boolean = true,
    val showWeek: Boolean = true,
    val compact: Boolean = false,
    val alignCenter: Boolean = false,
)

data class ChallengeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val current: Int,
    val target: Int,
    val custom: Boolean = false,
) {
    val done: Boolean get() = current >= target
    val progress: Float get() = (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class ScheduleStats(
    val numeratorCount: Int,
    val denominatorCount: Int,
    val avgPerWeek: Float,
    val hoursPerWeek: Float,
    val gapHoursPerWeek: Float,
    val earlyStartsCount: Int,
    val lectures: Int,
    val practices: Int,
    val labs: Int,
    val exams: Int,
    val busiestDay: String,
    val busiestCount: Int,
    val lightestDay: String,
    val topSubjects: List<Pair<String, Int>>,
    val topLecturers: List<Pair<String, Int>>,
    val topRooms: List<Pair<String, Int>>,
    val notesCount: Int,
    val deadlinesCount: Int,
    val attendedCount: Int,
    val challenges: List<ChallengeItem>,
)

object PetrsuRepository {
    private const val PREFS = "petrsu_widgets_prefs"
    private const val NOTES_PREFS = "petrsu_lesson_notes_v2"
    private const val SUBGROUP_PREFS = "petrsu_subject_subgroups"
    private const val ATTEND_PREFS = "petrsu_attendance"
    private const val CUSTOM_CH_PREFS = "petrsu_custom_challenges"
    private const val KEY_GROUP = "selected_group"
    private const val KEY_WEEK = "cached_week"
    private const val KEY_APP_THEME = "app_theme_id"
    private const val KEY_SPORT_GOAL = "sport_goal_points"
    private const val KEY_SNOW_MODE = "snow_mode_enabled"
    private const val KEY_SCHED_PREFIX = "cached_sched_"
    private const val API = "https://petrsu.egipti.com/api/v2"
    private const val MIRROR_PAGES = "https://wasy.is-a.dev/PetrSU.Widgets/api"
    private const val MIRROR_GH = "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api"
    const val DEFAULT_GROUP = ""
    const val DEFAULT_SPORT_GOAL = 54

    val COLOR_SWATCHES = listOf(
        0xFF8CB2FF,
        0xFFE2B95B,
        0xFFB794F6,
        0xFF52D18A,
        0xFFF07B88,
        0xFF5BC4D6,
        0xFFFF9466,
        0xFFA0A8B8,
    )

    private val BELLS = listOf(
        "08:00" to "09:35",
        "09:45" to "11:20",
        "11:30" to "13:05",
        "13:25" to "15:00",
        "15:10" to "16:45",
        "16:55" to "18:30",
        "18:40" to "20:15",
    )

    private val DAY_NAMES = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun getSelectedGroup(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_GROUP, "")?.trim() ?: ""

    fun hasSelectedGroup(context: Context): Boolean = getSelectedGroup(context).isNotBlank()

    fun setSelectedGroup(context: Context, group: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_GROUP, group.trim()).apply()
    }

    // ---------- Тема приложения и порог спорта ----------
    fun getAppTheme(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_APP_THEME, "graphite") ?: "graphite"

    fun setAppTheme(context: Context, themeId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_APP_THEME, themeId).apply()
    }

    fun getSportGoal(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_SPORT_GOAL, DEFAULT_SPORT_GOAL).coerceIn(10, 200)

    fun setSportGoal(context: Context, goal: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_SPORT_GOAL, goal.coerceIn(10, 200)).apply()
    }

    fun isSnowMode(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SNOW_MODE, true)

    fun setSnowMode(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SNOW_MODE, enabled).apply()
    }

    // ---------- Свои челленджи ----------
    fun getCustomChallenges(context: Context): List<ChallengeItem> {
        val raw = context.getSharedPreferences(CUSTOM_CH_PREFS, Context.MODE_PRIVATE).getString("list", "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ChallengeItem(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    subtitle = o.optString("sub"),
                    current = o.optInt("cur", 0),
                    target = o.optInt("tgt", 10).coerceAtLeast(1),
                    custom = true,
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveCustomChallenges(context: Context, list: List<ChallengeItem>) {
        val arr = JSONArray()
        for (c in list) {
            arr.put(JSONObject().put("id", c.id).put("title", c.title).put("sub", c.subtitle).put("cur", c.current).put("tgt", c.target))
        }
        context.getSharedPreferences(CUSTOM_CH_PREFS, Context.MODE_PRIVATE).edit().putString("list", arr.toString()).apply()
    }

    fun addCustomChallenge(context: Context, title: String, subtitle: String, target: Int): List<ChallengeItem> {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return getCustomChallenges(context)
        val item = ChallengeItem(
            id = "custom_" + System.currentTimeMillis(),
            title = cleanTitle,
            subtitle = subtitle.trim().ifBlank { "Личный челлендж" },
            current = 0,
            target = target.coerceIn(1, 500),
            custom = true,
        )
        val next = listOf(item) + getCustomChallenges(context)
        saveCustomChallenges(context, next)
        return next
    }

    fun stepCustomChallenge(context: Context, id: String, delta: Int): List<ChallengeItem> {
        val next = getCustomChallenges(context).map { c ->
            if (c.id == id) c.copy(current = (c.current + delta).coerceIn(0, c.target * 2)) else c
        }
        saveCustomChallenges(context, next)
        return next
    }

    fun deleteCustomChallenge(context: Context, id: String): List<ChallengeItem> {
        val next = getCustomChallenges(context).filterNot { it.id == id }
        saveCustomChallenges(context, next)
        return next
    }

    // ---------- Цвета пар ----------
    fun getLessonColors(context: Context): LessonColors {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return LessonColors(
            lecture = p.getLong("color_lecture", 0xFF8CB2FF),
            practice = p.getLong("color_practice", 0xFFE2B95B),
            lab = p.getLong("color_lab", 0xFFB794F6),
            exam = p.getLong("color_exam", 0xFFF07B88),
        )
    }

    fun saveLessonColors(context: Context, colors: LessonColors) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong("color_lecture", colors.lecture)
            .putLong("color_practice", colors.practice)
            .putLong("color_lab", colors.lab)
            .putLong("color_exam", colors.exam)
            .apply()
    }

    // ---------- Заметки и дедлайны ----------
    fun getNote(context: Context, key: String): LessonNote? {
        val raw = context.getSharedPreferences(NOTES_PREFS, Context.MODE_PRIVATE).getString(key, null) ?: return null
        return parseNoteRaw(raw)
    }

    fun setNote(context: Context, key: String, text: String, tag: String) {
        val clean = text.trim()
        val ed = context.getSharedPreferences(NOTES_PREFS, Context.MODE_PRIVATE).edit()
        if (clean.isEmpty()) ed.remove(key)
        else ed.putString(key, JSONObject().put("text", clean).put("tag", tag).toString())
        ed.apply()
    }

    fun getAllNotes(context: Context): Map<String, LessonNote> {
        val raw = context.getSharedPreferences(NOTES_PREFS, Context.MODE_PRIVATE).all
        val out = mutableMapOf<String, LessonNote>()
        for ((k, v) in raw) {
            val s = v as? String ?: continue
            parseNoteRaw(s)?.let { out[k] = it }
        }
        return out
    }

    private fun parseNoteRaw(raw: String): LessonNote? {
        if (raw.isBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            val txt = o.optString("text", "").trim()
            if (txt.isBlank()) null else LessonNote(txt, o.optString("tag", "normal"))
        }.getOrElse { LessonNote(raw.trim(), "normal") }
    }

    // ---------- Подгруппы по предметам ----------
    fun getSubjectSubgroups(context: Context): Map<String, String> {
        val raw = context.getSharedPreferences(SUBGROUP_PREFS, Context.MODE_PRIVATE).all
        return raw.entries.mapNotNull { (k, v) -> (v as? String)?.takeIf { it.isNotBlank() }?.let { k to it } }.toMap()
    }

    fun setSubjectSubgroup(context: Context, subjectTitle: String, subgroup: String?) {
        val ed = context.getSharedPreferences(SUBGROUP_PREFS, Context.MODE_PRIVATE).edit()
        if (subgroup.isNullOrBlank() || subgroup == "all") ed.remove(subjectTitle)
        else ed.putString(subjectTitle, subgroup)
        ed.apply()
    }

    /**
     * Извлекает подгруппу из поля type (в API ПетрГУ: «Лабораторные занятия 1 ИСиТ...»,
     * «Лабораторные занятия сборная ...»), из поля title или из group.
     */
    fun subgroupTagOf(lesson: Lesson): String {
        val t = lesson.type.trim()
        // 1) Главный формат ПетрГУ: «Лабораторные занятия 1 ...» / «Практические занятия 2 ...» / «... сборная ...»
        val typeMatch = Regex("""(?:лабораторн[а-яё]*|практическ[а-яё]*|семинар[а-яё]*|занят[а-яё]*)\s+(?:занят[а-яё]*\s+)?(\d{1,2}|сборная)(?=\s|$)""", RegexOption.IGNORE_CASE).find(t)
        if (typeMatch != null) {
            val raw = typeMatch.groupValues[1].lowercase()
            return if (raw == "сборная") "Сборная" else "$raw подгруппа"
        }
        // 2) Подгруппа в скобках в названии предмета
        val titleMatch = Regex("""\(([^)]*(?:подгр|п/г|группа|\d)[^)]*)\)""", RegexOption.IGNORE_CASE).find(lesson.title)
        if (titleMatch != null) return titleMatch.groupValues[1].trim()
        return ""
    }

    fun baseTitleOf(lesson: Lesson): String =
        lesson.title.replace(Regex("""\s*\([^)]*(?:подгр|п/г|группа)\s*[^)]*\)""", RegexOption.IGNORE_CASE), "").trim()

    fun subjectsWithSubgroups(bundle: ScheduleBundle): Map<String, List<String>> {
        val map = mutableMapOf<String, MutableMap<String, String>>() // subject -> (sgTag -> lecturerSurname)
        val allDays = bundle.numerator + bundle.denominator
        for (day in allDays) {
            for (l in day) {
                val sg = subgroupTagOf(l)
                if (sg.isNotBlank()) {
                    val surname = l.lecturer.trim().substringBefore(" ")
                    val inner = map.getOrPut(baseTitleOf(l)) { mutableMapOf() }
                    if (surname.isNotBlank() && !inner.containsKey(sg)) inner[sg] = surname
                    else if (!inner.containsKey(sg)) inner[sg] = ""
                }
            }
            // Резерв: если две пары в одно и то же время по одному предмету с разными преподавателями
            val bySlot = day.groupBy { "${it.startTime}|${baseTitleOf(it)}" }
            for ((_, slotLessons) in bySlot) {
                if (slotLessons.size > 1) {
                    val key = baseTitleOf(slotLessons.first())
                    val inner = map.getOrPut(key) { mutableMapOf() }
                    for (sl in slotLessons) {
                        val tag = subgroupTagOf(sl).ifBlank { sl.lecturer.trim().substringBefore(" ") }
                        if (tag.isNotBlank() && !inner.containsKey(tag)) {
                            inner[tag] = sl.lecturer.trim().substringBefore(" ")
                        }
                    }
                }
            }
        }
        return map.filterValues { it.size > 1 }.mapValues { (_, inner) ->
            inner.entries.sortedBy { it.key }.map { (sg, sur) ->
                if (sur.isNotBlank() && !sg.contains(sur, ignoreCase = true)) "$sg ($sur)" else sg
            }
        }
    }

    fun filterBySubgroups(lessons: List<Lesson>, selected: Map<String, String>): List<Lesson> {
        if (selected.isEmpty()) return lessons
        return lessons.filter { l ->
            val base = baseTitleOf(l)
            val wantedFull = selected[base] ?: selected[l.title]
            if (wantedFull == null || wantedFull == "all") return@filter true
            val wantedKey = wantedFull.substringBefore(" (").trim()
            val tag = subgroupTagOf(l)
            // Если у пары нет подгруппы (например, общая лекция или общая практика по предмету), показываем её всем!
            if (tag.isBlank()) return@filter true
            tag.equals(wantedKey, ignoreCase = true) || l.lecturer.startsWith(wantedKey, ignoreCase = true)
        }
    }

    // ---------- Посещаемость для челленджей ----------
    fun getAttendedMap(context: Context): Map<String, String> {
        val raw = context.getSharedPreferences(ATTEND_PREFS, Context.MODE_PRIVATE).all
        return raw.entries.mapNotNull { (k, v) -> (v as? String)?.let { k to it } }.toMap()
    }

    fun toggleAttended(context: Context, key: String, meta: String): Boolean {
        val prefs = context.getSharedPreferences(ATTEND_PREFS, Context.MODE_PRIVATE)
        val exists = prefs.contains(key)
        val ed = prefs.edit()
        if (exists) ed.remove(key) else ed.putString(key, meta)
        ed.apply()
        return !exists
    }

    // ---------- Кастомизация виджетов (Конструктор) ----------
    fun getWidgetConfig(context: Context): WidgetConfig {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return WidgetConfig(
            theme = p.getString("w_theme", "cobalt") ?: "cobalt",
            style = p.getString("w_style", "solid") ?: "solid",
            bgColor = p.getLong("w_bg_color", 0xFF243760),
            bgAlpha = p.getInt("w_bg_alpha", 96).coerceIn(0, 100),
            textColor = p.getLong("w_text_color", 0xFFFFFFFF),
            mutedColor = p.getLong("w_muted_color", 0xFFC8D6F7),
            accentColor = p.getLong("w_accent_color", 0xFFC5D4FF),
            cornerRadius = p.getInt("w_corner_radius", 22).coerceIn(8, 32),
            borderAlpha = p.getInt("w_border_alpha", 28).coerceIn(0, 80),
            showLecturer = p.getBoolean("w_show_lecturer", true),
            showType = p.getBoolean("w_show_type", true),
            showRoom = p.getBoolean("w_show_room", true),
            showNote = p.getBoolean("w_show_note", true),
            showWeek = p.getBoolean("w_show_week", true),
            compact = p.getBoolean("w_compact", false),
            alignCenter = p.getBoolean("w_align_center", false),
        )
    }

    fun saveWidgetConfig(context: Context, cfg: WidgetConfig) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("w_theme", cfg.theme)
            .putString("w_style", cfg.style)
            .putLong("w_bg_color", cfg.bgColor)
            .putInt("w_bg_alpha", cfg.bgAlpha.coerceIn(0, 100))
            .putLong("w_text_color", cfg.textColor)
            .putLong("w_muted_color", cfg.mutedColor)
            .putLong("w_accent_color", cfg.accentColor)
            .putInt("w_corner_radius", cfg.cornerRadius.coerceIn(8, 32))
            .putInt("w_border_alpha", cfg.borderAlpha.coerceIn(0, 80))
            .putBoolean("w_show_lecturer", cfg.showLecturer)
            .putBoolean("w_show_type", cfg.showType)
            .putBoolean("w_show_room", cfg.showRoom)
            .putBoolean("w_show_note", cfg.showNote)
            .putBoolean("w_show_week", cfg.showWeek)
            .putBoolean("w_compact", cfg.compact)
            .putBoolean("w_align_center", cfg.alignCenter)
            .apply()
    }

    // ---------- Расписание и API ----------
    fun getCachedBundle(context: Context, group: String = getSelectedGroup(context)): ScheduleBundle? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SCHED_PREFIX + group, null) ?: return null
        val week = prefs.getString(KEY_WEEK, "numerator") ?: "numerator"
        return runCatching { parseSchedule(group, week, JSONObject(raw)) }.getOrNull()
    }

    fun fetchBundle(context: Context, group: String = getSelectedGroup(context)): ScheduleBundle {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val week = runCatching {
            val wJson = JSONObject(httpGetWithMirrors(context, "week"))
            wJson.optString("week", "numerator").ifBlank { "numerator" }
        }.getOrElse { prefs.getString(KEY_WEEK, "numerator") ?: "numerator" }

        val encoded = URLEncoder.encode(group, "UTF-8")
        val schedRaw = httpGetWithMirrors(context, "schedule/$encoded")
        prefs.edit()
            .putString(KEY_WEEK, week)
            .putString(KEY_SCHED_PREFIX + group, schedRaw)
            .apply()

        return parseSchedule(group, week, JSONObject(schedRaw))
    }

    fun fetchGroups(context: Context? = null): List<Pair<String, String>> {
        val raw = httpGetWithMirrors(context, "groups")
        val obj = JSONObject(raw)
        val out = mutableListOf<Pair<String, String>>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            out.add(k to obj.optString(k, k))
        }
        return out.sortedBy { it.first }
    }

    fun weekForOffset(bundle: ScheduleBundle, weekOffset: Int, nowDate: LocalDate = LocalDate.now()): String {
        val baseWeek = detectWeekForDate(bundle, nowDate) ?: bundle.week
        val flip = Math.floorMod(weekOffset, 2) == 1
        return if (!flip) baseWeek else if (baseWeek == "numerator") "denominator" else "numerator"
    }

    fun datesForWeekOffset(weekOffset: Int, nowDate: LocalDate = LocalDate.now()): List<LocalDate> {
        val monday = nowDate.minusDays((nowDate.dayOfWeek.value - 1).toLong()).plusWeeks(weekOffset.toLong())
        return (0..6).map { monday.plusDays(it.toLong()) }
    }

    fun todayLessons(
        bundle: ScheduleBundle,
        subgroups: Map<String, String> = emptyMap(),
        nowDate: LocalDate = LocalDate.now(),
    ): Pair<String, List<Lesson>> {
        val dayIdx = (nowDate.dayOfWeek.value - 1).coerceIn(0, 6)
        val activeWeek = detectWeekForDate(bundle, nowDate) ?: bundle.week
        val days = if (activeWeek == "denominator") bundle.denominator else bundle.numerator
        return activeWeek to filterBySubgroups(days.getOrNull(dayIdx) ?: emptyList(), subgroups)
    }

    fun lessonsFor(
        bundle: ScheduleBundle,
        week: String,
        dayIdx: Int,
        subgroups: Map<String, String> = emptyMap(),
    ): List<Lesson> {
        val days = if (week == "denominator") bundle.denominator else bundle.numerator
        return filterBySubgroups(days.getOrNull(dayIdx.coerceIn(0, 6)) ?: emptyList(), subgroups)
    }

    fun findCurrentOrNext(
        bundle: ScheduleBundle,
        subgroups: Map<String, String> = emptyMap(),
        nowDate: LocalDate = LocalDate.now(),
        nowTime: LocalTime = LocalTime.now(),
    ): CurrentLessonState? {
        val nowMin = nowTime.hour * 60 + nowTime.minute
        val (_, today) = todayLessons(bundle, subgroups, nowDate)

        for (l in today) {
            val s = l.startMinutes()
            val e = l.endMinutes()
            if (nowMin in s..e) {
                val total = (e - s).coerceAtLeast(1)
                val pct = ((nowMin - s).toFloat() / total.toFloat()).coerceIn(0.05f, 1f)
                return CurrentLessonState(l, isNow = true, leftMinutes = (e - nowMin).coerceAtLeast(0), progress = pct, dayOffset = 0)
            }
        }

        val upcomingToday = today.firstOrNull { it.startMinutes() > nowMin }
        if (upcomingToday != null) {
            return CurrentLessonState(
                upcomingToday,
                isNow = false,
                leftMinutes = (upcomingToday.startMinutes() - nowMin).coerceAtLeast(1),
                progress = 0.1f,
                dayOffset = 0,
            )
        }

        for (offset in 1..14) {
            val d = nowDate.plusDays(offset.toLong())
            val (_, list) = todayLessons(bundle, subgroups, d)
            if (list.isNotEmpty()) {
                val first = list.first()
                val mins = (offset - 1) * 1440 + (1440 - nowMin) + first.startMinutes()
                return CurrentLessonState(first, isNow = false, leftMinutes = mins, progress = 0.08f, dayOffset = offset)
            }
        }
        return null
    }

    // ---------- Расширенная статистика + Челленджи ----------
    fun computeStats(
        bundle: ScheduleBundle,
        subgroups: Map<String, String>,
        notes: Map<String, LessonNote>,
        attended: Map<String, String>,
        sportTotal: Int,
        sportGoal: Int = DEFAULT_SPORT_GOAL,
        customChallenges: List<ChallengeItem> = emptyList(),
    ): ScheduleStats {
        val numDays = (0..6).map { lessonsFor(bundle, "numerator", it, subgroups) }
        val denDays = (0..6).map { lessonsFor(bundle, "denominator", it, subgroups) }
        val numAll = numDays.flatten()
        val denAll = denDays.flatten()
        val all = numAll + denAll

        var lect = 0
        var prac = 0
        var lab = 0
        var exam = 0
        var earlyCount = 0
        var totalGapMin = 0
        val subjects = mutableMapOf<String, Int>()
        val lecturers = mutableMapOf<String, Int>()
        val rooms = mutableMapOf<String, Int>()

        for (day in numDays + denDays) {
            for (i in 0 until day.size - 1) {
                val gap = day[i + 1].startMinutes() - day[i].endMinutes()
                if (gap >= 40) totalGapMin += gap
            }
        }

        for (l in all) {
            when (l.kindKey()) {
                "practice" -> prac++
                "lab" -> lab++
                "exam" -> exam++
                else -> lect++
            }
            if (l.startTime.startsWith("08:")) earlyCount++
            subjects[l.title] = (subjects[l.title] ?: 0) + 1
            if (l.lecturer.isNotBlank()) lecturers[l.lecturer] = (lecturers[l.lecturer] ?: 0) + 1
            if (l.classroom.isNotBlank()) rooms[l.classroom] = (rooms[l.classroom] ?: 0) + 1
        }

        val dayTotals = (0..5).map { d -> DAY_NAMES[d] to (numDays[d].size + denDays[d].size) }
        val busiest = dayTotals.maxByOrNull { it.second } ?: ("Понедельник" to 0)
        val lightest = dayTotals.minByOrNull { it.second } ?: ("Суббота" to 0)

        val avgPerWeek = (numAll.size + denAll.size) / 2f
        val deadlinesCount = notes.values.count { it.tag == "deadline" || it.tag == "exam" }
        val attendedLectures = attended.values.count { it.contains("lecture") }
        val attendedEarly = attended.values.count { it.contains("early") }

        val challenges = customChallenges + listOf(
            ChallengeItem("lect10", "Железная дисциплина", "Отметить 10 посещённых лекций", attendedLectures, 10),
            ChallengeItem("early5", "Ранняя пташка", "Прийти на 5 пар к 08:00", attendedEarly, 5),
            ChallengeItem("notes3", "Охотник за дедлайнами", "Добавить 3 заметки или дедлайна", notes.size, 3),
            ChallengeItem("sportGoal", "Спортсмен ПетрГУ", "Набрать $sportGoal баллов по физкультуре (порог зачёта)", sportTotal, sportGoal),
            ChallengeItem("all15", "Учебный марафон", "Отметить 15 посещённых пар", attended.size, 15),
        )

        return ScheduleStats(
            numeratorCount = numAll.size,
            denominatorCount = denAll.size,
            avgPerWeek = avgPerWeek,
            hoursPerWeek = avgPerWeek * 1.5f,
            gapHoursPerWeek = (totalGapMin / 60f) / 2f,
            earlyStartsCount = earlyCount,
            lectures = lect,
            practices = prac,
            labs = lab,
            exams = exam,
            busiestDay = busiest.first,
            busiestCount = (busiest.second + 1) / 2,
            lightestDay = lightest.first,
            topSubjects = subjects.entries.sortedByDescending { it.value }.take(4).map { it.key to it.value },
            topLecturers = lecturers.entries.sortedByDescending { it.value }.take(4).map { it.key to it.value },
            topRooms = rooms.entries.sortedByDescending { it.value }.take(4).map { it.key to it.value },
            notesCount = notes.size,
            deadlinesCount = deadlinesCount,
            attendedCount = attended.size,
            challenges = challenges,
        )
    }

    private fun detectWeekForDate(bundle: ScheduleBundle, date: LocalDate): String? {
        val target = date.format(DATE_FMT)
        val idx = (date.dayOfWeek.value - 1).coerceIn(0, 6)
        if (bundle.numerator.getOrNull(idx)?.firstOrNull()?.date == target) return "numerator"
        if (bundle.denominator.getOrNull(idx)?.firstOrNull()?.date == target) return "denominator"
        return null
    }

    private fun parseSchedule(group: String, week: String, json: JSONObject): ScheduleBundle {
        return ScheduleBundle(
            group = group,
            week = week,
            numerator = parseWeekArray(json.optJSONArray("numerator")),
            denominator = parseWeekArray(json.optJSONArray("denominator")),
        )
    }

    private fun parseWeekArray(arr: JSONArray?): List<List<Lesson>> {
        if (arr == null) return List(7) { emptyList() }
        val days = mutableListOf<List<Lesson>>()
        for (i in 0 until 7) {
            val dayArr = arr.optJSONArray(i)
            val list = mutableListOf<Lesson>()
            if (dayArr != null) {
                for (j in 0 until dayArr.length()) {
                    val o = dayArr.optJSONObject(j) ?: continue
                    val num = o.optInt("number", 1).coerceIn(1, BELLS.size)
                    val bell = BELLS[num - 1]
                    val start = o.optString("start_time", "").ifBlank { bell.first }
                    val end = o.optString("end_time", "").ifBlank { bell.second }
                    list.add(
                        Lesson(
                            number = num,
                            title = o.optString("title", "Занятие"),
                            lecturer = o.optString("lecturer", ""),
                            classroom = o.optString("classroom", ""),
                            type = o.optString("type", ""),
                            startTime = start,
                            endTime = end,
                            date = o.optString("date", ""),
                            group = o.optString("group", ""),
                        )
                    )
                }
            }
            days.add(list.sortedBy { it.startTime })
        }
        return days
    }

    /**
     * Многоуровневая загрузка расписания, устойчивая к любым VPN:
     * 1) Прямой запрос (с попыткой обхода VPN через физический интерфейс)
     * 2) GitHub Raw зеркало (обновляется GitHub Actions каждые 6 часов, работает под любым VPN)
     * 3) GitHub Pages зеркало на wasy.is-a.dev/PetrSU.Widgets/api/
     * 4) HTTPS-ретранслятор (codetabs / allorigins) на случай группы вне зеркала
     */
    private fun httpGetWithMirrors(context: Context?, endpoint: String): String {
        val primaryUrl = "$API/$endpoint"
        val mirrorPath = when {
            endpoint == "week" -> "week.json"
            endpoint == "groups" -> "groups.json"
            endpoint.startsWith("schedule/") -> "${endpoint}.json"
            else -> "$endpoint.json"
        }
        val candidates = listOf(
            primaryUrl,
            "$MIRROR_GH/$mirrorPath",
            "$MIRROR_PAGES/$mirrorPath",
            "https://api.codetabs.com/v1/proxy?quest=${URLEncoder.encode(primaryUrl, "UTF-8")}",
            "https://api.allorigins.win/raw?url=${URLEncoder.encode(primaryUrl, "UTF-8")}",
        )
        var lastErr: Exception? = null
        for (url in candidates) {
            try {
                val text = DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 6500).first.trim()
                if (text.startsWith("{") || text.startsWith("[")) return text
            } catch (e: Exception) {
                lastErr = e
            }
        }
        throw lastErr ?: IllegalStateException("Все источники расписания недоступны")
    }
}

fun parseMinutes(hhmm: String): Int {
    val parts = hhmm.split(":")
    val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return h * 60 + m
}

fun formatDeltaRu(minutes: Int, isNow: Boolean): String {
    if (isNow) return "ещё $minutes мин"
    if (minutes < 60) return "через $minutes мин"
    val h = minutes / 60
    val m = minutes % 60
    return if (m == 0) "через $h ч" else "через $h ч $m мин"
}

fun weekRu(week: String): String = if (week == "denominator") "Знаменатель" else "Числитель"
