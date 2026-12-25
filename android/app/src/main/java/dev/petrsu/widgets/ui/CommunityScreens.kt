package dev.petrsu.widgets.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.Menu, "Меню", tint = p.textPrimary) }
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
                    Text("Объявлений пока нет.", color = p.textMuted, modifier = Modifier.padding(20.dp))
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
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(8.dp), color = badgeColor.copy(alpha = 0.16f)) {
                                Text(
                                    (if (a.pinned) "📌 " else "") + badgeLabel,
                                    color = badgeColor, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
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

@Composable
fun AdminScreen(
    p: AppPalette,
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

    var adminTab by remember { mutableIntStateOf(0) } // 0 = Объявления, 1 = Отзывы, 2 = Инструменты
    var list by remember { mutableStateOf(CommunityRepository.getCachedAnnouncements(context)) }
    var reviews by remember { mutableStateOf(CommunityRepository.getCachedReviews(context)) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("info") }
    var pinned by remember { mutableStateOf(false) }
    var token by remember { mutableStateOf(CommunityRepository.getAdminToken(context)) }
    var publishing by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var health by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var checkingHealth by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        list = withContext(Dispatchers.IO) { CommunityRepository.fetchAnnouncements(context) }
        reviews = withContext(Dispatchers.IO) { CommunityRepository.fetchReviews(context) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.Menu, "Меню", tint = p.textPrimary) }
                Column {
                    Text("Админ-панель", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                    Text("ИАИС 2621142 · управление приложением", fontSize = 12.5.sp, color = Color(0xFF52D18A))
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = adminTab == 0, onClick = { adminTab = 0 }, label = { Text("Объявления (${list.size})", fontSize = 12.sp) })
                FilterChip(selected = adminTab == 1, onClick = { adminTab = 1 }, label = { Text("Отзывы (${reviews.size})", fontSize = 12.sp) })
                FilterChip(selected = adminTab == 2, onClick = { adminTab = 2 }, label = { Text("Сеть и кэш", fontSize = 12.sp) })
            }
        }

        if (adminTab == 0) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Новое объявление", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        // Быстрые шаблоны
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
                                val updated = CommunityRepository.addLocalAnnouncement(context, item)
                                list = updated
                                title = ""; body = ""; pinned = false
                                if (token.isNotBlank()) {
                                    scope.launch {
                                        publishing = true
                                        statusMsg = "Добавлено и публикуем для всех..."
                                        val res = withContext(Dispatchers.IO) { CommunityRepository.publishAnnouncementsToGitHub(context, updated) }
                                        publishing = false
                                        statusMsg = res.fold(onSuccess = { it }, onFailure = { "Сохранено локально. GitHub: ${it.message}" })
                                    }
                                } else {
                                    statusMsg = "Добавлено в ленту! Чтобы увидели все — укажите GitHub Token ниже."
                                    Toast.makeText(context, "Объявление добавлено", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !publishing,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                        ) { Text(if (token.isNotBlank()) "Добавить и опубликовать для всех" else "Добавить объявление") }
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Синхронизация с GitHub (для всех)", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        OutlinedTextField(
                            value = token,
                            onValueChange = { token = it; CommunityRepository.saveAdminToken(context, it) },
                            label = { Text("GitHub Personal Access Token") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                        )
                        if (statusMsg != null) Text(statusMsg!!, fontSize = 12.5.sp, color = p.accent)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        publishing = true
                                        statusMsg = "Публикуем..."
                                        val res = withContext(Dispatchers.IO) { CommunityRepository.publishAnnouncementsToGitHub(context, list) }
                                        publishing = false
                                        statusMsg = res.fold(onSuccess = { it }, onFailure = { "Ошибка: ${it.message}" })
                                    }
                                },
                                enabled = !publishing,
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(99.dp),
                            ) { Text(if (publishing) "..." else "Опубликовать") }
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("announcements.json", CommunityRepository.serializeAnnouncements(list)))
                                    Toast.makeText(context, "JSON скопирован", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(99.dp),
                            ) { Text("JSON") }
                        }
                    }
                }
            }

            items(list, key = { it.id }) { a ->
                Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text((if (a.pinned) "📌 " else "") + a.title, fontWeight = FontWeight.SemiBold, color = p.textPrimary, fontSize = 14.sp)
                            Text(a.date, color = p.textMuted, fontSize = 11.5.sp)
                        }
                        IconButton(onClick = {
                            list = CommunityRepository.deleteLocalAnnouncement(context, a.id)
                            statusMsg = "Удалено. Нажмите «Опубликовать» для синхронизации."
                        }) { Icon(Icons.Rounded.Delete, "Удалить", tint = Color(0xFFF06A78)) }
                    }
                }
            }
        } else if (adminTab == 1) {
            // Модерация отзывов
            if (reviews.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = p.surface, modifier = Modifier.fillMaxWidth()) {
                        Text("Отзывов для модерации пока нет.", color = p.textMuted, modifier = Modifier.padding(18.dp))
                    }
                }
            } else {
                items(reviews, key = { it.id }) { r ->
                    Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${r.teacher} · ★ ${r.rating}", fontWeight = FontWeight.SemiBold, color = p.textPrimary, fontSize = 14.sp)
                                Text(r.text, color = p.textMuted, fontSize = 13.sp)
                                Text(r.date, color = p.textMuted.copy(alpha = 0.7f), fontSize = 11.sp)
                            }
                            IconButton(onClick = {
                                reviews = CommunityRepository.deleteReview(context, r.id)
                                Toast.makeText(context, "Отзыв удалён", Toast.LENGTH_SHORT).show()
                            }) { Icon(Icons.Rounded.Delete, "Удалить", tint = Color(0xFFF06A78)) }
                        }
                    }
                }
            }
        } else {
            // Диагностика зеркал и сброс кэша
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Диагностика зеркал (VPN-обход)", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        health.forEach { (name, st) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(name, fontSize = 13.sp, color = p.textPrimary)
                                Text(st, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (st.startsWith("OK")) Color(0xFF52D18A) else Color(0xFFF06A78))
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
                        ) { Text(if (checkingHealth) "Проверяем..." else "Проверить доступность серверов") }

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherReviewsScreen(
    p: AppPalette,
    bundle: ScheduleBundle?,
    onOpenDrawer: () -> Unit,
) {
    val context = LocalContext.current
    var reviews by remember { mutableStateOf(CommunityRepository.getCachedReviews(context)) }
    var query by remember { mutableStateOf("") }
    var showAddSheet by remember { mutableStateOf(false) }
    var selectedTeacher by remember { mutableStateOf("") }

    // Полный список ФИО преподавателей из расписания + из существующих отзывов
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

    LaunchedEffect(Unit) {
        reviews = withContext(Dispatchers.IO) { CommunityRepository.fetchReviews(context) }
    }

    val matchingTeachers = remember(allKnownTeachers, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) allKnownTeachers.take(6)
        else allKnownTeachers.filter { it.lowercase().contains(q) }.take(8)
    }

    val filtered = remember(reviews, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) reviews else reviews.filter { it.teacher.lowercase().contains(q) || it.text.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.Menu, "Меню", tint = p.textPrimary) }
                    Column {
                        Text("Преподаватели", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary, maxLines = 1)
                        Text("Отзывы с фильтром мата", fontSize = 12.sp, color = p.textMuted, maxLines = 1)
                    }
                }
                // Аккуратная компактная кнопка добавления отзыва
                FilledTonalIconButton(
                    onClick = { selectedTeacher = matchingTeachers.firstOrNull() ?: ""; showAddSheet = true },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(Icons.Rounded.Add, "Добавить отзыв", tint = p.accent)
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

        // Живые подсказки преподавателей по фамилии — нажал и сразу пишешь отзыв!
        if (matchingTeachers.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (query.isBlank()) "Ваши преподаватели (нажмите для отзыва)" else "Найденные преподаватели",
                        fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.textMuted,
                    )
                    matchingTeachers.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { fullFio ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = p.elevated,
                                    modifier = Modifier.weight(1f).clickable { selectedTeacher = fullFio; showAddSheet = true },
                                ) {
                                    Text(
                                        fullFio,
                                        fontSize = 12.sp, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    )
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
                    Text("Отзывов пока нет. Нажмите на преподавателя выше или на «+» сверху.", color = p.textMuted, modifier = Modifier.padding(20.dp))
                }
            }
        } else {
            items(filtered, key = { it.id }) { r ->
                Surface(shape = RoundedCornerShape(16.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(r.teacher, fontWeight = FontWeight.SemiBold, color = p.textPrimary, fontSize = 14.5.sp, modifier = Modifier.weight(1f))
                            Text("★ ${r.rating}/5", color = Color(0xFFFFD88A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(ProfanityFilter.sanitize(r.text), color = p.textMuted, fontSize = 13.5.sp, lineHeight = 19.sp)
                        Text("${r.author} · ${r.date}", color = p.textMuted.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        var teacherDraft by remember { mutableStateOf(selectedTeacher) }
        var textDraft by remember { mutableStateOf("") }
        var rating by remember { mutableIntStateOf(5) }
        var errMsg by remember { mutableStateOf<String?>(null) }

        val suggestions = remember(teacherDraft, allKnownTeachers) {
            val q = teacherDraft.trim().lowercase()
            if (q.length < 2) emptyList()
            else allKnownTeachers.filter { it.lowercase().contains(q) && !it.equals(teacherDraft.trim(), ignoreCase = true) }.take(4)
        }

        ModalBottomSheet(onDismissRequest = { showAddSheet = false }, containerColor = p.surface, contentColor = p.textPrimary) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Новый отзыв о преподавателе", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Введите фамилию — полное ФИО подставится автоматически. Мат и оскорбления блокируются.", fontSize = 12.sp, color = p.textMuted)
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
                        val res = CommunityRepository.addLocalReview(context, teacherDraft, rating, textDraft)
                        res.fold(
                            onSuccess = { next ->
                                reviews = next
                                showAddSheet = false
                                Toast.makeText(context, "Отзыв добавлен", Toast.LENGTH_SHORT).show()
                            },
                            onFailure = { e -> errMsg = e.message },
                        )
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                ) { Text("Опубликовать отзыв") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
