package dev.petrsu.widgets.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.petrsu.widgets.AppPalette
import dev.petrsu.widgets.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun AnnouncementsScreen(
    p: AppPalette,
    isAdmin: Boolean,
    onOpenAdmin: () -> Unit,
    onOpenDrawer: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var list by remember { mutableStateOf(CommunityRepository.getCachedAnnouncements(context)) }
    var loading by remember { mutableStateOf(false) }

    fun refresh() {
        scope.launch {
            loading = true
            list = withContext(Dispatchers.IO) { CommunityRepository.fetchAnnouncements(context) }
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.ChevronLeft, "Назад", tint = p.textPrimary) }
                    Column {
                        Text("Объявления", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text("Новости и сообщения от разработчика", fontSize = 12.5.sp, color = p.textMuted)
                    }
                }
                Row {
                    if (isAdmin) {
                        IconButton(onClick = onOpenAdmin) { Icon(Icons.Rounded.AdminPanelSettings, "Админка", tint = Color(0xFF52D18A)) }
                    }
                    IconButton(onClick = { refresh() }, enabled = !loading) { Icon(Icons.Rounded.Refresh, "Обновить", tint = p.accent) }
                }
            }
        }

        if (list.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Text(if (loading) "Загружаем объявления..." else "Объявлений пока нет.", color = p.textMuted, modifier = Modifier.padding(20.dp))
                }
            }
        } else {
            items(list, key = { it.id }) { a ->
                val badgeColor = when (a.level) {
                    "important" -> Color(0xFFF06A78)
                    "update" -> Color(0xFF52D18A)
                    else -> p.accent
                }
                val badgeLabel = when (a.level) {
                    "important" -> "ВАЖНО"
                    "update" -> "ОБНОВЛЕНИЕ"
                    else -> "ИНФО"
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = p.surface,
                    border = BorderStroke(1.dp, if (a.pinned) badgeColor.copy(alpha = 0.55f) else p.border),
                    modifier = Modifier.fillMaxWidth().animateItem(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (a.pinned) {
                                    Icon(Icons.Rounded.PushPin, null, tint = badgeColor, modifier = Modifier.size(14.dp))
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = badgeColor.copy(alpha = 0.16f)) {
                                    Text(
                                        badgeLabel,
                                        color = badgeColor, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Text(a.date, fontSize = 11.5.sp, color = p.textMuted)
                        }
                        Text(a.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text(a.body, fontSize = 13.5.sp, color = p.textMuted, lineHeight = 19.sp)
                    }
                }
            }
        }
    }
}

private val CHALLENGE_METRICS = listOf(
    "manual" to "Ручной (+1 у студента)",
    "attended" to "Посещённые пары",
    "lecture" to "Посещённые лекции",
    "early" to "Пары к 08:00",
    "notes" to "Заметки и дедлайны",
    "sport" to "Баллы физкультуры",
)

