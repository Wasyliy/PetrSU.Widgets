package dev.petrsu.widgets.data

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class AnnouncementItem(
    val id: String,
    val title: String,
    val body: String,
    val level: String = "info", // info | important | update
    val date: String,
    val pinned: Boolean = false,
)

data class TeacherReview(
    val id: String,
    val teacher: String,
    val rating: Int, // 1..5
    val text: String,
    val date: String,
    val author: String = "Студент ПетрГУ",
)

/**
 * Фильтр матов, завуалированной нецензурной лексики и прямых оскорблений.
 */
object ProfanityFilter {
    private val LEET_MAP = mapOf(
        '0' to 'о', 'o' to 'о', 'a' to 'а', '@' to 'а', 'e' to 'е', '3' to 'з',
        'c' to 'с', 'p' to 'р', 'x' to 'х', 'y' to 'у', 'k' to 'к', 'm' to 'м',
        't' to 'т', 'h' to 'н', 'b' to 'в', '6' to 'б', '1' to 'и', 'i' to 'и',
        'ё' to 'е', 'u' to 'у', 'n' to 'п',
    )

    private val BANNED_PATTERNS = listOf(
        Regex("""(?:^|[^а-я])(?:ху[йяеиюё]|хер(?:о|а|н|ь|$)|пизд|бля(?:д|т|х|$|\s)|еб(?:а|у|и|л|н|т|ш)|ёб|наеб|заеб|уеб|проеб|отъеб|съеб|поеб|сук[аи]|сучк|мудак|мудил|пидор|пидар|педик|гандон|гондон|шлюх|шалав|мраз|твар[ьи]|урод|дебил|даун|идиот|кретин|тупиц|долбоеб|долбаеб|чмо|лох(?:и|а|о|$)|хуес|залуп|сран|говн|дерьм|жоп)""", RegexOption.IGNORE_CASE),
        Regex("""\b(?:fuck|shit|bitch|asshole|cunt|whore|bastard|idiot|moron|retard)\b""", RegexOption.IGNORE_CASE),
    )

    fun normalize(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.lowercase()) {
            sb.append(LEET_MAP[ch] ?: ch)
        }
        // Схлопываем разделители между одиночными буквами вида «х.у.й» или «б л я»
        val collapsed = sb.toString()
            .replace(Regex("""([а-я])[\s._\-*]+(?=[а-я](?:[\s._\-*]|$))"""), "$1")
            .replace(Regex("""([а-я])\1{2,}"""), "$1$1")
        return sb.toString() + " " + collapsed
    }

    fun containsProfanity(text: String): Boolean {
        if (text.isBlank()) return false
        val norm = normalize(text)
        return BANNED_PATTERNS.any { it.containsMatchIn(norm) }
    }

    fun sanitize(text: String): String {
        if (!containsProfanity(text)) return text
        return "[Комментарий скрыт фильтром модерации]"
    }
}

object CommunityRepository {
    private const val PREFS = "petrsu_community_v1"
    private const val ADMIN_PREFS = "petrsu_admin_secret_v1"
    private const val REPO = "Wasyliy/PetrSU.Widgets"
    private const val ANN_PAGES = "https://wasy.is-a.dev/PetrSU.Widgets/api/announcements.json"
    private const val ANN_RAW = "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api/announcements.json"
    private const val REVIEWS_PAGES = "https://wasy.is-a.dev/PetrSU.Widgets/api/teacher-reviews.json"
    private const val REVIEWS_RAW = "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api/teacher-reviews.json"

