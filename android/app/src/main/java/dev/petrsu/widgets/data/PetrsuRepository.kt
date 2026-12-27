package dev.petrsu.widgets.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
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
    val weekKind: String = "", // numerator | denominator
) {
    fun startMinutes(): Int = parseMinutes(startTime)
    fun endMinutes(): Int = parseMinutes(endTime)
    fun noteKey(overrideDate: String = date): String = "${overrideDate}|${startTime}|${title}"
    fun cleanClassroom(): String = classroom.trim().replace(Regex("""^[1-6]\s+(?=\d{2,4}[а-яА-Яa-zA-Z]?(?:\s|$))"""), "")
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
    val isGlobal: Boolean = false,
    val manualSteppable: Boolean = false,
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
    private const val KEY_GARLAND_MODE = "garland_mode_enabled"
    private const val KEY_SCHED_PREFIX = "cached_sched_"
    private const val API = "https://petrsu.egipti.com/api/v2"
    private const val MIRROR_PAGES = "https://wasy.is-a.dev/PetrSU.Widgets/api"
    private const val MIRROR_GH = "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api"
    const val GROUP_PROFILE_KEY = "__group_profile__"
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

    // Дробный формат ПетрГУ: «Лабораторные занятия 1/2 НТТС» -> числитель = 1 п/г, знаменатель = 2 п/г
    private val TYPE_FRAC_RE = Regex(
        """(?:лабораторн[а-яё]*|практическ[а-яё]*|семинар[а-яё]*|учебн[а-яё]*|производственн[а-яё]*|занят[а-яё]*)\s+(?:занят[а-яё]*\s+|практик[а-яё]*\s+|работ[а-яё]*\s+)?(\d{1,2})\s*/\s*(\d{1,2})(?=\s|$|[,.;])""",
        RegexOption.IGNORE_CASE,
    )
    // Обычный номер подгруппы в type: «Лабораторные занятия 1 ИСиТ», «Практические занятия 2», «... сборная» (без двоеточия времени!)
    private val TYPE_SINGLE_RE = Regex(
        """(?:лабораторн[а-яё]*|практическ[а-яё]*|семинар[а-яё]*|учебн[а-яё]*|производственн[а-яё]*|консультац[а-яё]*|зачет[а-яё]*|зачёт[а-яё]*|экзамен[а-яё]*|занят[а-яё]*)\s+(?:занят[а-яё]*\s+|практик[а-яё]*\s+|работ[а-яё]*\s+)?(\d{1,2}|сборная)(?!\s*[:/])(?=\s|$|[,.;])""",
        RegexOption.IGNORE_CASE,
    )
    // Ведущий номер подгруппы в поле classroom: «1 348 ГК», «4 431 ГК»
    private val ROOM_SUBGROUP_RE = Regex("""^([1-6])\s+(?=\d{2,4}[а-яА-Яa-zA-Z]?(?:\s|$))""")
    // Явная подгруппа в скобках в названии предмета: «(1 подгруппа)», «(п/г 2)»
    private val TITLE_SUBGROUP_RE = Regex("""\(([^)]*(?:подгр|п/г)[^)]*)\)""", RegexOption.IGNORE_CASE)
    private val KIND_PREFIX_RE = Regex(
        """^(?:лекции|лекция|лабораторные\s+занятия|лабораторная\s+работа|практические\s+занятия|практическое\s+занятие|семинары|семинар|учебная\s+практика|производственная\s+практика|преддипломная\s+практика|консультации|консультация|зачеты|зачёты|зачет|зачёт|экзамены|экзамен)\s*""",
        RegexOption.IGNORE_CASE,
    )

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

    fun isGarlandMode(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_GARLAND_MODE, true)

    fun setGarlandMode(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_GARLAND_MODE, enabled).apply()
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
                    manualSteppable = true,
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
            manualSteppable = true,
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

    // ---------- Подгруппы по предметам (универсально для всех институтов ПетрГУ) ----------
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

    fun applySubgroupToAllNumbered(context: Context, bundle: ScheduleBundle, subgroupNumber: Int?) {
        val subjects = subjectsWithSubgroups(bundle)
        val ed = context.getSharedPreferences(SUBGROUP_PREFS, Context.MODE_PRIVATE).edit()
        if (subgroupNumber == null) {
            ed.clear().apply()
            return
        }
        val prefix = "$subgroupNumber подгруппа"
        for ((subj, opts) in subjects) {
            if (subj == GROUP_PROFILE_KEY) continue
            val match = opts.firstOrNull { it.substringBefore(" (").trim().equals(prefix, ignoreCase = true) }
            if (match != null) ed.putString(subj, match)
        }
        ed.apply()
    }

    fun shortLecturerName(full: String): String {
        val parts = full.trim().split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (parts.isEmpty()) return ""
        if (parts.size == 1) return parts[0]
        val initials = parts.drop(1).take(2).mapNotNull { it.firstOrNull()?.let { c -> "$c." } }.joinToString(" ")
        return "${parts[0]} $initials".trim()
    }

    /**
     * Извлекает одиночный профиль/направление из type, если группа многопрофильная
     * (например, «Практические занятия Клас. фил.» vs «Практические занятия Анг.и гер.яз.»).
     * Если в type перечислено несколько профилей через запятую («Лекции Анг.и гер.яз., Клас. фил.») — это общая пара, возвращает "".
     */
    fun singleProfileOf(lesson: Lesson): String {
        var rest = lesson.type.trim().replace(KIND_PREFIX_RE, "").trim()
        rest = rest.replace(Regex("""^(?:\d{1,2}\s*/\s*\d{1,2}|\d{1,2}|сборная)(?!\s*:)\s*""", RegexOption.IGNORE_CASE), "")
        rest = rest.replace(Regex("""^\d{1,2}:\d{2}\s*-\s*\d{1,2}:\d{2}\s*"""), "")
        rest = rest.replace(Regex("""\s+Дистант$""", RegexOption.IGNORE_CASE), "").trim()
        if (rest.isBlank()) return ""
        val parts = rest.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }
        return if (parts.size == 1) parts[0] else ""
    }

    /**
     * Возвращает все номерные подгруппы, которые затрагивает данная запись расписания
     * (для дробей вида 1/2 возвращает обе: ["1 подгруппа", "2 подгруппа"]).
     */
    private fun allExplicitSubgroupsOf(lesson: Lesson): List<String> {
        val t = lesson.type.trim()
        val frac = TYPE_FRAC_RE.find(t)
        if (frac != null) {
            val a = "${frac.groupValues[1]} подгруппа"
            val b = "${frac.groupValues[2]} подгруппа"
            return listOf(a, b).distinct()
        }
        val single = TYPE_SINGLE_RE.find(t)
        if (single != null) {
            val raw = single.groupValues[1].lowercase()
            return listOf(if (raw == "сборная") "Сборная" else "$raw подгруппа")
        }
        val roomMatch = ROOM_SUBGROUP_RE.find(lesson.classroom.trim())
        if (roomMatch != null) {
            return listOf("${roomMatch.groupValues[1]} подгруппа")
        }
        val titleMatch = TITLE_SUBGROUP_RE.find(lesson.title)
        if (titleMatch != null) {
            val inside = titleMatch.groupValues[1].trim()
            val num = Regex("""\b([1-6])\b""").find(inside)?.groupValues?.getOrNull(1)
            return listOf(if (num != null) "$num подгруппа" else inside)
        }
        return emptyList()
    }

    /**
     * Точная подгруппа конкретной пары с учётом недели (числитель/знаменатель для дробей 1/2 и 2/1),
     * номера в начале аудитории («1 348 ГК») и скобок в названии.
     */
    fun subgroupTagOf(lesson: Lesson, overrideWeekKind: String = lesson.weekKind): String {
        val t = lesson.type.trim()
        val frac = TYPE_FRAC_RE.find(t)
        if (frac != null) {
            val chosen = if (overrideWeekKind == "denominator") frac.groupValues[2] else frac.groupValues[1]
            return "$chosen подгруппа"
        }
        val single = TYPE_SINGLE_RE.find(t)
        if (single != null) {
            val raw = single.groupValues[1].lowercase()
            return if (raw == "сборная") "Сборная" else "$raw подгруппа"
        }
        val roomMatch = ROOM_SUBGROUP_RE.find(lesson.classroom.trim())
        if (roomMatch != null) {
            return "${roomMatch.groupValues[1]} подгруппа"
        }
        val titleMatch = TITLE_SUBGROUP_RE.find(lesson.title)
        if (titleMatch != null) {
            val inside = titleMatch.groupValues[1].trim()
            val num = Regex("""\b([1-6])\b""").find(inside)?.groupValues?.getOrNull(1)
            return if (num != null) "$num подгруппа" else inside
        }
        return ""
    }

    fun baseTitleOf(lesson: Lesson): String =
        lesson.title.replace(Regex("""\s*\([^)]*(?:подгр|п/г)\s*[^)]*\)""", RegexOption.IGNORE_CASE), "").trim()

    private fun subgroupSortOrder(tag: String): Int {
        val num = Regex("""^(\d{1,2})\s+подгруппа""").find(tag)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (num != null) return num
        if (tag.equals("Сборная", ignoreCase = true)) return 50
        return 100
    }

    /**
     * Находит ВСЕ предметы с подгруппами для любого факультета ПетрГУ:
     * 1) Предметы с номерными подгруппами (1, 2, 3, 4, сборная), дробями (1/2, 2/1, 2/3, 4/1) и кодами в аудитории («1 348 ГК») —
     *    включая предметы, у которых в текущие 2 недели стоит пара только одной из подгрупп!
     * 2) Многопрофильные группы, где в одно время идут разные профили («Клас. фил.» / «Анг.и гер.яз.»).
     * 3) Параллельные пары одного предмета в один слот без номера подгруппы, различающиеся преподавателем или аудиторией.
     */
    fun subjectsWithSubgroups(bundle: ScheduleBundle): Map<String, List<String>> {
        val allDays = bundle.numerator + bundle.denominator
        val result = linkedMapOf<String, List<String>>()

        // Определяем максимальный номер подгруппы в группе (минимум 2) и параллельные профили направления
        var groupMaxSubgroup = 2
        val collidingProfiles = linkedSetOf<String>()
        for (day in allDays) {
            for (l in day) {
                for (sg in allExplicitSubgroupsOf(l)) {
                    val n = Regex("""^(\d{1,2})\s+подгруппа""").find(sg)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    if (n != null && n in 2..6 && n > groupMaxSubgroup) groupMaxSubgroup = n
                }
            }
            val byTime = day.groupBy { it.startTime }
            for ((_, slot) in byTime) {
                if (slot.size > 1) {
                    val profs = slot.map { singleProfileOf(it) }.filter { it.isNotBlank() }.distinct()
                    if (profs.size > 1) collidingProfiles.addAll(profs)
                }
            }
        }

        if (collidingProfiles.size > 1) {
            result[GROUP_PROFILE_KEY] = collidingProfiles.sorted()
        }

        val map = linkedMapOf<String, MutableMap<String, String>>() // subject -> (tagKey -> hintSurname)
        val hasNumberedTag = mutableSetOf<String>()

        for (day in allDays) {
            for (l in day) {
                val base = baseTitleOf(l)
                val explicitTags = allExplicitSubgroupsOf(l)
                if (explicitTags.isNotEmpty()) {
                    val surname = l.lecturer.trim().substringBefore(" ")
                    val inner = map.getOrPut(base) { mutableMapOf() }
                    for (sg in explicitTags) {
                        if (sg.contains("подгруппа")) hasNumberedTag.add(base)
                        if (surname.isNotBlank() && inner[sg].isNullOrBlank()) inner[sg] = surname
                        else if (!inner.containsKey(sg)) inner[sg] = ""
                    }
                }
            }

            // Параллельные пары одного предмета в один временной слот (по преподавателю или аудитории)
            val bySubjectSlot = day.groupBy { "${it.startTime}|${baseTitleOf(it)}" }
            for ((_, slotLessons) in bySubjectSlot) {
                if (slotLessons.size > 1) {
                    val base = baseTitleOf(slotLessons.first())
                    val inner = map.getOrPut(base) { mutableMapOf() }
                    val allHaveExplicit = slotLessons.all { subgroupTagOf(it).isNotBlank() }
                    if (!allHaveExplicit) {
                        val distinctLects = slotLessons.map { shortLecturerName(it.lecturer) }.filter { it.isNotBlank() }.distinct()
                        val distinctProfs = slotLessons.map { singleProfileOf(it) }.filter { it.isNotBlank() }.distinct()
                        for (sl in slotLessons) {
                            val exp = subgroupTagOf(sl)
                            val tag = when {
                                exp.isNotBlank() -> exp
                                distinctLects.size > 1 && sl.lecturer.isNotBlank() -> "Преп. ${shortLecturerName(sl.lecturer)}"
                                distinctProfs.size > 1 && singleProfileOf(sl).isNotBlank() -> singleProfileOf(sl)
                                sl.cleanClassroom().isNotBlank() -> "Ауд. ${sl.cleanClassroom()}"
                                else -> ""
                            }
                            if (tag.isNotBlank() && !inner.containsKey(tag)) {
                                if (tag.contains("подгруппа")) hasNumberedTag.add(base)
                                val sur = sl.lecturer.trim().substringBefore(" ")
                                inner[tag] = if (tag.startsWith("Преп.")) "" else sur
                            }
                        }
                    }
                }
            }
        }

        // Если у предмета встретилась хотя бы одна номерная подгруппа (даже только «1 подгруппа» в эти 2 недели),
        // дополняем стандартными подгруппами (минимум 1 и 2), чтобы студент другой подгруппы мог выбрать свою!
        for ((subj, inner) in map) {
            if (subj in hasNumberedTag) {
                val maxForSubj = inner.keys.mapNotNull {
                    Regex("""^(\d{1,2})\s+подгруппа""").find(it)?.groupValues?.getOrNull(1)?.toIntOrNull()
                }.maxOrNull()?.coerceAtLeast(2) ?: 2
                // Если предмет явно делится на 2 (или 4 в случае ин.яза), гарантируем наличие всех номеров 1..maxForSubj
                val cap = if (maxForSubj >= 2) maxForSubj else groupMaxSubgroup.coerceAtMost(2)
                for (n in 1..cap) {
                    val key = "$n подгруппа"
                    if (!inner.containsKey(key)) inner[key] = ""
                }
            }
        }

        val sortedSubjects = map.entries
            .filter { (subj, inner) -> inner.size > 1 || subj in hasNumberedTag }
            .sortedBy { it.key }

        for ((subj, inner) in sortedSubjects) {
            val formatted = inner.entries
                .sortedWith(compareBy<Map.Entry<String, String>> { subgroupSortOrder(it.key) }.thenBy { it.key })
                .map { (sg, sur) ->
                    if (sur.isNotBlank() && !sg.contains(sur, ignoreCase = true)) "$sg ($sur)" else sg
                }
            result[subj] = formatted
        }
        return result
    }

    fun subjectLabelForUi(key: String): String =
        if (key == GROUP_PROFILE_KEY) "Профиль / направление группы" else key

    fun filterBySubgroups(
        lessons: List<Lesson>,
        selected: Map<String, String>,
        weekKind: String = "",
    ): List<Lesson> {
        if (selected.isEmpty()) return lessons
        val wantedProfile = selected[GROUP_PROFILE_KEY]?.substringBefore(" (")?.trim().orEmpty()
        // Какие профили реально являются параллельными в этот день
        val parallelProfilesInDay = lessons.groupBy { it.startTime }.values
            .filter { it.size > 1 }
            .flatMap { slot -> slot.map { singleProfileOf(it) }.filter { it.isNotBlank() } }
            .toSet()

        return lessons.filter { l ->
            val wk = weekKind.ifBlank { l.weekKind }
            // 1. Фильтр профиля направления (для многопрофильных групп)
            if (wantedProfile.isNotBlank()) {
                val lp = singleProfileOf(l)
                if (lp.isNotBlank() && !lp.equals(wantedProfile, ignoreCase = true)) {
                    // Скрываем чужой профиль, если пара не общая (singleProfileOf для общих через запятую уже пустой)
                    if (lp in parallelProfilesInDay || lessons.any { singleProfileOf(it).equals(wantedProfile, ignoreCase = true) }) {
                        return@filter false
                    }
                }
            }

            val base = baseTitleOf(l)
            val wantedFull = selected[base] ?: selected[l.title]
            if (wantedFull.isNullOrBlank() || wantedFull == "all") return@filter true
            val wantedKey = wantedFull.substringBefore(" (").trim()

            val sameSlotSameSubj = lessons.filter { it.startTime == l.startTime && baseTitleOf(it) == base }
            val tag = subgroupTagOf(l, wk)

            when {
                // Выбрана подгруппа по преподавателю («Преп. Фамилия И. О.»)
                wantedKey.startsWith("Преп. ", ignoreCase = true) -> {
                    val targetLect = wantedKey.removePrefix("Преп. ").trim()
                    if (sameSlotSameSubj.size > 1) {
                        shortLecturerName(l.lecturer).equals(targetLect, ignoreCase = true)
                    } else if (tag.isNotBlank()) {
                        tag.equals(wantedKey, ignoreCase = true)
                    } else {
                        // Одиночная общая лекция показывается всем
                        true
                    }
                }
                // Выбрана подгруппа по аудитории («Ауд. ...»)
                wantedKey.startsWith("Ауд. ", ignoreCase = true) -> {
                    val targetRoom = wantedKey.removePrefix("Ауд. ").trim()
                    if (sameSlotSameSubj.size > 1) l.cleanClassroom().equals(targetRoom, ignoreCase = true) else true
                }
                // Выбрана номерная подгруппа («1 подгруппа», «2 подгруппа», «Сборная» или профиль)
                else -> {
                    if (tag.isNotBlank()) {
                        tag.equals(wantedKey, ignoreCase = true)
                    } else if (singleProfileOf(l).equals(wantedKey, ignoreCase = true)) {
                        true
                    } else if (sameSlotSameSubj.size > 1 && sameSlotSameSubj.any { subgroupTagOf(it, wk).isNotBlank() }) {
                        // В параллельном слоте у одной пары указан тег, а у другой нет: если соседняя уже совпала с wantedKey, скрываем эту
                        !sameSlotSameSubj.any { it !== l && subgroupTagOf(it, wk).equals(wantedKey, ignoreCase = true) }
                    } else {
                        // Общая лекция / общий семинар без номера подгруппы — показываем всем
                        true
                    }
                }
            }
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
            .commit()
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

        val encoded = URLEncoder.encode(group, "UTF-8").replace("+", "%20")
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
        return activeWeek to filterBySubgroups(days.getOrNull(dayIdx) ?: emptyList(), subgroups, activeWeek)
    }

    fun lessonsFor(
        bundle: ScheduleBundle,
        week: String,
        dayIdx: Int,
        subgroups: Map<String, String> = emptyMap(),
    ): List<Lesson> {
        val days = if (week == "denominator") bundle.denominator else bundle.numerator
        return filterBySubgroups(days.getOrNull(dayIdx.coerceIn(0, 6)) ?: emptyList(), subgroups, week)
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

    // ---------- Расширенная статистика + Глобальные и личные челленджи ----------
    fun computeStats(
        bundle: ScheduleBundle,
        subgroups: Map<String, String>,
        notes: Map<String, LessonNote>,
        attended: Map<String, String>,
        sportTotal: Int,
        sportGoal: Int = DEFAULT_SPORT_GOAL,
        customChallenges: List<ChallengeItem> = emptyList(),
        globalChallenges: List<GlobalChallengeDef> = emptyList(),
        globalProgress: Map<String, Int> = emptyMap(),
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
            val cleanRoom = l.cleanClassroom()
            if (cleanRoom.isNotBlank()) rooms[cleanRoom] = (rooms[cleanRoom] ?: 0) + 1
        }

        val dayTotals = (0..5).map { d -> DAY_NAMES[d] to (numDays[d].size + denDays[d].size) }
        val busiest = dayTotals.maxByOrNull { it.second } ?: ("Понедельник" to 0)
        val lightest = dayTotals.minByOrNull { it.second } ?: ("Суббота" to 0)

        val avgPerWeek = (numAll.size + denAll.size) / 2f
        val deadlinesCount = notes.values.count { it.tag == "deadline" || it.tag == "exam" }
        val attendedLectures = attended.values.count { it.contains("lecture") }
        val attendedEarly = attended.values.count { it.contains("early") }

        val mappedGlobals = globalChallenges.map { g ->
            val curVal = when (g.metric) {
                "attended" -> attended.size
                "lecture" -> attendedLectures
                "early" -> attendedEarly
                "notes" -> notes.size
                "sport" -> sportTotal
                else -> globalProgress[g.id] ?: 0
            }
            ChallengeItem(
                id = g.id,
                title = g.title,
                subtitle = g.subtitle,
                current = curVal,
                target = g.target,
                custom = false,
                isGlobal = true,
                manualSteppable = (g.metric == "manual"),
            )
        }

        val challenges = mappedGlobals + customChallenges + listOf(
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
            numerator = parseWeekArray(json.optJSONArray("numerator"), "numerator"),
            denominator = parseWeekArray(json.optJSONArray("denominator"), "denominator"),
        )
    }

    private fun parseWeekArray(arr: JSONArray?, weekKind: String): List<List<Lesson>> {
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
                            weekKind = weekKind,
                        )
                    )
                }
            }
            days.add(list.sortedBy { it.startTime })
        }
        return days
    }

    private fun httpGetWithMirrors(context: Context?, endpoint: String): String {
        val primaryUrl = "$API/$endpoint"
        val mirrorPath = when {
            endpoint == "week" -> "week.json"
            endpoint == "groups" -> "groups.json"
            endpoint.startsWith("schedule/") -> "${endpoint}.json"
            else -> "$endpoint.json"
        }
        val tsBucket = System.currentTimeMillis() / 300_000L
        val pagesUrl = "$MIRROR_PAGES/$mirrorPath?t=$tsBucket"
        val rawUrl = "$MIRROR_GH/$mirrorPath?t=$tsBucket"

        // 1) Прямой запрос к ПетрГУ в обход VPN через физический интерфейс Wi-Fi / 4G
        val directRes = runCatching {
            val text = DirectNetwork.getTextBypassVpn(context, primaryUrl, timeoutMs = 4500).first.trim()
            if (text.startsWith("{") || text.startsWith("[")) text else null
        }.getOrNull()
        if (directRes != null) return directRes

        // 2) Полное зеркало всех 872 групп на wasy.is-a.dev и GitHub Raw (работает через любой VPN по HTTPS 443)
        var lastErr: Exception? = null
        for (url in listOf(pagesUrl, rawUrl)) {
            try {
                val text = DirectNetwork.getTextCloud(context, url, timeoutMs = 7000).first.trim()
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
