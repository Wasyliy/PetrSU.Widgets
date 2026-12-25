package dev.petrsu.widgets.data

import android.content.Context
import android.webkit.CookieManager
import org.json.JSONArray
import org.json.JSONObject

data class SportSummary(
    val normatives: Int,
    val hikes: Int,
    val extra: Int,
    val other: Int,
    val total: Int,
)

data class GradeItem(
    val subject: String,
    val grade: String,
    val kind: String,
)

data class NotificationItem(
    val subject: String,
    val date: String,
    val text: String,
)

data class IaisData(
    val connected: Boolean,
    val sport: SportSummary?,
    val grades: List<GradeItem>,
    val notifications: List<NotificationItem>,
    val staleNotice: String? = null,
)

object IaisClient {
    private const val PREFS = "petrsu_iais_persistent_v2"
    private const val STUDENT = "https://student.petrsu.ru"
    private const val ADMIN_LOGIN = "2621142"

    fun getStudentLogin(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("student_login", "") ?: ""

    fun saveStudentLogin(context: Context, login: String) {
        val clean = login.trim().substringBefore("@")
        if (clean.isNotBlank()) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("student_login", clean)
                .apply()
        }
    }

    fun isAdmin(context: Context): Boolean =
        isLoggedIn(context) && getStudentLogin(context) == ADMIN_LOGIN

    fun getCachedSportTotal(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("sport_total", 0)

    fun saveWebViewCookies(context: Context) {
        val cm = CookieManager.getInstance()
        cm.flush()
        val cookie = cm.getCookie(STUDENT) ?: ""
        if (cookie.isNotBlank()) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("cookie_backup", cookie)
                .putBoolean("ever_logged_in", true)
                .apply()
        }
    }

    fun restoreCookiesIfNeeded(context: Context): String {
        val cm = CookieManager.getInstance()
        val live = cm.getCookie(STUDENT) ?: ""
        val backup = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("cookie_backup", "") ?: ""
        if (live.isNotBlank()) {
            if (live != backup) {
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString("cookie_backup", live)
                    .putBoolean("ever_logged_in", true)
                    .apply()
            }
            return live
        }
        if (backup.isNotBlank()) {
            for (part in backup.split(";")) {
                val trimmed = part.trim()
                if (trimmed.contains("=")) cm.setCookie(STUDENT, trimmed)
            }
            cm.flush()
            return backup
        }
        return ""
    }

    fun isLoggedIn(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getBoolean("ever_logged_in", false) || restoreCookiesIfNeeded(context).isNotBlank()
    }

    fun clearSession(context: Context) {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun getCachedData(context: Context): IaisData {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val connected = isLoggedIn(context)
        val sport = if (p.contains("sport_total")) {
            SportSummary(
                normatives = p.getInt("sport_norm", 0),
                hikes = p.getInt("sport_hikes", 0),
                extra = p.getInt("sport_extra", 0),
                other = p.getInt("sport_other", 0),
                total = p.getInt("sport_total", 0),
            )
        } else null

        val grades = runCatching {
            val arr = JSONArray(p.getString("grades_json", "[]") ?: "[]")
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                GradeItem(o.optString("s"), o.optString("g"), o.optString("k"))
            }
        }.getOrDefault(emptyList())

        val notifs = runCatching {
            val arr = JSONArray(p.getString("notifs_json", "[]") ?: "[]")
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                NotificationItem(
                    cleanNotifText(o.optString("sub", "")),
                    o.optString("d", "").trim(),
                    cleanNotifText(o.optString("t", "")),
                )
            }
        }.getOrDefault(emptyList())