    // ---------- Объявления (с сохранением локально созданных и удалённых) ----------
    private fun getLocalDrafts(context: Context): List<AnnouncementItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("ann_local_drafts", "[]") ?: "[]"
        return parseAnnouncements(raw)
    }

    private fun saveLocalDrafts(context: Context, list: List<AnnouncementItem>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("ann_local_drafts", serializeAnnouncements(list))
            .apply()
    }

    private fun getDeletedIds(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet("ann_deleted_ids", emptySet()) ?: emptySet()

    fun getCachedAnnouncements(context: Context): List<AnnouncementItem> {
        val remoteRaw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("ann_json", "[]") ?: "[]"
        val deleted = getDeletedIds(context)
        val merged = linkedMapOf<String, AnnouncementItem>()
        for (a in getLocalDrafts(context)) if (a.id !in deleted) merged[a.id] = a
        for (a in parseAnnouncements(remoteRaw)) if (a.id !in deleted && !merged.containsKey(a.id)) merged[a.id] = a
        return merged.values.sortedWith(compareByDescending<AnnouncementItem> { it.pinned }.thenByDescending { it.id })
    }

    fun addLocalAnnouncement(context: Context, item: AnnouncementItem): List<AnnouncementItem> {
        val drafts = listOf(item) + getLocalDrafts(context).filterNot { it.id == item.id }
        saveLocalDrafts(context, drafts)
        return getCachedAnnouncements(context)
    }

    fun deleteLocalAnnouncement(context: Context, id: String): List<AnnouncementItem> {
        val drafts = getLocalDrafts(context).filterNot { it.id == id }
        saveLocalDrafts(context, drafts)
        val deleted = getDeletedIds(context) + id
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet("ann_deleted_ids", deleted).apply()
        return getCachedAnnouncements(context)
    }

    fun fetchAnnouncements(context: Context): List<AnnouncementItem> {
        val candidates = listOf(ANN_RAW, ANN_PAGES)
        for (url in candidates) {
            val res = runCatching { DirectNetwork.getTextBypassVpn(context, "$url?t=${System.currentTimeMillis() / 30000}", timeoutMs = 6000).first.trim() }.getOrNull()
            if (res != null && res.startsWith("[")) {
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("ann_json", res).apply()
                break
            }
        }
        return getCachedAnnouncements(context)
    }

    fun deleteReview(context: Context, id: String): List<TeacherReview> {
        val next = getCachedReviews(context).filterNot { it.id == id }
        saveReviews(context, next)
        return next
    }

    fun clearAllCaches(context: Context) {
        context.getSharedPreferences("petrsu_widgets_prefs", Context.MODE_PRIVATE).edit()
            .remove("cached_week")
            .apply()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("ann_json")
            .remove("ann_deleted_ids")
            .apply()
    }

    fun checkMirrorsHealth(context: Context): List<Pair<String, String>> {
        val targets = listOf(
            "ПетрГУ API (egipti)" to "https://petrsu.egipti.com/api/v2/week",
            "GitHub Pages (is-a.dev)" to "https://wasy.is-a.dev/PetrSU.Widgets/api/week.json",
            "GitHub Raw CDN" to "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api/week.json",
        )
        return targets.map { (name, url) ->
            val t0 = System.currentTimeMillis()
            val ok = runCatching { DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 4500).first.contains("{") }.getOrDefault(false)
            val ms = System.currentTimeMillis() - t0
            name to if (ok) "OK (${ms} мс)" else "Недоступно"
        }
    }

    private fun parseAnnouncements(raw: String): List<AnnouncementItem> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val title = o.optString("title", "").trim()
            val body = o.optString("body", "").trim()
            if (title.isBlank() && body.isBlank()) return@mapNotNull null
            AnnouncementItem(
                id = o.optString("id", "ann_$i"),
                title = title,
                body = body,
                level = o.optString("level", "info"),
                date = o.optString("date", ""),
                pinned = o.optBoolean("pinned", false),
            )
        }.sortedWith(compareByDescending<AnnouncementItem> { it.pinned }.thenByDescending { it.id })
    }.getOrDefault(emptyList())

    fun saveLocalAnnouncements(context: Context, list: List<AnnouncementItem>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("ann_json", serializeAnnouncements(list))
            .apply()
    }

    fun serializeAnnouncements(list: List<AnnouncementItem>): String {
        val arr = JSONArray()
        for (a in list) {
            arr.put(
                JSONObject()
                    .put("id", a.id)
                    .put("title", a.title)
                    .put("body", a.body)
                    .put("level", a.level)
                    .put("date", a.date)
                    .put("pinned", a.pinned)
            )
        }
        return arr.toString(2)
    }

    // ---------- Админ-токен (хранится только локально на телефоне админа 2621142) ----------
    fun getAdminToken(context: Context): String =
        context.getSharedPreferences(ADMIN_PREFS, Context.MODE_PRIVATE).getString("gh_pat", "") ?: ""

    fun saveAdminToken(context: Context, token: String) {
        context.getSharedPreferences(ADMIN_PREFS, Context.MODE_PRIVATE).edit().putString("gh_pat", token.trim()).apply()
    }

    /**
     * Публикует объявления в docs/api/announcements.json репозитория через GitHub Contents API,
     * чтобы их мгновенно получили все пользователи Android и Web-версии.
     */
    fun publishAnnouncementsToGitHub(context: Context, list: List<AnnouncementItem>): Result<String> {
        if (!IaisClient.isAdmin(context)) return Result.failure(SecurityException("Доступ только для администратора"))
        val token = getAdminToken(context)
        if (token.isBlank()) return Result.failure(IllegalStateException("Укажите GitHub Token в настройках админки"))

        return runCatching {
            val apiUrl = "https://api.github.com/repos/$REPO/contents/docs/api/announcements.json"
            // 1. Получаем текущий sha файла
            var sha: String? = null
            runCatching {
                val getConn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000; readTimeout = 8000
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "PetrSU-Widgets-Admin")
                }
                if (getConn.responseCode == 200) {
                    val txt = getConn.inputStream.bufferedReader().use { it.readText() }
                    sha = JSONObject(txt).optString("sha", "").ifBlank { null }
                }
            }

            // 2. Отправляем PUT
            val jsonStr = serializeAnnouncements(list)
            val b64 = Base64.encodeToString(jsonStr.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val payload = JSONObject()
                .put("message", "admin: update announcements")
                .put("content", b64)
            if (sha != null) payload.put("sha", sha)

            val putConn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                doOutput = true
                connectTimeout = 10000; readTimeout = 10000
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", "PetrSU-Widgets-Admin")
            }
            OutputStreamWriter(putConn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
            val code = putConn.responseCode
            if (code !in 200..299) {
                val err = putConn.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $code"
                throw IllegalStateException("GitHub API $code: ${err.take(120)}")
            }
            saveLocalAnnouncements(context, list)
            saveLocalDrafts(context, emptyList())
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("ann_deleted_ids").apply()
            "Опубликовано для всех пользователей!"
        }
    }

    // ---------- Отзывы о преподавателях ----------
    fun getCachedReviews(context: Context): List<TeacherReview> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("reviews_json", "[]") ?: "[]"
        return parseReviews(raw)
    }

    fun fetchReviews(context: Context): List<TeacherReview> {
        val local = getCachedReviews(context)
        val merged = linkedMapOf<String, TeacherReview>()
        for (r in local) merged[r.id] = r

        // 1. Статическое зеркало отзывов
        for (url in listOf(REVIEWS_RAW, REVIEWS_PAGES)) {
            val res = runCatching { DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 5500).first.trim() }.getOrNull()
            if (res != null && res.startsWith("[")) {
                for (r in parseReviews(res)) merged[r.id] = r
                break
            }
        }

        // 2. Публичные одобренные отзывы из GitHub Issues (label=teacher-review)
        runCatching {
            val url = "https://api.github.com/repos/$REPO/issues?labels=teacher-review&state=open&per_page=50"
            val txt = DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 6000).first.trim()
            if (txt.startsWith("[")) {
                val arr = JSONArray(txt)
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val teacher = o.optString("title", "").removePrefix("[Отзыв]").trim()
                    val body = o.optString("body", "").trim()
                    if (teacher.isBlank() || body.isBlank() || ProfanityFilter.containsProfanity(body)) continue
                    val rating = Regex("""Оценка:\s*([1-5])""").find(body)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 5
                    val cleanBody = body.replace(Regex("""Оценка:\s*[1-5]\s*/?\s*5?\s*"""), "").trim()
                    val date = o.optString("created_at", "").take(10)
                    val id = "gh_${o.optInt("number", i)}"
                    merged[id] = TeacherReview(id, teacher, rating, cleanBody, date)
                }
            }
        }

        val out = merged.values.sortedByDescending { it.date }
        saveReviews(context, out)
        return out
    }

    fun addLocalReview(context: Context, teacher: String, rating: Int, text: String): Result<List<TeacherReview>> {
        val cleanTeacher = teacher.trim()
        val cleanText = text.trim()
        if (cleanTeacher.isBlank()) return Result.failure(IllegalArgumentException("Выберите преподавателя"))
        if (cleanText.length < 4) return Result.failure(IllegalArgumentException("Слишком короткий комментарий"))
        if (ProfanityFilter.containsProfanity(cleanText) || ProfanityFilter.containsProfanity(cleanTeacher)) {
            return Result.failure(IllegalArgumentException("Комментарий отклонён: запрещены мат и оскорбления"))
        }
        val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        val item = TeacherReview(
            id = "loc_${System.currentTimeMillis()}",
            teacher = cleanTeacher,
            rating = rating.coerceIn(1, 5),
            text = cleanText,
            date = now,
        )
        val next = listOf(item) + getCachedReviews(context)
        saveReviews(context, next)
        return Result.success(next)
    }

    private fun parseReviews(raw: String): List<TeacherReview> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val text = o.optString("text", "").trim()
            if (text.isBlank() || ProfanityFilter.containsProfanity(text)) return@mapNotNull null
            TeacherReview(
                id = o.optString("id", "r_$i"),
                teacher = o.optString("teacher", ""),
                rating = o.optInt("rating", 5).coerceIn(1, 5),
                text = text,
                date = o.optString("date", ""),
                author = o.optString("author", "Студент ПетрГУ"),
            )
        }
    }.getOrDefault(emptyList())

    private fun saveReviews(context: Context, list: List<TeacherReview>) {
        val arr = JSONArray()
        for (r in list) {
            arr.put(
                JSONObject()
                    .put("id", r.id).put("teacher", r.teacher).put("rating", r.rating)
                    .put("text", r.text).put("date", r.date).put("author", r.author)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("reviews_json", arr.toString()).apply()
    }
}
