package dev.petrsu.widgets.data

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.random.Random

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

data class AppUsageStats(
    val totalUnique: Int = 0,
    val activeToday: Int = 0,
    val activeLast7Days: Int = 0,
    val androidUsers: Int = 0,
    val webUsers: Int = 0,
    val byVersion: Map<String, Int> = emptyMap(),
)

data class GitHubDeviceFlowSession(
    val deviceCode: String,
    val userCode: String,
    val verificationUri: String,
    val intervalSec: Int,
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

/**
 * Полностью бесплатное облачное хранилище без собственного VPS:
 * - Постоянная база объявлений, глобальных челленджей и архива отзывов хостится на
 *   https://wasy.is-a.dev/PetrSU.Widgets/api/ (GitHub Pages + мгновенное чтение через GitHub Contents API).
 * - Новые отзывы студентов мгновенно отправляются по HTTPS 443 в публичную append-only шину ntfy.sh
 *   (видны всем пользователям за 0.1 сек) и каждые 30 минут автоматически архивируются GitHub Actions в wasy.is-a.dev.
 * - Публикация объявлений и челленджей админом работает через 1-клик вход GitHub Device Flow прямо из приложения.
 */
object CommunityRepository {
    private const val PREFS = "petrsu_community_v1"
    private const val ADMIN_PREFS = "petrsu_admin_secret_v1"
    private const val GLOBAL_CH_PROGRESS_PREFS = "petrsu_global_ch_progress_v1"

    private const val REPO = "Wasyliy/PetrSU.Widgets"
    private const val PAGES_BASE = "https://wasy.is-a.dev/PetrSU.Widgets/api"
    private const val RAW_BASE = "https://raw.githubusercontent.com/$REPO/main/docs/api"
    private const val NTFY_REVIEWS_TOPIC = "petrsu_widgets_reviews_v1_8f3a92c4e1b7"
private const val NTFY_TELEMETRY_TOPIC = "petrsu_widgets_telemetry_v1_9c4e71a2b5d8"
    private const val GH_DEVICE_CLIENT_ID = "178c6fc778ccc68e1d6a"

    class NeedGitHubAuthException : IllegalStateException("Подключите GitHub в 1 нажатие в Админ-панели для публикации")

    // ---------- Токен GitHub админа + вход в 1 клик (GitHub Device Flow) ----------
    fun getAdminToken(context: Context): String =
        context.getSharedPreferences(ADMIN_PREFS, Context.MODE_PRIVATE).getString("gh_pat", "")?.trim() ?: ""

    fun hasAdminToken(context: Context): Boolean = getAdminToken(context).isNotBlank()

    fun saveAdminToken(context: Context, token: String) {
        context.getSharedPreferences(ADMIN_PREFS, Context.MODE_PRIVATE).edit().putString("gh_pat", token.trim()).apply()
    }

    fun startGitHubDeviceFlow(context: Context): Result<GitHubDeviceFlowSession> = runCatching {
        val body = "client_id=$GH_DEVICE_CLIENT_ID&scope=public_repo"
        val resp = DirectNetwork.requestCloud(
            context = context,
            method = "POST",
            urlStr = "https://github.com/login/device/code",
            body = body,
            contentType = "application/x-www-form-urlencoded",
            headers = mapOf("Accept" to "application/json"),
            timeoutMs = 10000,
        )
        val j = JSONObject(resp)
        val deviceCode = j.optString("device_code", "")
        val userCode = j.optString("user_code", "")
        val uri = j.optString("verification_uri", "https://github.com/login/device")
        val interval = j.optInt("interval", 5).coerceIn(4, 15)
        if (deviceCode.isBlank() || userCode.isBlank()) {
            throw IllegalStateException("Не удалось получить код авторизации GitHub")
        }
        GitHubDeviceFlowSession(deviceCode, userCode, uri, interval)
    }

    /**
     * Возвращает:
     * - непустой токен при успешном подтверждении в браузере,
     * - null если пользователь ещё не нажал Authorize (authorization_pending / slow_down),
     * - выбрасывает исключение если код истёк или отклонён.
     */
    fun pollGitHubDeviceTokenOnce(context: Context, deviceCode: String): String? {
        val body = "client_id=$GH_DEVICE_CLIENT_ID" +
            "&device_code=${URLEncoder.encode(deviceCode, "UTF-8")}" +
            "&grant_type=urn:ietf:params:oauth:grant-type:device_code"
        val resp = DirectNetwork.requestCloud(
            context = context,
            method = "POST",
            urlStr = "https://github.com/login/oauth/access_token",
            body = body,
            contentType = "application/x-www-form-urlencoded",
            headers = mapOf("Accept" to "application/json"),
            timeoutMs = 10000,
        )
        val j = JSONObject(resp)
        val token = j.optString("access_token", "").trim()
        if (token.isNotBlank()) {
            saveAdminToken(context, token)
            return token
        }
        when (val err = j.optString("error", "")) {
            "", "authorization_pending", "slow_down" -> return null
            "expired_token" -> throw IllegalStateException("Время кода истекло, нажмите «Подключить GitHub» ещё раз")
            "access_denied" -> throw IllegalStateException("Авторизация отклонена")
            else -> throw IllegalStateException("Ошибка GitHub OAuth: $err")
        }
    }

    // ---------- Чтение и запись JSON-файлов в docs/api (wasy.is-a.dev + GitHub Contents API) ----------
    private fun fetchRepoJsonArray(context: Context, fileName: String): String? {
        val token = getAdminToken(context)
        val apiHeaders = mutableMapOf(
            "Accept" to "application/vnd.github.raw+json",
            "Cache-Control" to "no-cache",
        )
        if (token.isNotBlank()) apiHeaders["Authorization"] = "Bearer $token"

        val ts = System.currentTimeMillis() / 20_000L
        val candidates = listOf(
            "https://api.github.com/repos/$REPO/contents/docs/api/$fileName?ref=main" to apiHeaders,
            "$PAGES_BASE/$fileName?t=$ts" to mapOf("Cache-Control" to "no-cache"),
            "$RAW_BASE/$fileName?t=$ts" to emptyMap(),
        )
        for ((url, hdrs) in candidates) {
            val txt = runCatching { DirectNetwork.getTextCloud(context, url, hdrs, timeoutMs = 6500).first.trim() }.getOrNull()
            if (txt != null && txt.startsWith("[")) return txt
        }
        return null
    }

    private fun putRepoJsonFile(context: Context, fileName: String, jsonContent: String, commitMsg: String) {
        if (!IaisClient.isAdmin(context)) throw SecurityException("Доступ только для администратора")
        val token = getAdminToken(context)
        if (token.isBlank()) throw NeedGitHubAuthException()

        val apiUrl = "https://api.github.com/repos/$REPO/contents/docs/api/$fileName"
        val authHeaders = mapOf(
            "Authorization" to "Bearer $token",
            "Accept" to "application/vnd.github+json",
        )

        var sha: String? = null
        runCatching {
            val metaTxt = DirectNetwork.getTextCloud(context, "$apiUrl?ref=main", authHeaders, timeoutMs = 8000).first
            sha = JSONObject(metaTxt).optString("sha", "").ifBlank { null }
        }

        val b64 = Base64.encodeToString((jsonContent.trim() + "\n").toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val payload = JSONObject()
            .put("message", commitMsg)
            .put("content", b64)
        if (sha != null) payload.put("sha", sha)

        try {
            DirectNetwork.requestCloud(
                context = context,
                method = "PUT",
                urlStr = apiUrl,
                body = payload.toString(),
                headers = authHeaders,
                timeoutMs = 12000,
            )
        } catch (e: DirectNetwork.ApiHttpException) {
            if (e.code == 401) {
                throw IllegalStateException("Токен GitHub устарел — нажмите «Переподключить GitHub»")
            }
            throw e
        }
    }

    // ---------- Объявления ----------
    fun getCachedAnnouncements(context: Context): List<AnnouncementItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("ann_json", "[]") ?: "[]"
        return parseAnnouncements(raw)
    }

    fun fetchAnnouncements(context: Context): List<AnnouncementItem> {
        val raw = fetchRepoJsonArray(context, "announcements.json")
        if (raw != null) {
            val parsed = parseAnnouncements(raw)
            saveAnnouncementsCache(context, parsed)
            return parsed
        }
        return getCachedAnnouncements(context)
    }

    fun publishAnnouncement(context: Context, item: AnnouncementItem): Result<List<AnnouncementItem>> = runCatching {
        val current = fetchAnnouncements(context)
        val updated = (listOf(item) + current.filterNot { it.id == item.id })
            .sortedWith(compareByDescending<AnnouncementItem> { it.pinned }.thenByDescending { it.id })
        putRepoJsonFile(context, "announcements.json", serializeAnnouncements(updated), "admin: publish announcement")
        saveAnnouncementsCache(context, updated)
        updated
    }

    fun deleteAnnouncementRemote(context: Context, id: String): Result<List<AnnouncementItem>> = runCatching {
        val current = fetchAnnouncements(context)
        val updated = current.filterNot { it.id == id }
        putRepoJsonFile(context, "announcements.json", serializeAnnouncements(updated), "admin: delete announcement")
        saveAnnouncementsCache(context, updated)
        updated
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

    // ---------- Отзывы о преподавателях (публичные для всех без регистрации) ----------
    fun getCachedReviews(context: Context): List<TeacherReview> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("reviews_json", "[]") ?: "[]"
        return parseReviews(raw)
    }

    private fun fetchDeletedReviewIds(context: Context): Set<String> {
        val raw = fetchRepoJsonArray(context, "deleted-reviews.json") ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it, "").takeIf { s -> s.isNotBlank() } }.toSet()
        }.getOrDefault(emptySet())
    }

    private fun fetchLiveNtfyReviews(context: Context): List<TeacherReview> {
        val url = "https://ntfy.sh/$NTFY_REVIEWS_TOPIC/json?poll=1&since=all"
        val txt = runCatching { DirectNetwork.getTextCloud(context, url, timeoutMs = 6500).first }.getOrNull() ?: return emptyList()
        val out = mutableListOf<TeacherReview>()
        for (line in txt.lineSequence()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            runCatching {
                val env = JSONObject(trimmed)
                if (env.optString("event") == "message") {
                    val msgStr = env.optString("message", "")
                    if (msgStr.startsWith("{")) {
                        val o = JSONObject(msgStr)
                        val teacher = o.optString("teacher", "").trim()
                        val text = o.optString("text", "").trim()
                        if (teacher.length >= 3 && text.length >= 4 &&
                            !ProfanityFilter.containsProfanity(teacher) &&
                            !ProfanityFilter.containsProfanity(text)
                        ) {
                            out.add(
                                TeacherReview(
                                    id = o.optString("id", "ntfy_${env.optString("id")}"),
                                    teacher = teacher,
                                    rating = o.optInt("rating", 5).coerceIn(1, 5),
                                    text = text,
                                    date = o.optString("date", ""),
                                    author = o.optString("author", "Студент ПетрГУ"),
                                )
                            )
                        }
                    }
                }
            }
        }
        return out
    }

    fun fetchReviews(context: Context): List<TeacherReview> {
        // Если с прошлых версий остались локальные loc_* отзывы, досылаем их в общую шину
        val oldLocals = getCachedReviews(context).filter { it.id.startsWith("loc_") }
        for (loc in oldLocals) {
            runCatching {
                val newId = "rev_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
                val payload = JSONObject()
                    .put("id", newId)
                    .put("teacher", loc.teacher)
                    .put("rating", loc.rating)
                    .put("text", loc.text)
                    .put("date", loc.date)
                    .put("author", loc.author)
                    .toString()
                DirectNetwork.requestCloud(
                    context = context,
                    method = "POST",
                    urlStr = "https://ntfy.sh/$NTFY_REVIEWS_TOPIC",
                    body = payload,
                    contentType = "text/plain; charset=UTF-8",
                    timeoutMs = 5000,
                )
            }
        }

        val deletedIds = fetchDeletedReviewIds(context)
        val archiveRaw = fetchRepoJsonArray(context, "teacher-reviews.json")
        val archiveList = if (archiveRaw != null) parseReviews(archiveRaw) else emptyList()
        val liveList = fetchLiveNtfyReviews(context)

        if (archiveRaw == null && liveList.isEmpty()) {
            return getCachedReviews(context).filterNot { it.id in deletedIds }
        }

        val merged = linkedMapOf<String, TeacherReview>()
        val seenContent = mutableSetOf<String>()
        for (r in (liveList.asReversed() + archiveList)) {
            if (r.id in deletedIds || r.id.startsWith("loc_")) continue
            val sig = "${r.teacher.trim().lowercase()}|${r.text.trim().lowercase()}"
            if (merged.containsKey(r.id) || !seenContent.add(sig)) continue
            merged[r.id] = r
        }

        val sorted = merged.values.sortedWith(compareByDescending<TeacherReview> { it.date }.thenByDescending { it.id })
        saveReviews(context, sorted)
        return sorted
    }

    fun submitReview(context: Context, teacher: String, rating: Int, text: String): Result<List<TeacherReview>> {
        val cleanTeacher = teacher.trim().replace(Regex("""\s+"""), " ")
        val cleanText = text.trim()
        if (cleanTeacher.length < 3) return Result.failure(IllegalArgumentException("Выберите преподавателя"))
        if (cleanText.length < 4) return Result.failure(IllegalArgumentException("Слишком короткий комментарий"))
        if (ProfanityFilter.containsProfanity(cleanText) || ProfanityFilter.containsProfanity(cleanTeacher)) {
            return Result.failure(IllegalArgumentException("Комментарий отклонён: запрещены мат и оскорбления"))
        }

        val now = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val item = TeacherReview(
            id = "rev_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
            teacher = cleanTeacher,
            rating = rating.coerceIn(1, 5),
            text = cleanText,
            date = now,
            author = "Студент ПетрГУ",
        )
        val payload = JSONObject()
            .put("id", item.id)
            .put("teacher", item.teacher)
            .put("rating", item.rating)
            .put("text", item.text)
            .put("date", item.date)
            .put("author", item.author)
            .toString()

        return runCatching {
            DirectNetwork.requestCloud(
                context = context,
                method = "POST",
                urlStr = "https://ntfy.sh/$NTFY_REVIEWS_TOPIC",
                body = payload,
                contentType = "text/plain; charset=UTF-8",
                headers = mapOf("Title" to "PetrSU Review"),
                timeoutMs = 9000,
            )
            val next = (listOf(item) + getCachedReviews(context).filterNot { it.id.startsWith("loc_") })
                .distinctBy { "${it.teacher.lowercase()}|${it.text.lowercase()}" }
            saveReviews(context, next)
            next
        }.recoverCatching { e ->
            throw IllegalStateException("Не удалось отправить отзыв в облако: проверьте интернет (${e.message})")
        }
    }

    fun deleteReviewRemote(context: Context, id: String): Result<List<TeacherReview>> = runCatching {
        val current = fetchReviews(context).filterNot { it.id == id }
        val deletedIds = (fetchDeletedReviewIds(context) + id).toList()

        val delArr = JSONArray()
        deletedIds.forEach { delArr.put(it) }
        putRepoJsonFile(context, "deleted-reviews.json", delArr.toString(2), "admin: block deleted review")
        putRepoJsonFile(context, "teacher-reviews.json", serializeReviews(current), "admin: moderate teacher reviews")

        saveReviews(context, current)
        current
    }

    private fun serializeReviews(list: List<TeacherReview>): String {
        val arr = JSONArray()
        for (r in list) {
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("teacher", r.teacher)
                    .put("rating", r.rating)
                    .put("text", r.text)
                    .put("date", r.date)
                    .put("author", r.author)
            )
        }
        return arr.toString(2)
    }

    private fun parseReviews(raw: String): List<TeacherReview> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val text = o.optString("text", "").trim()
            val teacher = o.optString("teacher", "").trim()
            if (text.isBlank() || teacher.isBlank() || ProfanityFilter.containsProfanity(text) || ProfanityFilter.containsProfanity(teacher)) {
                return@mapNotNull null
            }
            TeacherReview(
                id = o.optString("id", "r_$i"),
                teacher = teacher,
                rating = o.optInt("rating", 5).coerceIn(1, 5),
                text = text,
                date = o.optString("date", ""),
                author = o.optString("author", "Студент ПетрГУ"),
            )
        }
    }.getOrDefault(emptyList())

    private fun saveReviews(context: Context, list: List<TeacherReview>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("reviews_json", serializeReviews(list))
            .apply()
    }

    // ---------- Глобальные челленджи от админа (wasy.is-a.dev) ----------
    fun getCachedGlobalChallenges(context: Context): List<GlobalChallengeDef> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("global_challenges_json", "[]") ?: "[]"
        return parseGlobalChallenges(raw)
    }

    fun fetchGlobalChallenges(context: Context): List<GlobalChallengeDef> {
        val raw = fetchRepoJsonArray(context, "challenges.json")
        if (raw != null) {
            val parsed = parseGlobalChallenges(raw)
            saveGlobalChallengesCache(context, parsed)
            return parsed
        }
        return getCachedGlobalChallenges(context)
    }

    fun publishGlobalChallenge(
        context: Context,
        title: String,
        subtitle: String,
        target: Int,
        metric: String = "manual",
    ): Result<List<GlobalChallengeDef>> = runCatching {
        val current = fetchGlobalChallenges(context)
        val item = GlobalChallengeDef(
            id = "gch_${System.currentTimeMillis()}",
            title = title.trim(),
            subtitle = subtitle.trim().ifBlank { "Общий челлендж ПетрГУ" },
            target = target.coerceIn(1, 1000),
            metric = metric,
            date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
        )
        val updated = listOf(item) + current
        putRepoJsonFile(context, "challenges.json", serializeGlobalChallenges(updated), "admin: publish global challenge")
        saveGlobalChallengesCache(context, updated)
        updated
    }

    fun deleteGlobalChallengeRemote(context: Context, id: String): Result<List<GlobalChallengeDef>> = runCatching {
        val updated = fetchGlobalChallenges(context).filterNot { it.id == id }
        putRepoJsonFile(context, "challenges.json", serializeGlobalChallenges(updated), "admin: delete global challenge")
        saveGlobalChallengesCache(context, updated)
        updated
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

    private fun serializeGlobalChallenges(list: List<GlobalChallengeDef>): String {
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
        return arr.toString(2)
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
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("global_challenges_json", serializeGlobalChallenges(list))
            .apply()
    }

    // ---------- Сервисные функции ----------
    // ---------- Анонимная статистика реальных пользователей (1 пинг в сутки, 0 личных данных) ----------
    fun pingDailyUsage(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val lastDate = prefs.getString("telemetry_last_date", "") ?: ""
            val lastVer = prefs.getString("telemetry_last_ver", "") ?: ""
            val ver = AppUpdater.CURRENT_VERSION
            if (lastDate == today && lastVer == ver) return

            var uid = prefs.getString("telemetry_uid", "") ?: ""
            if (uid.isBlank()) {
                uid = "and_${java.util.UUID.randomUUID().toString().replace("-", "").take(10)}"
                prefs.edit().putString("telemetry_uid", uid).apply()
            }
            val payload = JSONObject()
                .put("uid", uid)
                .put("p", "android")
                .put("v", ver)
                .put("d", today)
                .toString()

            DirectNetwork.requestCloud(
                context = context,
                method = "POST",
                urlStr = "https://ntfy.sh/$NTFY_TELEMETRY_TOPIC",
                body = payload,
                contentType = "text/plain; charset=UTF-8",
                timeoutMs = 7000,
            )
            prefs.edit()
                .putString("telemetry_last_date", today)
                .putString("telemetry_last_ver", ver)
                .apply()
        }
    }

    fun fetchUsageStats(context: Context): AppUsageStats {
        val url = "https://ntfy.sh/$NTFY_TELEMETRY_TOPIC/json?poll=1&since=all"
        val raw = runCatching { DirectNetwork.getTextCloud(context, url, timeoutMs = 8000).first }.getOrNull()
            ?: return AppUsageStats()
        val today = LocalDate.now()
        val weekAgo = today.minusDays(6)

        val userPlatform = mutableMapOf<String, String>()
        val userVersion = mutableMapOf<String, String>()
        val activeTodaySet = mutableSetOf<String>()
        val activeWeekSet = mutableSetOf<String>()

        for (line in raw.lineSequence()) {
            val trimmed = line.trim()
            if (!trimmed.startsWith("{")) continue
            runCatching {
                val env = JSONObject(trimmed)
                if (env.optString("event") != "message") return@runCatching
                val msg = env.optString("message", "").trim()
                if (!msg.startsWith("{")) return@runCatching
                val j = JSONObject(msg)
                val uid = j.optString("uid", "").trim()
                if (uid.isBlank()) return@runCatching
                val plat = j.optString("p", "android")
                val ver = j.optString("v", "?")
                val dStr = j.optString("d", "")
                userPlatform[uid] = plat
                userVersion[uid] = ver
                val d = runCatching { LocalDate.parse(dStr, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
                if (d != null) {
                    if (d == today) activeTodaySet.add(uid)
                    if (!d.isBefore(weekAgo)) activeWeekSet.add(uid)
                }
            }
        }

        val verCounts = userVersion.values.groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }.associate { it.key to it.value }

        return AppUsageStats(
            totalUnique = userPlatform.size,
            activeToday = activeTodaySet.size,
            activeLast7Days = activeWeekSet.size,
            androidUsers = userPlatform.values.count { it == "android" },
            webUsers = userPlatform.values.count { it == "web" },
            byVersion = verCounts,
        )
    }

    fun clearAllCaches(context: Context) {
        context.getSharedPreferences("petrsu_widgets_prefs", Context.MODE_PRIVATE).edit()
            .remove("cached_week")
            .apply()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("ann_json")
            .remove("reviews_json")
            .remove("global_challenges_json")
            .apply()
    }

    fun checkMirrorsHealth(context: Context): List<Pair<String, String>> {
        val vpnStatus = if (DirectNetwork.isVpnActive(context)) "активен" else "выключен"
        val result = mutableListOf("Статус VPN на устройстве" to vpnStatus)

        val t0 = System.currentTimeMillis()
        val petrsuOk = runCatching {
            DirectNetwork.getTextBypassVpn(context, "https://petrsu.egipti.com/api/v2/week", timeoutMs = 4000).first.contains("{")
        }.getOrDefault(false)
        result.add("ПетрГУ напрямую (обход VPN)" to if (petrsuOk) "OK (${System.currentTimeMillis() - t0} мс)" else "Закрыт VPN -> зеркало")

        val cloudTargets = listOf(
            "Зеркало расписаний is-a.dev" to "$PAGES_BASE/week.json",
            "Объявления is-a.dev" to "$PAGES_BASE/announcements.json",
            "Шина отзывов (HTTPS 443)" to "https://ntfy.sh/$NTFY_REVIEWS_TOPIC/json?poll=1&since=1m",
        )
        for ((name, url) in cloudTargets) {
            val st = System.currentTimeMillis()
            val ok = runCatching {
                DirectNetwork.getTextCloud(context, url, timeoutMs = 5000)
                true
            }.getOrDefault(false)
            result.add(name to if (ok) "OK (${System.currentTimeMillis() - st} мс)" else "Недоступно")
        }
        return result
    }
}