@Composable
fun AdminScreen(
    p: AppPalette,
    onGlobalChallengesChanged: (List<GlobalChallengeDef>) -> Unit = {},
    onOpenDrawer: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (!IaisClient.isAdmin(context)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Доступ запрещён", color = p.textMuted)
        }
        return
    }

    var adminTab by remember { mutableIntStateOf(0) } // 0 = Объявления, 1 = Челленджи, 2 = Отзывы, 3 = Аудитория и сеть
    var list by remember { mutableStateOf(CommunityRepository.getCachedAnnouncements(context)) }
    var globalChallenges by remember { mutableStateOf(CommunityRepository.getCachedGlobalChallenges(context)) }
    var reviews by remember { mutableStateOf(CommunityRepository.getCachedReviews(context)) }
    var usageStats by remember { mutableStateOf<AppUsageStats?>(null) }
    var loadingUsage by remember { mutableStateOf(true) }

    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("info") }
    var pinned by remember { mutableStateOf(false) }

    var chTitle by remember { mutableStateOf("") }
    var chSub by remember { mutableStateOf("") }
    var chTarget by remember { mutableStateOf("10") }
    var chMetric by remember { mutableStateOf("manual") }

    var token by remember { mutableStateOf(CommunityRepository.getAdminToken(context)) }
    var showManualTokenBox by remember { mutableStateOf(false) }
    var deviceSession by remember { mutableStateOf<GitHubDeviceFlowSession?>(null) }
    var connectingGitHub by remember { mutableStateOf(false) }

    var publishing by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var health by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var checkingHealth by remember { mutableStateOf(false) }

    fun launchOneTapGitHubLogin(afterConnected: (suspend () -> Unit)? = null) {
        if (connectingGitHub) return
        scope.launch {
            connectingGitHub = true
            statusMsg = "Запрашиваем код входа GitHub..."
            val startRes = withContext(Dispatchers.IO) { CommunityRepository.startGitHubDeviceFlow(context) }
            val session = startRes.getOrElse { e ->
                connectingGitHub = false
                statusMsg = "Ошибка подключения GitHub: ${e.message}"
                Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                return@launch
            }
            deviceSession = session
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("GitHub Code", session.userCode))
            Toast.makeText(context, "Код ${session.userCode} скопирован! Вставьте его в браузере", Toast.LENGTH_LONG).show()
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(session.verificationUri))) }

            // Ждём подтверждения в браузере до 5 минут
            val deadline = System.currentTimeMillis() + 300_000L
            var receivedToken: String? = null
            while (System.currentTimeMillis() < deadline && receivedToken == null) {
                delay((session.intervalSec + 1) * 1000L)
                val pollRes = withContext(Dispatchers.IO) {
                    runCatching { CommunityRepository.pollGitHubDeviceTokenOnce(context, session.deviceCode) }
                }
                if (pollRes.isFailure) {
                    statusMsg = pollRes.exceptionOrNull()?.message
                    break
                }
                receivedToken = pollRes.getOrNull()
            }
            connectingGitHub = false
            deviceSession = null
            if (!receivedToken.isNullOrBlank()) {
                token = receivedToken
                statusMsg = "GitHub подключён! Публикация на wasy.is-a.dev работает в 1 клик."
                Toast.makeText(context, "GitHub успешно подключён!", Toast.LENGTH_SHORT).show()
                afterConnected?.invoke()
            }
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            list = CommunityRepository.fetchAnnouncements(context)
            val gch = CommunityRepository.fetchGlobalChallenges(context)
            globalChallenges = gch
            reviews = CommunityRepository.fetchReviews(context)
            usageStats = CommunityRepository.fetchUsageStats(context)
        }
        loadingUsage = false
        onGlobalChallengesChanged(globalChallenges)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.ChevronLeft, "Назад", tint = p.textPrimary) }
                    Column {
                        Text("Админ-панель", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text(
                            if (token.isNotBlank()) "GitHub подключён · хостинг wasy.is-a.dev" else "Требуется 1-клик вход в GitHub",
                            fontSize = 12.sp,
                            color = if (token.isNotBlank()) Color(0xFF52D18A) else Color(0xFFFFD88A),
                        )
                    }
                }
                IconButton(onClick = { showManualTokenBox = !showManualTokenBox }) {
                    Icon(Icons.Rounded.Key, "Токен GitHub", tint = if (token.isNotBlank()) Color(0xFF52D18A) else p.textMuted)
                }
            }
        }

        // Карточка подключения GitHub в 1 нажатие (показывается пока GitHub не подключён или идёт ввод кода)
        if (token.isBlank() || deviceSession != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = p.surface,
                    border = BorderStroke(1.2.dp, Color(0xFF52D18A).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Подключение GitHub (1 раз, без VPS)", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        val activeSess = deviceSession
                        if (activeSess != null) {
                            Text(
                                "Код уже скопирован в буфер обмена. Вставьте его на открывшейся странице GitHub и нажмите Authorize:",
                                fontSize = 12.5.sp, color = p.textMuted,
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = p.elevated,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("GitHub Code", activeSess.userCode))
                                    Toast.makeText(context, "Код ${activeSess.userCode} скопирован", Toast.LENGTH_SHORT).show()
                                },
                            ) {
                                Text(
                                    activeSess.userCode,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF52D18A),
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(activeSess.verificationUri))) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(99.dp),
                            ) { Text("Открыть github.com/login/device") }
                        } else {
                            Text(
                                "Объявления, глобальные челленджи и модерация отзывов публикуются бесплатно напрямую на wasy.is-a.dev.",
                                fontSize = 12.5.sp, color = p.textMuted,
                            )
                            Button(
                                onClick = { launchOneTapGitHubLogin() },
                                enabled = !connectingGitHub,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(99.dp),
                            ) { Text("Подключить GitHub в 1 нажатие") }
                        }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = showManualTokenBox, enter = fadeIn(), exit = fadeOut()) {
                Surface(shape = RoundedCornerShape(16.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Токен GitHub (сохранён только на устройстве)", fontSize = 12.sp, color = p.textMuted)
                            TextButton(onClick = { showManualTokenBox = false; launchOneTapGitHubLogin() }) {
                                Text("Войти через браузер", fontSize = 12.sp, color = p.accent)
                            }
                        }
                        OutlinedTextField(
                            value = token,
                            onValueChange = { token = it; CommunityRepository.saveAdminToken(context, it) },
                            label = { Text("GitHub Token (gho_ / ghp_)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }
        }

        if (statusMsg != null) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = p.elevated, modifier = Modifier.fillMaxWidth()) {
                    Text(statusMsg!!, fontSize = 12.5.sp, color = p.accent, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(selected = adminTab == 0, onClick = { adminTab = 0 }, label = { Text("Объявления (${list.size})", fontSize = 12.sp) }, modifier = Modifier.weight(1f))
                    FilterChip(selected = adminTab == 1, onClick = { adminTab = 1 }, label = { Text("Челленджи (${globalChallenges.size})", fontSize = 12.sp) }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(selected = adminTab == 2, onClick = { adminTab = 2 }, label = { Text("Отзывы (${reviews.size})", fontSize = 12.sp) }, modifier = Modifier.weight(1f))
                    FilterChip(selected = adminTab == 3, onClick = { adminTab = 3 }, label = { Text("Аудитория (${usageStats?.totalUnique ?: "…"})", fontSize = 12.sp) }, modifier = Modifier.weight(1f))
                }
            }
        }

        when (adminTab) {
            0 -> {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Новое объявление для всех", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssistChip(onClick = { title = "Вышло обновление PetrSU.Widgets"; level = "update"; pinned = true }, label = { Text("Обновление", fontSize = 11.5.sp) })
                                AssistChip(onClick = { title = "Важно по расписанию"; level = "important"; pinned = true }, label = { Text("Важно", fontSize = 11.5.sp) })
                                AssistChip(onClick = { title = "Технические работы"; level = "info"; pinned = false }, label = { Text("Техработы", fontSize = 11.5.sp) })
                            }
                            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Заголовок") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Текст объявления") }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("info" to "Инфо", "important" to "Важно", "update" to "Обновление").forEach { (id, lbl) ->
                                    FilterChip(selected = level == id, onClick = { level = id }, label = { Text(lbl, fontSize = 12.sp) })
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Закрепить сверху", fontSize = 13.5.sp, color = p.textPrimary)
                                Switch(checked = pinned, onCheckedChange = { pinned = it })
                            }
                            Button(
                                onClick = {
                                    if (title.isBlank() || body.isBlank()) {
                                        Toast.makeText(context, "Заполните заголовок и текст", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                                    val item = AnnouncementItem(
                                        id = "ann_${System.currentTimeMillis()}",
                                        title = title.trim(),
                                        body = body.trim(),
                                        level = level,
                                        date = now,
                                        pinned = pinned,
                                    )
                                    suspend fun doPublish() {
                                        publishing = true
                                        statusMsg = "Публикуем на wasy.is-a.dev..."
                                        val res = withContext(Dispatchers.IO) { CommunityRepository.publishAnnouncement(context, item) }
                                        publishing = false
                                        res.fold(
                                            onSuccess = { updated ->
                                                list = updated
                                                title = ""; body = ""; pinned = false
                                                statusMsg = "Опубликовано для всех пользователей!"
                                                Toast.makeText(context, "Объявление опубликовано для всех!", Toast.LENGTH_SHORT).show()
                                            },
                                            onFailure = { e ->
                                                statusMsg = "Ошибка: ${e.message}"
                                                Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                                            },
                                        )
                                    }
                                    if (token.isBlank()) {
                                        launchOneTapGitHubLogin(afterConnected = { doPublish() })
                                    } else {
                                        scope.launch { doPublish() }
                                    }
                                },
                                enabled = !publishing && !connectingGitHub,
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                            ) {
                                Text(
                                    when {
                                        publishing -> "Публикуем..."
                                        token.isBlank() -> "Подключить GitHub и опубликовать"
                                        else -> "Опубликовать для всех"
                                    }
                                )
                            }
                        }
                    }
                }

                items(list, key = { it.id }) { a ->
                    Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth().animateItem()) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(a.title, fontWeight = FontWeight.SemiBold, color = p.textPrimary, fontSize = 14.sp)
                                Text(a.date, color = p.textMuted, fontSize = 11.5.sp)
                            }
                            IconButton(
                                enabled = !publishing,
                                onClick = {
                                    if (token.isBlank()) {
                                        launchOneTapGitHubLogin()
                                        return@IconButton
                                    }
                                    scope.launch {
                                        publishing = true
                                        val res = withContext(Dispatchers.IO) { CommunityRepository.deleteAnnouncementRemote(context, a.id) }
                                        publishing = false
                                        res.fold(
                                            onSuccess = {
                                                list = it
                                                statusMsg = "Объявление удалено у всех пользователей"
                                                Toast.makeText(context, "Удалено для всех", Toast.LENGTH_SHORT).show()
                                            },
                                            onFailure = {
                                                statusMsg = "Ошибка удаления: ${it.message}"
                                                Toast.makeText(context, "Ошибка: ${it.message}", Toast.LENGTH_LONG).show()
                                            },
                                        )
                                    }
                                },
                            ) { Icon(Icons.Rounded.Delete, "Удалить", tint = Color(0xFFF06A78)) }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Новый глобальный челлендж", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                            Text("Появится во вкладке «Статистика и челленджи» у всех студентов ПетрГУ.", fontSize = 12.5.sp, color = p.textMuted)
                            OutlinedTextField(value = chTitle, onValueChange = { chTitle = it }, label = { Text("Название") }, placeholder = { Text("Неделя без пропусков") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                            OutlinedTextField(value = chSub, onValueChange = { chSub = it }, label = { Text("Описание") }, placeholder = { Text("Посетить все пары на этой неделе") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                            OutlinedTextField(value = chTarget, onValueChange = { chTarget = it.filter { c -> c.isDigit() } }, label = { Text("Цель (число)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                            Text("Как считается прогресс:", fontSize = 12.5.sp, color = p.textMuted)
                            CHALLENGE_METRICS.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { (mKey, mLabel) ->
                                        FilterChip(
                                            selected = chMetric == mKey,
                                            onClick = { chMetric = mKey },
                                            label = { Text(mLabel, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    if (chTitle.isBlank()) {
                                        Toast.makeText(context, "Введите название челленджа", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    suspend fun doPublishChallenge() {
                                        publishing = true
                                        statusMsg = "Публикуем челлендж на wasy.is-a.dev..."
                                        val res = withContext(Dispatchers.IO) {
                                            CommunityRepository.publishGlobalChallenge(
                                                context = context,
                                                title = chTitle,
                                                subtitle = chSub,
                                                target = chTarget.toIntOrNull() ?: 10,
                                                metric = chMetric,
                                            )
                                        }
                                        publishing = false
                                        res.fold(
                                            onSuccess = { next ->
                                                globalChallenges = next
                                                onGlobalChallengesChanged(next)
                                                chTitle = ""; chSub = ""
                                                statusMsg = "Челлендж опубликован для всех!"
                                                Toast.makeText(context, "Челлендж опубликован для всех!", Toast.LENGTH_SHORT).show()
                                            },
                                            onFailure = { e ->
                                                statusMsg = "Ошибка: ${e.message}"
                                                Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                                            },
                                        )
                                    }
                                    if (token.isBlank()) {
                                        launchOneTapGitHubLogin(afterConnected = { doPublishChallenge() })
                                    } else {
                                        scope.launch { doPublishChallenge() }
                                    }
                                },
                                enabled = !publishing && !connectingGitHub,
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                            ) {
                                Text(
                                    when {
                                        publishing -> "Публикуем..."
                                        token.isBlank() -> "Подключить GitHub и опубликовать"
                                        else -> "Опубликовать челлендж для всех"
                                    }
                                )
                            }
                        }
                    }
                }

                if (globalChallenges.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = p.surface, modifier = Modifier.fillMaxWidth()) {
                            Text("Глобальных челленджей от админа пока нет.", color = p.textMuted, modifier = Modifier.padding(18.dp))
                        }
                    }
                } else {
                    items(globalChallenges, key = { it.id }) { gch ->
                        Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth().animateItem()) {
                            Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${gch.title} · цель ${gch.target}", fontWeight = FontWeight.SemiBold, color = p.textPrimary, fontSize = 14.sp)
                                    Text(gch.subtitle, color = p.textMuted, fontSize = 12.5.sp)
                                }
                                IconButton(
                                    enabled = !publishing,
                                    onClick = {
                                        if (token.isBlank()) {
                                            launchOneTapGitHubLogin()
                                            return@IconButton
                                        }
                                        scope.launch {
                                            publishing = true
                                            val res = withContext(Dispatchers.IO) { CommunityRepository.deleteGlobalChallengeRemote(context, gch.id) }
                                            publishing = false
                                            res.fold(
                                                onSuccess = { next ->
                                                    globalChallenges = next
                                                    onGlobalChallengesChanged(next)
                                                    statusMsg = "Челлендж удалён у всех пользователей"
                                                    Toast.makeText(context, "Удалено для всех", Toast.LENGTH_SHORT).show()
                                                },
                                                onFailure = {
                                                    statusMsg = "Ошибка: ${it.message}"
                                                    Toast.makeText(context, "Ошибка: ${it.message}", Toast.LENGTH_LONG).show()
                                                },
                                            )
                                        }
                                    },
                                ) { Icon(Icons.Rounded.Delete, "Удалить", tint = Color(0xFFF06A78)) }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (reviews.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = p.surface, modifier = Modifier.fillMaxWidth()) {
                            Text("Отзывов для модерации пока нет.", color = p.textMuted, modifier = Modifier.padding(18.dp))
                        }
                    }
                } else {
                    items(reviews, key = { it.id }) { r ->
                        Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth().animateItem()) {
                            Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${r.teacher} · ★ ${r.rating}", fontWeight = FontWeight.SemiBold, color = p.textPrimary, fontSize = 14.sp)
                                    Text(r.text, color = p.textMuted, fontSize = 13.sp)
                                    Text(r.date, color = p.textMuted.copy(alpha = 0.7f), fontSize = 11.sp)
                                }
                                IconButton(
                                    enabled = !publishing,
                                    onClick = {
                                        if (token.isBlank()) {
                                            launchOneTapGitHubLogin()
                                            return@IconButton
                                        }
                                        scope.launch {
                                            publishing = true
                                            val res = withContext(Dispatchers.IO) { CommunityRepository.deleteReviewRemote(context, r.id) }
                                            publishing = false
                                            res.fold(
                                                onSuccess = {
                                                    reviews = it
                                                    statusMsg = "Отзыв скрыт и удалён глобально"
                                                    Toast.makeText(context, "Отзыв удалён для всех", Toast.LENGTH_SHORT).show()
                                                },
                                                onFailure = {
                                                    statusMsg = "Ошибка удаления: ${it.message}"
                                                    Toast.makeText(context, "Ошибка: ${it.message}", Toast.LENGTH_LONG).show()
                                                },
                                            )
                                        }
                                    },
                                ) { Icon(Icons.Rounded.Delete, "Удалить", tint = Color(0xFFF06A78)) }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Реальная аудитория", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            loadingUsage = true
                                            usageStats = withContext(Dispatchers.IO) { CommunityRepository.fetchUsageStats(context) }
                                            loadingUsage = false
                                        }
                                    },
                                    enabled = !loadingUsage,
                                    modifier = Modifier.size(32.dp),
                                ) { Icon(Icons.Rounded.Refresh, "Обновить", tint = p.accent, modifier = Modifier.size(18.dp)) }
                            }
                            val st = usageStats
                            if (loadingUsage && st == null) {
                                Text("Загружаем статистику...", fontSize = 13.sp, color = p.textMuted)
                            } else if (st != null) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(shape = RoundedCornerShape(14.dp), color = p.elevated, modifier = Modifier.weight(1f)) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text("Всего", fontSize = 11.5.sp, color = p.textMuted)
                                            Text("${st.totalUnique}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                                        }
                                    }
                                    Surface(shape = RoundedCornerShape(14.dp), color = p.elevated, modifier = Modifier.weight(1f)) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text("Сегодня", fontSize = 11.5.sp, color = p.textMuted)
                                            Text("${st.activeToday}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF52D18A))
                                        }
                                    }
                                    Surface(shape = RoundedCornerShape(14.dp), color = p.elevated, modifier = Modifier.weight(1f)) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text("За 7 дн.", fontSize = 11.5.sp, color = p.textMuted)
                                            Text("${st.activeLast7Days}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.accent)
                                        }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Android: ${st.androidUsers}", fontSize = 13.sp, color = p.textPrimary)
                                    Text("Веб / iOS PWA: ${st.webUsers}", fontSize = 13.sp, color = p.textPrimary)
                                }
                                if (st.byVersion.isNotEmpty()) {
                                    HorizontalDivider(color = p.border)
                                    Text("По версиям:", fontSize = 12.sp, color = p.textMuted)
                                    st.byVersion.entries.take(5).forEach { (ver, cnt) ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("v$ver", fontSize = 13.sp, color = p.textPrimary)
                                            Text("$cnt чел.", fontSize = 13.sp, color = p.accent, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                                Text("Анонимный подсчёт уникальных установок (1 пинг в сутки, 0 личных данных).", fontSize = 11.5.sp, color = p.textMuted)
                            }
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Диагностика VPN-обхода и зеркал is-a.dev", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                            health.forEach { (name, st) ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(name, fontSize = 13.sp, color = p.textPrimary)
                                    val good = st.startsWith("OK") || st == "активен" || st == "выключен" || st.contains("зеркало")
                                    Text(st, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (good) Color(0xFF52D18A) else Color(0xFFF06A78))
                                }
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        checkingHealth = true
                                        health = withContext(Dispatchers.IO) { CommunityRepository.checkMirrorsHealth(context) }
                                        checkingHealth = false
                                    }
                                },
                                enabled = !checkingHealth,
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                            ) { Text(if (checkingHealth) "Проверяем..." else "Проверить связь и VPN-обход") }

                            OutlinedButton(
                                onClick = {
                                    CommunityRepository.clearAllCaches(context)
                                    Toast.makeText(context, "Кэш очищен", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                            ) { Text("Сбросить локальный кэш", color = Color(0xFFF06A78)) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherReviewsScreen(
    p: AppPalette,
    bundle: ScheduleBundle?,
    isAdmin: Boolean = false,
    isIaisLoggedIn: Boolean = false,
    onOpenIais: () -> Unit = {},
    onOpenAdmin: () -> Unit = {},
    onOpenDrawer: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reviews by remember { mutableStateOf(CommunityRepository.getCachedReviews(context)) }
    var loading by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showAddSheet by remember { mutableStateOf(false) }
    var showNeedIaisDialog by remember { mutableStateOf(false) }
    var selectedTeacherForAdd by remember { mutableStateOf("") }
    var selectedTeacherProfile by remember { mutableStateOf<String?>(null) }
    var reviewToDelete by remember { mutableStateOf<TeacherReview?>(null) }
    var deletingId by remember { mutableStateOf<String?>(null) }

    fun requestAddReview(preset: String) {
        if (!isIaisLoggedIn) {
            showNeedIaisDialog = true
        } else {
            selectedTeacherForAdd = preset
            showAddSheet = true
        }
    }

    fun refresh() {
        scope.launch {
            loading = true
            reviews = withContext(Dispatchers.IO) { CommunityRepository.fetchReviews(context) }
            loading = false
        }
    }

    val allKnownTeachers = remember(bundle, reviews) {
        val set = linkedSetOf<String>()
        if (bundle != null) {
            for (l in bundle.numerator.flatten() + bundle.denominator.flatten()) {
                val t = l.lecturer.trim()
                if (t.length > 3) set.add(t)
            }
        }
        for (r in reviews) {
            val t = r.teacher.trim()
            if (t.length > 3) set.add(t)
        }
        set.sorted()
    }

    val reviewsByTeacher = remember(reviews) {
        reviews.groupBy { it.teacher.trim().lowercase() }
    }

    LaunchedEffect(Unit) { refresh() }

    val matchingTeachers = remember(allKnownTeachers, query, reviewsByTeacher) {
        val q = query.trim().lowercase()
        if (q.isBlank()) {
            allKnownTeachers.sortedByDescending { reviewsByTeacher[it.lowercase()]?.size ?: 0 }.take(10)
        } else {
            allKnownTeachers.filter { it.lowercase().contains(q) }.take(12)
        }
    }

    val filtered = remember(reviews, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) reviews else reviews.filter { it.teacher.lowercase().contains(q) || it.text.lowercase().contains(q) }
    }

    // Режим просмотра конкретного преподавателя (все его оценки и отзывы)
    val profileTeacher = selectedTeacherProfile
    if (profileTeacher != null) {
        val teacherReviews = remember(reviews, profileTeacher) {
            val key = profileTeacher.trim().lowercase()
            reviews.filter { it.teacher.trim().lowercase() == key }
        }
        val avgRating = remember(teacherReviews) {
            if (teacherReviews.isEmpty()) 0f else teacherReviews.map { it.rating }.average().toFloat()
        }
        val dist = remember(teacherReviews) {
            (5 downTo 1).map { star -> star to teacherReviews.count { it.rating == star } }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(onClick = { selectedTeacherProfile = null }) {
                            Icon(Icons.Rounded.ChevronLeft, "Все преподаватели", tint = p.textPrimary)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                profileTeacher,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Все оценки и отзывы",
                                fontSize = 12.sp,
                                color = p.textMuted,
                            )
                        }
                    }
                    FilledTonalIconButton(
                        onClick = { requestAddReview(profileTeacher) },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(Icons.Rounded.Add, "Добавить отзыв", tint = p.accent)
                    }
                }
            }

            // Сводка оценок и распределение по звёздам
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = p.surface,
                    border = BorderStroke(1.dp, p.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(88.dp),
                        ) {
                            Text(
                                if (teacherReviews.isEmpty()) "—" else String.format("%.1f", avgRating),
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.textPrimary,
                            )
                            Text(
                                if (teacherReviews.isEmpty()) "нет оценок" else "★".repeat(avgRating.toInt().coerceIn(1, 5)),
                                fontSize = 13.sp,
                                color = Color(0xFFFFD88A),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${teacherReviews.size} отз.",
                                fontSize = 11.5.sp,
                                color = p.textMuted,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            val total = teacherReviews.size.coerceAtLeast(1)
                            dist.forEach { (star, count) ->
                                val frac = count.toFloat() / total.toFloat()
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text("$star★", fontSize = 11.5.sp, color = p.textMuted, modifier = Modifier.width(22.dp))
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(p.elevated)
                                    ) {
                                        if (count > 0) {
                                            Box(
                                                Modifier
                                                    .fillMaxWidth(frac)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(Color(0xFFFFD88A))
                                            )
                                        }
                                    }
                                    Text("$count", fontSize = 11.5.sp, color = p.textMuted, modifier = Modifier.width(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { requestAddReview(profileTeacher) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.RateReview, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Оставить отзыв об этом преподавателе")
                }
            }

            if (teacherReviews.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = p.surface,
                        border = BorderStroke(1.dp, p.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "Об этом преподавателе пока нет отзывов. Станьте первым!",
                            color = p.textMuted,
                            fontSize = 13.5.sp,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            } else {
                items(teacherReviews, key = { it.id }) { r ->
                    ReviewCardItem(
                        p = p,
                        review = r,
                        isAdmin = isAdmin,
                        deleting = deletingId == r.id,
                        showTeacherName = false,
                        onTeacherClick = null,
                        onDeleteClick = { reviewToDelete = r },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.ChevronLeft, "Назад", tint = p.textPrimary) }
                        Column {
                            Text("Преподаватели", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary, maxLines = 1)
                            Text("Выберите преподавателя или читайте отзывы", fontSize = 12.sp, color = p.textMuted, maxLines = 1)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { refresh() }, enabled = !loading) {
                            Icon(Icons.Rounded.Refresh, "Обновить", tint = p.accent)
                        }
                        FilledTonalIconButton(
                            onClick = { requestAddReview(matchingTeachers.firstOrNull() ?: "") },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(Icons.Rounded.Add, "Добавить отзыв", tint = p.accent)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text("Поиск по фамилии (например Старков)...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = p.textMuted) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Очистить", tint = p.textMuted) }
                        }
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                )
            }

            if (matchingTeachers.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (query.isBlank()) "Преподаватели (нажмите для оценок и отзывов)" else "Найденные преподаватели",
                            fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.textMuted,
                        )
                        matchingTeachers.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pair.forEach { fullFio ->
                                    val tRevs = reviewsByTeacher[fullFio.lowercase()].orEmpty()
                                    val tAvg = if (tRevs.isEmpty()) null else tRevs.map { it.rating }.average()
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = p.elevated,
                                        border = BorderStroke(1.dp, if (tRevs.isNotEmpty()) p.border else Color.Transparent),
                                        modifier = Modifier.weight(1f).clickable { selectedTeacherProfile = fullFio },
                                    ) {
                                        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                fullFio,
                                                fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                if (tAvg != null) "★ ${String.format("%.1f", tAvg)} · ${tRevs.size} отз." else "Нет отзывов",
                                                fontSize = 11.sp,
                                                color = if (tAvg != null) Color(0xFFFFD88A) else p.textMuted,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (loading) "Загружаем отзывы..." else "Отзывов пока нет. Нажмите на преподавателя выше или на «+» сверху.",
                            color = p.textMuted,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { r ->
                    ReviewCardItem(
                        p = p,
                        review = r,
                        isAdmin = isAdmin,
                        deleting = deletingId == r.id,
                        showTeacherName = true,
                        onTeacherClick = { selectedTeacherProfile = r.teacher },
                        onDeleteClick = { reviewToDelete = r },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    // Диалог, если пользователь пытается оставить отзыв без входа через ИАИС
    if (showNeedIaisDialog) {
        AlertDialog(
            onDismissRequest = { showNeedIaisDialog = false },
            containerColor = p.surface,
            titleContentColor = p.textPrimary,
            textContentColor = p.textMuted,
            title = { Text("Нужен вход через ИАИС", fontWeight = FontWeight.SemiBold) },
            text = { Text("Оставлять отзывы о преподавателях могут только студенты ПетрГУ, вошедшие через ИАИС.") },
            confirmButton = {
                Button(onClick = { showNeedIaisDialog = false; onOpenIais() }) {
                    Text("Войти в ИАИС")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNeedIaisDialog = false }) {
                    Text("Отмена", color = p.textMuted)
                }
            },
        )
    }

    // Подтверждение удаления отзыва для админа
    val toDel = reviewToDelete
    if (isAdmin && toDel != null) {
        AlertDialog(
            onDismissRequest = { if (deletingId == null) reviewToDelete = null },
            containerColor = p.surface,
            titleContentColor = p.textPrimary,
            textContentColor = p.textMuted,
            title = { Text("Удалить отзыв?", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(toDel.teacher, color = p.textPrimary, fontWeight = FontWeight.Medium, fontSize = 13.5.sp)
                    Text("«${toDel.text}»", fontSize = 13.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    Text("Отзыв будет удалён у всех пользователей.", fontSize = 12.sp, color = Color(0xFFF06A78))
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD94A5A)),
                    enabled = deletingId == null,
                    onClick = {
                        scope.launch {
                            deletingId = toDel.id
                            val res = withContext(Dispatchers.IO) {
                                CommunityRepository.deleteReviewRemote(context, toDel.id)
                            }
                            deletingId = null
                            reviewToDelete = null
                            res.fold(
                                onSuccess = { next ->
                                    reviews = next
                                    Toast.makeText(context, "Отзыв удалён у всех пользователей", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { e ->
                                    if (e is CommunityRepository.NeedGitHubAuthException) {
                                        Toast.makeText(context, "Подключите GitHub в Админ-панели для удаления", Toast.LENGTH_LONG).show()
                                        onOpenAdmin()
                                    } else {
                                        Toast.makeText(context, e.message ?: "Ошибка удаления", Toast.LENGTH_LONG).show()
                                    }
                                },
                            )
                        }
                    },
                ) { Text(if (deletingId != null) "Удаляем..." else "Удалить") }
            },
            dismissButton = {
                TextButton(enabled = deletingId == null, onClick = { reviewToDelete = null }) {
                    Text("Отмена", color = p.textMuted)
                }
            },
        )
    }

    if (showAddSheet) {
        var teacherDraft by remember { mutableStateOf(selectedTeacherForAdd) }
        var textDraft by remember { mutableStateOf("") }
        var rating by remember { mutableIntStateOf(5) }
        var submitting by remember { mutableStateOf(false) }
        var errMsg by remember { mutableStateOf<String?>(null) }

        val suggestions = remember(teacherDraft, allKnownTeachers) {
            val q = teacherDraft.trim().lowercase()
            if (q.length < 2) emptyList()
            else allKnownTeachers.filter { it.lowercase().contains(q) && !it.equals(teacherDraft.trim(), ignoreCase = true) }.take(4)
        }

        ModalBottomSheet(onDismissRequest = { if (!submitting) showAddSheet = false }, containerColor = p.surface, contentColor = p.textPrimary) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Новый отзыв о преподавателе", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Отзыв сразу увидят все пользователи приложения. Мат и оскорбления блокируются.", fontSize = 12.sp, color = p.textMuted)
                OutlinedTextField(
                    value = teacherDraft,
                    onValueChange = { teacherDraft = it; errMsg = null },
                    label = { Text("Фамилия / ФИО преподавателя") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                )
                if (suggestions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        suggestions.forEach { sug ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = p.elevated,
                                modifier = Modifier.fillMaxWidth().clickable { teacherDraft = sug },
                            ) {
                                Text(sug, fontSize = 13.sp, color = p.accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Оценка:", fontSize = 13.sp, color = p.textMuted)
                    (1..5).forEach { star ->
                        FilterChip(selected = rating == star, onClick = { rating = star }, label = { Text("$star★", fontSize = 12.sp) })
                    }
                }
                OutlinedTextField(
                    value = textDraft,
                    onValueChange = { textDraft = it; errMsg = null },
                    label = { Text("Комментарий") },
                    placeholder = { Text("Как принимает зачёты, понятно ли объясняет...") },
                    minLines = 3, maxLines = 5,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                )
                if (errMsg != null) {
                    Text(errMsg!!, color = Color(0xFFF06A78), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = {
                        scope.launch {
                            submitting = true
                            errMsg = null
                            val res = withContext(Dispatchers.IO) {
                                CommunityRepository.submitReview(context, teacherDraft, rating, textDraft)
                            }
                            submitting = false
                            res.fold(
                                onSuccess = { next ->
                                    reviews = next
                                    showAddSheet = false
                                    Toast.makeText(context, "Отзыв опубликован для всех!", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { e -> errMsg = e.message },
                            )
                        }
                    },
                    enabled = !submitting,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                ) { Text(if (submitting) "Отправляем..." else "Опубликовать отзыв") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ReviewCardItem(
    p: AppPalette,
    review: TeacherReview,
    isAdmin: Boolean,
    deleting: Boolean,
    showTeacherName: Boolean,
    onTeacherClick: (() -> Unit)?,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = p.surface,
        border = BorderStroke(1.dp, p.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showTeacherName) {
                    Text(
                        review.teacher,
                        fontWeight = FontWeight.SemiBold,
                        color = p.accent,
                        fontSize = 14.5.sp,
                        modifier = Modifier
                            .weight(1f)
                            .let { m -> if (onTeacherClick != null) m.clickable { onTeacherClick() } else m },
                    )
                } else {
                    Text(
                        "${review.author} · ${review.date}",
                        color = p.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("★ ${review.rating}/5", color = Color(0xFFFFD88A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (isAdmin) {
                        IconButton(
                            onClick = onDeleteClick,
                            enabled = !deleting,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Удалить отзыв",
                                tint = Color(0xFFF06A78),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            Text(ProfanityFilter.sanitize(review.text), color = p.textPrimary.copy(alpha = 0.88f), fontSize = 13.5.sp, lineHeight = 19.sp)
            if (showTeacherName) {
                Text("${review.author} · ${review.date}", color = p.textMuted.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        }
    }
}