        return IaisData(connected = connected, sport = sport, grades = grades, notifications = notifs)
    }

    private fun absorbSetCookies(context: Context, setCookies: List<String>) {
        if (setCookies.isEmpty()) return
        val cm = CookieManager.getInstance()
        for (sc in setCookies) cm.setCookie(STUDENT, sc)
        cm.flush()
        saveWebViewCookies(context)
    }

    fun fetchAll(context: Context): IaisData {
        val cached = getCachedData(context)
        val cookie = restoreCookiesIfNeeded(context)
        if (cookie.isBlank()) return cached.copy(connected = false)

        val sportResp = runCatching {
            DirectNetwork.getTextBypassVpn(context, "$STUDENT/profile/sport", mapOf("Cookie" to cookie), 10000)
        }.getOrNull()

        if (sportResp == null) {
            return cached.copy(connected = true, staleNotice = "Нет ответа от student.petrsu.ru — показаны сохранённые данные")
        }

        val (sportHtml, setCookies1) = sportResp
        absorbSetCookies(context, setCookies1)

        if (sportHtml.contains("kc-form-login")) {
            return cached.copy(connected = true, staleNotice = "Сессия ПетрГУ требует обновления — нажмите «Обновить вход»")
        }

        val freshCookie = restoreCookiesIfNeeded(context)
        detectAndSaveLoginFromHtml(context, sportHtml)
        if (getStudentLogin(context).isBlank()) {
            val profileResp = runCatching {
                DirectNetwork.getTextBypassVpn(context, "$STUDENT/profile", mapOf("Cookie" to freshCookie), 8000)
            }.getOrNull()
            profileResp?.second?.let { absorbSetCookies(context, it) }
            profileResp?.first?.let { detectAndSaveLoginFromHtml(context, it) }
        }
        val sport = parseSportSummary(sportHtml) ?: cached.sport

        val rbResp = runCatching {
            DirectNetwork.getTextBypassVpn(context, "$STUDENT/profile/recordbook", mapOf("Cookie" to freshCookie), 10000)
        }.getOrNull()
        rbResp?.second?.let { absorbSetCookies(context, it) }
        val grades = rbResp?.first?.let { parseGrades(it) }?.takeIf { it.isNotEmpty() } ?: cached.grades

        val notifResp = runCatching {
            DirectNetwork.getTextBypassVpn(context, "$STUDENT/profile/notification", mapOf("Cookie" to freshCookie), 10000)
        }.getOrNull()
        notifResp?.second?.let { absorbSetCookies(context, it) }
        val notifs = notifResp?.first?.let { parseNotifications(it) } ?: cached.notifications

        val ed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (sport != null) {
            ed.putInt("sport_norm", sport.normatives)
                .putInt("sport_hikes", sport.hikes)
                .putInt("sport_extra", sport.extra)
                .putInt("sport_other", sport.other)
                .putInt("sport_total", sport.total)
        }
        val gArr = JSONArray()
        for (g in grades) gArr.put(JSONObject().put("s", g.subject).put("g", g.grade).put("k", g.kind))
        ed.putString("grades_json", gArr.toString())

        val nArr = JSONArray()
        for (n in notifs) nArr.put(JSONObject().put("sub", n.subject).put("d", n.date).put("t", n.text))
        ed.putString("notifs_json", nArr.toString())
        ed.apply()

        return IaisData(connected = true, sport = sport, grades = grades, notifications = notifs, staleNotice = null)
    }

    fun parseSportSummary(html: String): SportSummary? {
        val text = stripTags(html)
        fun grab(re: Regex): Int? = re.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val norm = grab(Regex("""Нормативы\s*:\s*(\d+)""", RegexOption.IGNORE_CASE))
        val hikes = grab(Regex("""Походы\s*:\s*(\d+)""", RegexOption.IGNORE_CASE))
        val extra = grab(Regex("""Дополнительные\s+занятия\s*:\s*(\d+)""", RegexOption.IGNORE_CASE))
        val other = grab(Regex("""Прочая\s+активность\s*:\s*(\d+)""", RegexOption.IGNORE_CASE))
        val total = grab(Regex("""Всего\s*:\s*(\d+)""", RegexOption.IGNORE_CASE))
        if (norm == null && hikes == null && extra == null && other == null && total == null) return null
        val n = norm ?: 0; val h = hikes ?: 0; val e = extra ?: 0; val o = other ?: 0
        return SportSummary(n, h, e, o, total ?: (n + h + e + o))
    }

    // Извлекаем предмет/заголовок, дату и текст уведомления без потери предмета (th + td + заголовки карточек)
    fun parseNotifications(html: String): List<NotificationItem> {
        val clean = html
            .replace(Regex("""<nav[\s\S]*?</nav>""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""<aside[\s\S]*?</aside>""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""<header[\s\S]*?</header>""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""<footer[\s\S]*?</footer>""", RegexOption.IGNORE_CASE), " ")
        val out = mutableListOf<NotificationItem>()
        val seen = mutableSetOf<String>()

        val trRe = Regex("""<tr[^>]*>([\s\S]*?)</tr>""", RegexOption.IGNORE_CASE)
        val cellRe = Regex("""<t[dh][^>]*>([\s\S]*?)</t[dh]>""", RegexOption.IGNORE_CASE)
        val dateRe = Regex("""\d{2}\.\d{2}\.\d{2,4}(?:\s+\d{2}:\d{2})?""")

        for (tr in trRe.findAll(clean)) {
            val rawCells = cellRe.findAll(tr.groupValues[1]).map { it.groupValues[1] }.toList()
            val cells = rawCells.map { stripTags(it) }.filter { it.isNotBlank() }
            if (cells.isEmpty()) continue
            // Пропускаем шапку таблицы
            if (cells.all { Regex("""^(дата|сообщение|уведомление|предмет|дисциплина|тема|статус|№)$""", RegexOption.IGNORE_CASE).matches(it) }) continue

            val d = cells.firstOrNull { dateRe.containsMatchIn(it) } ?: ""
            val rest = cells.filter { it != d }
            if (rest.isEmpty()) continue

            val subject: String
            val body: String
            if (rest.size >= 2) {
                subject = cleanNotifText(rest[0])
                body = cleanNotifText(rest.drop(1).joinToString(" · "))
            } else {
                // Ищем выделенный предмет внутри <b>, <strong>, <h4>-<h6> или <a>
                val boldMatch = Regex("""<(?:b|strong|h[3-6]|a)[^>]*>([\s\S]{3,140}?)</(?:b|strong|h[3-6]|a)>""", RegexOption.IGNORE_CASE)
                    .find(rawCells.joinToString(" "))
                val boldText = boldMatch?.groupValues?.getOrNull(1)?.let { cleanNotifText(stripTags(it)) } ?: ""
                if (boldText.length >= 3 && boldText != cleanNotifText(rest[0])) {
                    subject = boldText
                    body = cleanNotifText(rest[0].replace(boldText, "")).ifBlank { cleanNotifText(rest[0]) }
                } else {
                    subject = ""
                    body = cleanNotifText(rest[0])
                }
            }
            if ((subject + body).length < 4 || Regex("""куратор""", RegexOption.IGNORE_CASE).containsMatchIn(subject + body)) continue
            if (seen.add("$d|$subject|$body".lowercase())) out.add(NotificationItem(subject, d, body))
        }

        if (out.isEmpty()) {
            val cardRe = Regex("""<(?:div|li|article)[^>]*class="[^"]*(?:alert|notification|list-group-item|panel|card|message)[^"]*"[^>]*>([\s\S]{10,1600}?)</(?:div|li|article)>""", RegexOption.IGNORE_CASE)
            for (m in cardRe.findAll(clean)) {
                val chunk = m.groupValues[1]
                val txt = stripTags(chunk)
                if (txt.length < 6 || Regex("""куратор|меню|навигация""", RegexOption.IGNORE_CASE).containsMatchIn(txt)) continue
                val d = dateRe.find(txt)?.value ?: ""
                val titleMatch = Regex("""<(?:h[2-6]|b|strong|div[^>]*class="[^"]*(?:heading|header|title)[^"]*")[^>]*>([\s\S]{3,140}?)</""", RegexOption.IGNORE_CASE).find(chunk)
                val subj = titleMatch?.groupValues?.getOrNull(1)?.let { cleanNotifText(stripTags(it)) } ?: ""
                var body = if (d.isNotBlank()) txt.replace(d, "") else txt
                if (subj.isNotBlank() && body.length > subj.length + 4) body = body.replace(subj, "")
                body = cleanNotifText(body).ifBlank { cleanNotifText(txt) }
                if (seen.add("$d|$subj|$body".lowercase())) out.add(NotificationItem(subj, d, body))
            }
        }
        return out.take(50)
    }

    fun cleanNotifText(raw: String): String = raw
        .replace(Regex("""^[\s,.;:·\-–—•/\\|]+"""), "")
        .replace(Regex("""\s+,\s*"""), ", ")
        .replace(Regex("""\s{2,}"""), " ")
        .trim()

    private fun detectAndSaveLoginFromHtml(context: Context, html: String) {
        // 1) Прямое совпадение логина / email вида 2621142@petrsu.ru или 2621142@cs.petrsu.ru
        val emailMatch = Regex("""\b(\d{6,9})@(?:[a-z0-9.-]+\.)?petrsu\.ru\b""", RegexOption.IGNORE_CASE).find(html)
        if (emailMatch != null) {
            saveStudentLogin(context, emailMatch.groupValues[1])
            return
        }
        // 2) Поле «Логин» / «Номер зачётной книжки» / «Студенческий» в профиле ИАИС
        val fieldMatch = Regex("""(?:логин|login|username|учётная\s+запись)[^0-9]{0,40}(\d{6,9})\b""", RegexOption.IGNORE_CASE).find(html)
        if (fieldMatch != null) {
            saveStudentLogin(context, fieldMatch.groupValues[1])
            return
        }
        // 3) Точное присутствие ID администратора в авторизованной странице профиля
        if (Regex("""\b$ADMIN_LOGIN\b""").containsMatchIn(html)) {
            saveStudentLogin(context, ADMIN_LOGIN)
        }
    }

    private fun parseGrades(html: String): List<GradeItem> {
        val out = mutableListOf<GradeItem>()
        val seen = mutableSetOf<String>()
        val tableRe = Regex("""<table[\s\S]*?</table>""", RegexOption.IGNORE_CASE)
        val trRe = Regex("""<tr[^>]*>([\s\S]*?)</tr>""", RegexOption.IGNORE_CASE)
        val cellRe = Regex("""<t[dh][^>]*>([\s\S]*?)</t[dh]>""", RegexOption.IGNORE_CASE)
        for (tm in tableRe.findAll(html)) {
            val trs = trRe.findAll(tm.value).map { it.groupValues[1] }.toList()
            if (trs.size < 2) continue
            val headers = cellRe.findAll(trs[0]).map { stripTags(it.groupValues[1]).lowercase() }.toList()
            val iSubj = headers.indexOfFirst { Regex("""дисциплин|предмет|наименован""").containsMatchIn(it) }
            val iGrade = headers.indexOfFirst { Regex("""оценк|балл|итог|результат""").containsMatchIn(it) }
            val iKind = headers.indexOfFirst { Regex("""форма|вид|тип""").containsMatchIn(it) }
            if (iSubj < 0 || iGrade < 0) continue
            for (tr in trs.drop(1)) {
                val cells = cellRe.findAll(tr).map { stripTags(it.groupValues[1]) }.toList()
                val subj = cells.getOrNull(iSubj)?.trim() ?: ""
                val grade = cells.getOrNull(iGrade)?.trim() ?: ""
                if (subj.isBlank() || grade.isBlank()) continue
                val kind = if (iKind >= 0) cells.getOrNull(iKind)?.trim() ?: "" else ""
                if (seen.add("$subj|$grade".lowercase())) out.add(GradeItem(subj, grade, kind.ifBlank { "Аттестация" }))
            }
        }
        return out
    }

    private fun stripTags(html: String): String = html
        .replace(Regex("""<script[\s\S]*?</script>""", RegexOption.IGNORE_CASE), " ")
        .replace(Regex("""<style[\s\S]*?</style>""", RegexOption.IGNORE_CASE), " ")
        .replace(Regex("""<[^>]+>"""), " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace(Regex("""\s+"""), " ")
        .trim()
}
