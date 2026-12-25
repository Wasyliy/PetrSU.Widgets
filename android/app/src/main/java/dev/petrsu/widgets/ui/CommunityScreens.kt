package dev.petrsu.widgets.ui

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
                        IconButton(onClick = onOpenAdmin) { Icon(Icons.Rounded.AdminPanelSettings, "Админка", tint = p.accent) }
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

    var list by remember { mutableStateOf(CommunityRepository.getCachedAnnouncements(context)) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("info") }
    var pinned by remember { mutableStateOf(false) }
    var token by remember { mutableStateOf(CommunityRepository.getAdminToken(context)) }
    var publishing by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        list = withContext(Dispatchers.IO) { CommunityRepository.fetchAnnouncements(context) }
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
                    Text("Авторизован аккаунт ИАИС 2621142", fontSize = 12.5.sp, color = Color(0xFF52D18A))
                }
            }
        }

        // Новое объявление
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Создать объявление", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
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
                            val updated = listOf(item) + list
                            list = updated
                            CommunityRepository.saveLocalAnnouncements(context, updated)
                            title = ""; body = ""; pinned = false
                            statusMsg = "Добавлено в список. Нажмите «Опубликовать для всех»."
                        },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                    ) { Text("Добавить в ленту") }
                }
            }
        }

        // Публикация в GitHub (для всех пользователей без VPS)
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Публикация для всех пользователей", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                    Text(
                        "Токен хранится только на вашем телефоне и нужен для обновления docs/api/announcements.json на GitHub.",
                        fontSize = 12.sp, color = p.textMuted,
                    )
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it; CommunityRepository.saveAdminToken(context, it) },
                        label = { Text("GitHub Personal Access Token") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    )
                    if (statusMsg != null) Text(statusMsg!!, fontSize = 12.5.sp, color = p.accent)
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
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                    ) { Text(if (publishing) "Публикация..." else "Опубликовать для всех") }
                }
            }
        }

        item { Text("Текущие объявления (${list.size})", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary) }
        items(list, key = { it.id }) { a ->
            Surface(shape = RoundedCornerShape(14.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(a.title, fontWeight = FontWeight.SemiBold, color = p.textPrimary, fontSize = 14.sp)
                        Text(a.date, color = p.textMuted, fontSize = 11.5.sp)
                    }
                    IconButton(onClick = {
                        val next = list.filterNot { it.id == a.id }
                        list = next
                        CommunityRepository.saveLocalAnnouncements(context, next)
                        statusMsg = "Удалено локально. Нажмите «Опубликовать для всех»."
                    }) { Icon(Icons.Rounded.Delete, "Удалить", tint = Color(0xFFF06A78)) }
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
    val scope = rememberCoroutineScope()
    var reviews by remember { mutableStateOf(CommunityRepository.getCachedReviews(context)) }
    var query by remember { mutableStateOf("") }
    var showAddSheet by remember { mutableStateOf(false) }
    var selectedTeacher by remember { mutableStateOf("") }

    val teachersFromSchedule = remember(bundle) {
        if (bundle == null) emptyList()
        else (bundle.numerator.flatten() + bundle.denominator.flatten())
            .map { it.lecturer.trim() }
            .filter { it.length > 3 }
            .distinct()
            .sorted()
    }

    LaunchedEffect(Unit) {
        reviews = withContext(Dispatchers.IO) { CommunityRepository.fetchReviews(context) }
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.Menu, "Меню", tint = p.textPrimary) }
                    Column {
                        Text("Преподаватели", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text("Отзывы студентов с фильтром мата", fontSize = 12.5.sp, color = p.textMuted)
                    }
                }
                FilledTonalButton(onClick = { selectedTeacher = teachersFromSchedule.firstOrNull() ?: ""; showAddSheet = true }, shape = RoundedCornerShape(99.dp)) {
                    Text("+ Отзыв", fontSize = 12.5.sp)
                }
            }
        }

        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("Поиск преподавателя...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = p.textMuted) },
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
            )
        }

        if (teachersFromSchedule.isNotEmpty() && query.isBlank()) {
            item {
                Text("Из вашего расписания", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = p.textMuted)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    teachersFromSchedule.take(3).forEach { t ->
                        FilterChip(
                            selected = false,
                            onClick = { selectedTeacher = t; showAddSheet = true },
                            label = { Text(t.substringBefore(" "), fontSize = 12.sp) },
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Text("Отзывов пока нет. Будьте первым — нажмите «+ Отзыв».", color = p.textMuted, modifier = Modifier.padding(20.dp))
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

        ModalBottomSheet(onDismissRequest = { showAddSheet = false }, containerColor = p.surface, contentColor = p.textPrimary) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Новый отзыв о преподавателе", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Мат и оскорбления автоматически блокируются фильтром.", fontSize = 12.sp, color = p.textMuted)
                OutlinedTextField(value = teacherDraft, onValueChange = { teacherDraft = it }, label = { Text("ФИО преподавателя") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Оценка:", fontSize = 13.sp, color = p.textMuted)
                    (1..5).forEach { star ->
                        FilterChip(selected = rating == star, onClick = { rating = star }, label = { Text("$star ★", fontSize = 12.sp) })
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
