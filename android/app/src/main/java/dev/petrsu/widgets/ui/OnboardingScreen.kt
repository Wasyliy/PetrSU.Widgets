package dev.petrsu.widgets.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.petrsu.widgets.AppPalette
import dev.petrsu.widgets.data.PetrsuRepository
import dev.petrsu.widgets.data.ScheduleBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OnboardingScreen(
    p: AppPalette,
    onCompleted: (group: String, subgroups: Map<String, String>) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(0) } // 0 = Выбор группы, 1 = Выбор подгрупп
    var query by remember { mutableStateOf("") }
    var groups by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var loadingGroups by remember { mutableStateOf(true) }
    var groupsError by remember { mutableStateOf<String?>(null) }

    var pickedGroup by remember { mutableStateOf("") }
    var loadingSched by remember { mutableStateOf(false) }
    var bundle by remember { mutableStateOf<ScheduleBundle?>(null) }
    var pickedSubgroups by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    fun loadGroupsList() {
        scope.launch {
            loadingGroups = true
            groupsError = null
            val res = withContext(Dispatchers.IO) { runCatching { PetrsuRepository.fetchGroups(context) }.getOrNull() }
            if (res != null && res.isNotEmpty()) {
                groups = res
            } else {
                groupsError = "Не удалось загрузить список групп. Введите номер группы вручную ниже."
            }
            loadingGroups = false
        }
    }

    LaunchedEffect(Unit) { loadGroupsList() }

    val filteredGroups by remember(groups, query) {
        derivedStateOf {
            val q = query.trim().lowercase()
            if (q.isBlank()) groups.take(60)
            else groups.filter { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }.take(60)
        }
    }

    fun selectGroupAndProceed(code: String) {
        val clean = code.trim()
        if (clean.isBlank()) return
        pickedGroup = clean
        step = 1
        scope.launch {
            loadingSched = true
            val b = withContext(Dispatchers.IO) {
                runCatching { PetrsuRepository.fetchBundle(context, clean) }.getOrNull()
            }
            bundle = b
            loadingSched = false
            // Если подгрупп в расписании нет, пользователь всё равно видит подтверждение и может сразу начать
        }
    }

    Surface(color = p.bg, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (step == 0) {
                Text("Добро пожаловать в PetrSU.Widgets", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary, lineHeight = 30.sp)
                Text(
                    "Выберите вашу учебную группу ПетрГУ — мы сразу загрузим расписание и найдём предметы с подгруппами.",
                    fontSize = 14.sp, color = p.textMuted, lineHeight = 20.sp,
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Номер группы (например 11101)...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = p.textMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                )

                if (groupsError != null) {
                    Surface(shape = RoundedCornerShape(14.dp), color = p.elevated, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(groupsError!!, fontSize = 13.sp, color = Color(0xFFFFD88A))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { loadGroupsList() }) { Text("Повторить") }
                                if (query.trim().length >= 4) {
                                    Button(onClick = { selectGroupAndProceed(query.trim()) }) {
                                        Text("Выбрать ${query.trim()}")
                                    }
                                }
                            }
                        }
                    }
                }

                if (loadingGroups) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(color = p.accent)
                            Text("Загружаем список групп ПетрГУ...", fontSize = 13.sp, color = p.textMuted)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        if (query.trim().length >= 4 && filteredGroups.none { it.first.equals(query.trim(), ignoreCase = true) }) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = p.hero,
                                    modifier = Modifier.fillMaxWidth().clickable { selectGroupAndProceed(query.trim()) },
                                ) {
                                    Row(Modifier.padding(15.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Использовать группу «${query.trim()}»", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Icon(Icons.Rounded.Check, null, tint = Color.White)
                                    }
                                }
                            }
                        }
                        items(filteredGroups, key = { it.first }) { (code, title) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = p.surface,
                                border = BorderStroke(1.dp, p.border),
                                modifier = Modifier.fillMaxWidth().clickable { selectGroupAndProceed(code) },
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(code, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                    Text(
                                        title, fontSize = 12.5.sp, color = p.textMuted,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 12.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Шаг 2: Выбор подгрупп
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { step = 0 }) { Icon(Icons.Rounded.ArrowBack, "Назад", tint = p.textPrimary) }
                    Column {
                        Text("Настройка подгрупп", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text("Группа $pickedGroup", fontSize = 13.sp, color = p.accent)
                    }
                }

                if (loadingSched) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(color = p.accent)
                            Text("Ищем предметы с подгруппами...", fontSize = 13.5.sp, color = p.textMuted)
                        }
                    }
                } else {
                    val multiSubjects = remember(bundle) { bundle?.let { PetrsuRepository.subjectsWithSubgroups(it) } ?: emptyMap() }
                    if (multiSubjects.isEmpty()) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Surface(shape = RoundedCornerShape(20.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Расписание готово", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                    Text(
                                        "В текущей неделе у группы $pickedGroup не найдено разделения на подгруппы. Если оно появится позже, вы всегда сможете выбрать подгруппу в разделе «Группа и подгруппы».",
                                        fontSize = 13.5.sp, color = p.textMuted, lineHeight = 19.sp,
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            "Отметьте свои подгруппы (английский, языки программирования и др.) — лишние пары скроются и в приложении, и в виджетах.",
                            fontSize = 13.5.sp, color = p.textMuted, lineHeight = 19.sp,
                        )
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(multiSubjects.entries.toList(), key = { it.key }) { (subject, sgList) ->
                                val current = pickedSubgroups[subject] ?: "all"
                                Surface(shape = RoundedCornerShape(16.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(subject, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                        val allOpts = listOf("all" to "Все") + sgList.map { it to it }
                                        allOpts.chunked(2).forEach { rowItems ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                rowItems.forEach { (k, lbl) ->
                                                    FilterChip(
                                                        selected = current == k,
                                                        onClick = { pickedSubgroups = if (k == "all") pickedSubgroups - subject else pickedSubgroups + (subject to k) },
                                                        label = { Text(lbl, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onCompleted(pickedGroup, pickedSubgroups) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(99.dp),
                    ) {
                        Text("Начать работу", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
