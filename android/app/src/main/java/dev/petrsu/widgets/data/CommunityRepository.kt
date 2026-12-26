package dev.petrsu.widgets.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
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

data class GlobalChallengeDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val target: Int,
    val metric: String = "manual", // manual | attended | lecture | early | notes | sport
    val date: String = "",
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
    private const val GLOBAL_CH_PROGRESS_PREFS = "petrsu_global_ch_progress_v1"

    private const val DEFAULT_API_BASE = "https://wasy.duckdns.org:9443/petrsu-api"
    private const val CONFIG_IS_A_DEV = "https://wasy.is-a.dev/petrsu-api/config.json"

    private val ANN_MIRRORS = listOf(
        "https://wasy.is-a.dev/petrsu-api/announcements.json",
        "https://wasy.is-a.dev/PetrSU.Widgets/api/announcements.json",
        "https://raw.githubusercontent.com/Wasyliy/Wasyliy.github.io/main/petrsu-api/announcements.json",
        "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api/announcements.json",
    )
    private val REVIEWS_MIRRORS = listOf(
        "https://wasy.is-a.dev/petrsu-api/teacher-reviews.json",
        "https://wasy.is-a.dev/PetrSU.Widgets/api/teacher-reviews.json",
        "https://raw.githubusercontent.com/Wasyliy/Wasyliy.github.io/main/petrsu-api/teacher-reviews.json",
        "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api/teacher-reviews.json",
    )
    private val CHALLENGES_MIRRORS = listOf(
        "https://wasy.is-a.dev/petrsu-api/challenges.json",
        "https://wasy.is-a.dev/PetrSU.Widgets/api/challenges.json",
        "https://raw.githubusercontent.com/Wasyliy/Wasyliy.github.io/main/petrsu-api/challenges.json",
        "https://raw.githubusercontent.com/Wasyliy/PetrSU.Widgets/main/docs/api/challenges.json",
    )

    private fun resolveApiBase(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lastCheck = prefs.getLong("cfg_ts", 0L)
        val cached = prefs.getString("api_base", DEFAULT_API_BASE) ?: DEFAULT_API_BASE
        if (System.currentTimeMillis() - lastCheck < 3_600_000L) return cached
        val remote = runCatching {
            val txt = DirectNetwork.getTextBypassVpn(context, CONFIG_IS_A_DEV, timeoutMs = 3500).first
            JSONObject(txt).optString("apiBase", "").trim().removeSuffix("/")
        }.getOrNull()
        val chosen = if (!remote.isNullOrBlank() && remote.startsWith("https://")) remote else cached
        prefs.edit().putString("api_base", chosen).putLong("cfg_ts", System.currentTimeMillis()).apply()
        return chosen
    }

    private fun adminHeaders(context: Context): Map<String, String> {
        val out = mutableMapOf<String, String>()
        val key = getAdminToken(context).trim()
        if (key.isNotBlank()) {
            out["X-Admin-Key"] = key
            out["X-Admin-Token"] = key
        }
        val cookie = runCatching { IaisClient.restoreCookiesIfNeeded(context) }.getOrDefault("")
        if (cookie.isNotBlank()) {
            out["X-Iais-Cookie"] = cookie
        }
        return out
    }

    // ---------- Админ-ключ (опционален, если выполнен вход в ИАИС 2621142) ----------
    fun getAdminToken(context: Context): String =
        context.getSharedPreferences(ADMIN_PREFS, Context.MODE_PRIVATE).getString("gh_pat", "") ?: ""

    fun saveAdminToken(context: Context, token: String) {
        context.getSharedPreferences(ADMIN_PREFS, Context.MODE_PRIVATE).edit().putString("gh_pat", token.trim()).apply()
    }

    // ---------- Объявления ----------
    fun getCachedAnnouncements(context: Context): List<AnnouncementItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("ann_json", "[]") ?: "[]"
        return parseAnnouncements(raw)
    }

    fun fetchAnnouncements(context: Context): List<AnnouncementItem> {
        val base = resolveApiBase(context)
        val candidates = listOf("$base/announcements") + ANN_MIRRORS.map { "$it?t=${System.currentTimeMillis() / 30000}" }
        for (url in candidates) {
            val res = runCatching { DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 5500).first.trim() }.getOrNull()
            if (res != null && res.startsWith("[")) {
                val parsed = parseAnnouncements(res)
                saveAnnouncementsCache(context, parsed)
                return parsed
            }
        }
        return getCachedAnnouncements(context)
    }

    fun publishAnnouncement(context: Context, item: AnnouncementItem): Result<List<AnnouncementItem>> {
        if (!IaisClient.isAdmin(context)) return Result.failure(SecurityException("Доступ только для администратора"))
        return runCatching {
            val base = resolveApiBase(context)
            val payload = JSONObject()
                .put("id", item.id)
                .put("title", item.title)
                .put("body", item.body)
                .put("level", item.level)
                .put("date", item.date)
                .put("pinned", item.pinned)
                .toString()
            val resp = DirectNetwork.postJsonWithFallback(context, "$base/announcements", payload, adminHeaders(context), 9000)
            val arr = JSONObject(resp).optJSONArray("announcements")
            val updated = if (arr != null) parseAnnouncements(arr.toString()) else (listOf(item) + getCachedAnnouncements(context))
            saveAnnouncementsCache(context, updated)
            updated
        }
    }

    fun deleteAnnouncementRemote(context: Context, id: String): Result<List<AnnouncementItem>> {
        if (!IaisClient.isAdmin(context)) return Result.failure(SecurityException("Доступ только для администратора"))
        return runCatching {
            val base = resolveApiBase(context)
            val payload = JSONObject().put("id", id).toString()
            val resp = DirectNetwork.postJsonWithFallback(context, "$base/announcements/delete", payload, adminHeaders(context), 9000)
            val arr = JSONObject(resp).optJSONArray("announcements")
            val updated = if (arr != null) parseAnnouncements(arr.toString()) else getCachedAnnouncements(context).filterNot { it.id == id }
            saveAnnouncementsCache(context, updated)
            updated
        }
    }

    private fun saveAnnouncementsCache(context: Context, list: List<AnnouncementItem>) {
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

    // ---------- Отзывы о преподавателях (публичные для всех пользователей) ----------
    fun getCachedReviews(context: Context): List<TeacherReview> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("reviews_json", "[]") ?: "[]"
        return parseReviews(raw)
    }

    private fun getPendingLocalReviews(context: Context): List<TeacherReview> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("reviews_pending_json", "[]") ?: "[]"
        return parseReviews(raw)
    }

    private fun savePendingLocalReviews(context: Context, list: List<TeacherReview>) {
        val arr = JSONArray()
        for (r in list) {
            arr.put(JSONObject().put("id", r.id).put("teacher", r.teacher).put("rating", r.rating).put("text", r.text).put("date", r.date).put("author", r.author))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("reviews_pending_json", arr.toString()).apply()
    }

    fun fetchReviews(context: Context): List<TeacherReview> {
        val base = resolveApiBase(context)

        // Если были офлайн-отзывы (или старые локальные loc_*), досылаем их на сервер
        val oldLocals = getCachedReviews(context).filter { it.id.startsWith("loc_") }
        val pending = (getPendingLocalReviews(context) + oldLocals).distinctBy { "${it.teacher.lowercase()}|${it.text.lowercase()}" }
        if (pending.isNotEmpty()) {
            val stillPending = mutableListOf<TeacherReview>()
            for (p in pending) {
                val ok = runCatching {
                    val payload = JSONObject().put("teacher", p.teacher).put("rating", p.rating).put("text", p.text).put("author", p.author).toString()
                    DirectNetwork.postJsonWithFallback(context, "$base/reviews", payload, timeoutMs = 6000)
                    true
                }.getOrDefault(false)
                if (!ok) stillPending.add(p)
            }
            savePendingLocalReviews(context, stillPending)
        }

        val candidates = listOf("$base/reviews") + REVIEWS_MIRRORS.map { "$it?t=${System.currentTimeMillis() / 30000}" }
        for (url in candidates) {
            val res = runCatching { DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 5500).first.trim() }.getOrNull()
            if (res != null && res.startsWith("[")) {
                val remote = parseReviews(res)
                val merged = (getPendingLocalReviews(context) + remote).distinctBy { "${it.teacher.lowercase()}|${it.text.lowercase()}" }
                saveReviews(context, merged)
                return merged
            }
        }
        return getCachedReviews(context)
    }

    fun submitReview(context: Context, teacher: String, rating: Int, text: String): Result<List<TeacherReview>> {
        val cleanTeacher = teacher.trim()
        val cleanText = text.trim()
        if (cleanTeacher.length < 3) return Result.failure(IllegalArgumentException("Выберите преподавателя"))
        if (cleanText.length < 4) return Result.failure(IllegalArgumentException("Слишком короткий комментарий"))
        if (ProfanityFilter.containsProfanity(cleanText) || ProfanityFilter.containsProfanity(cleanTeacher)) {
            return Result.failure(IllegalArgumentException("Комментарий отклонён: запрещены мат и оскорбления"))
        }

        val base = resolveApiBase(context)
        val payload = JSONObject()
            .put("teacher", cleanTeacher)
            .put("rating", rating.coerceIn(1, 5))
            .put("text", cleanText)
            .put("author", "Студент ПетрГУ")
            .toString()

        return try {
            val resp = DirectNetwork.postJsonWithFallback(context, "$base/reviews", payload, timeoutMs = 8500)
            val arr = JSONObject(resp).optJSONArray("reviews")
            val updated = if (arr != null) parseReviews(arr.toString()) else fetchReviews(context)
            saveReviews(context, updated)
            Result.success(updated)
        } catch (e: DirectNetwork.ApiHttpException) {
            Result.failure(IllegalArgumentException(e.message ?: "Отзыв отклонён сервером"))
        } catch (_: Exception) {
            // Офлайн-резерв: сохраняем в очередь и отправим автоматически при появлении сети
            val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            val item = TeacherReview("loc_${System.currentTimeMillis()}", cleanTeacher, rating.coerceIn(1, 5), cleanText, now)
            savePendingLocalReviews(context, listOf(item) + getPendingLocalReviews(context))
            val next = listOf(item) + getCachedReviews(context)
            saveReviews(context, next)
            Result.success(next)
        }
    }

    fun deleteReviewRemote(context: Context, id: String): Result<List<TeacherReview>> {
        if (!IaisClient.isAdmin(context)) return Result.failure(SecurityException("Доступ только для администратора"))
        return runCatching {
            val base = resolveApiBase(context)
            val payload = JSONObject().put("id", id).toString()
            val resp = DirectNetwork.postJsonWithFallback(context, "$base/reviews/delete", payload, adminHeaders(context), 8500)
            val arr = JSONObject(resp).optJSONArray("reviews")
            val next = if (arr != null) parseReviews(arr.toString()) else getCachedReviews(context).filterNot { it.id == id }
            saveReviews(context, next)
            next
        }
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

    // ---------- Глобальные челленджи от админа (для всех пользователей) ----------
    fun getCachedGlobalChallenges(context: Context): List<GlobalChallengeDef> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("global_challenges_json", "[]") ?: "[]"
        return parseGlobalChallenges(raw)
    }

    fun fetchGlobalChallenges(context: Context): List<GlobalChallengeDef> {
        val base = resolveApiBase(context)
        val candidates = listOf("$base/challenges") + CHALLENGES_MIRRORS.map { "$it?t=${System.currentTimeMillis() / 30000}" }
        for (url in candidates) {
            val res = runCatching { DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 5500).first.trim() }.getOrNull()
            if (res != null && res.startsWith("[")) {
                val parsed = parseGlobalChallenges(res)
                saveGlobalChallengesCache(context, parsed)
                return parsed
            }
        }
        return getCachedGlobalChallenges(context)
    }

    fun publishGlobalChallenge(
        context: Context,
        title: String,
        subtitle: String,
        target: Int,
        metric: String = "manual",
    ): Result<List<GlobalChallengeDef>> {
        if (!IaisClient.isAdmin(context)) return Result.failure(SecurityException("Доступ только для администратора"))
        return runCatching {
            val base = resolveApiBase(context)
            val payload = JSONObject()
                .put("title", title.trim())
                .put("subtitle", subtitle.trim().ifBlank { "Общий челлендж ПетрГУ" })
                .put("target", target.coerceIn(1, 1000))
                .put("metric", metric)
                .toString()
            val resp = DirectNetwork.postJsonWithFallback(context, "$base/challenges", payload, adminHeaders(context), 8500)
            val arr = JSONObject(resp).optJSONArray("challenges")
            val next = if (arr != null) parseGlobalChallenges(arr.toString()) else fetchGlobalChallenges(context)
            saveGlobalChallengesCache(context, next)
            next
        }
    }

    fun deleteGlobalChallengeRemote(context: Context, id: String): Result<List<GlobalChallengeDef>> {
        if (!IaisClient.isAdmin(context)) return Result.failure(SecurityException("Доступ только для администратора"))
        return runCatching {
            val base = resolveApiBase(context)
            val payload = JSONObject().put("id", id).toString()
            val resp = DirectNetwork.postJsonWithFallback(context, "$base/challenges/delete", payload, adminHeaders(context), 8500)
            val arr = JSONObject(resp).optJSONArray("challenges")
            val next = if (arr != null) parseGlobalChallenges(arr.toString()) else getCachedGlobalChallenges(context).filterNot { it.id == id }
            saveGlobalChallengesCache(context, next)
            next
        }
    }

    fun getGlobalChallengeProgressMap(context: Context): Map<String, Int> {
        val raw = context.getSharedPreferences(GLOBAL_CH_PROGRESS_PREFS, Context.MODE_PRIVATE).all
        return raw.entries.mapNotNull { (k, v) -> (v as? Int)?.let { k to it } }.toMap()
    }

    fun stepGlobalChallengeProgress(context: Context, id: String, delta: Int, maxVal: Int = 2000): Map<String, Int> {
        val prefs = context.getSharedPreferences(GLOBAL_CH_PROGRESS_PREFS, Context.MODE_PRIVATE)
        val cur = prefs.getInt(id, 0)
        prefs.edit().putInt(id, (cur + delta).coerceIn(0, maxVal)).apply()
        return getGlobalChallengeProgressMap(context)
    }

    private fun parseGlobalChallenges(raw: String): List<GlobalChallengeDef> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val title = o.optString("title", "").trim()
            if (title.isBlank()) return@mapNotNull null
            GlobalChallengeDef(
                id = o.optString("id", "gch_$i"),
                title = title,
                subtitle = o.optString("subtitle", "Общий челлендж ПетрГУ"),
                target = o.optInt("target", 10).coerceAtLeast(1),
                metric = o.optString("metric", "manual"),
                date = o.optString("date", ""),
            )
        }
    }.getOrDefault(emptyList())

    private fun saveGlobalChallengesCache(context: Context, list: List<GlobalChallengeDef>) {
        val arr = JSONArray()
        for (c in list) {
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("title", c.title)
                    .put("subtitle", c.subtitle)
                    .put("target", c.target)
                    .put("metric", c.metric)
                    .put("date", c.date)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("global_challenges_json", arr.toString())
            .apply()
    }

    // ---------- Сервисные функции ----------
    fun clearAllCaches(context: Context) {
        context.getSharedPreferences("petrsu_widgets_prefs", Context.MODE_PRIVATE).edit()
            .remove("cached_week")
            .apply()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("ann_json")
            .remove("reviews_json")
            .remove("global_challenges_json")
            .remove("cfg_ts")
            .apply()
    }

    fun checkMirrorsHealth(context: Context): List<Pair<String, String>> {
        val base = resolveApiBase(context)
        val targets = listOf(
            "ПетрГУ API (egipti)" to "https://petrsu.egipti.com/api/v2/week",
            "Облако отзывов и челленджей" to "$base/health",
            "Зеркало wasy.is-a.dev" to "https://wasy.is-a.dev/petrsu-api/config.json",
            "Расписание wasy.is-a.dev" to "https://wasy.is-a.dev/PetrSU.Widgets/api/week.json",
        )
        return targets.map { (name, url) ->
            val t0 = System.currentTimeMillis()
            val ok = runCatching {
                val txt = DirectNetwork.getTextBypassVpn(context, url, timeoutMs = 4500).first
                txt.contains("{") || txt.contains("[")
            }.getOrDefault(false)
            val ms = System.currentTimeMillis() - t0
            name to if (ok) "OK (${ms} мс)" else "Недоступно"
        }
    }
}
