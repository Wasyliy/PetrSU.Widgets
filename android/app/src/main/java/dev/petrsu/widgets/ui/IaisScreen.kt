package dev.petrsu.widgets.ui

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.petrsu.widgets.data.IaisClient
import dev.petrsu.widgets.data.IaisData
import dev.petrsu.widgets.data.SportSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val MotionStandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun IaisScreen(
    surfaceColor: Color,
    elevatedColor: Color,
    heroColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textMuted: Color,
    accentColor: Color,
    sportGoal: Int,
    onSportGoalChanged: (Int) -> Unit,
    onSportUpdated: (Int) -> Unit,
    onAuthChanged: (Boolean) -> Unit = {},
    onOpenDrawer: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showWebLogin by remember { mutableStateOf(false) }
    var iaisData by remember { mutableStateOf(IaisClient.getCachedData(context)) }
    var loading by remember { mutableStateOf(false) }
    var subTab by remember { mutableIntStateOf(0) } // 0 = Спорт, 1 = Уведомления, 2 = Зачётка

    fun loadIais() {
        scope.launch {
            loading = true
            val res = withContext(Dispatchers.IO) { IaisClient.fetchAll(context) }
            iaisData = res
            res.sport?.let { onSportUpdated(it.total) }
            onAuthChanged(IaisClient.isAdmin(context))
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        if (IaisClient.isLoggedIn(context)) loadIais()
    }

    if (showWebLogin) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Вход в ИАИС (Google / Keycloak)", fontWeight = FontWeight.SemiBold, color = textPrimary, fontSize = 15.sp)
                TextButton(onClick = {
                    IaisClient.saveWebViewCookies(context)
                    showWebLogin = false
                    loadIais()
                }) { Text("Готово", color = accentColor) }
            }
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                view?.evaluateJavascript(
                                    """(function(){
                                        var u = document.getElementById('username') || document.querySelector('input[name="username"]');
                                        if(u && !u.__petrsuHooked){
                                            u.__petrsuHooked = true;
                                            u.addEventListener('change', function(){ document.title = 'PETRSU_LOGIN:' + u.value; });
                                            u.addEventListener('input', function(){ if(u.value && u.value.length >= 6) document.title = 'PETRSU_LOGIN:' + u.value; });
                                        }
                                        var t = document.body ? document.body.innerText : '';
                                        var m = t.match(/\b(\d{6,9})@(?:[a-z0-9.-]+\.)?petrsu\.ru\b/i);
                                        if(m) return m[1];
                                        if(u && u.value) return u.value;
                                        return '';
                                    })();""".trimIndent()
                                ) { value ->
                                    val clean = value?.trim('"')?.trim() ?: ""
                                    if (clean.length >= 6) {
                                        IaisClient.saveStudentLogin(ctx, clean)
                                        onAuthChanged(IaisClient.isAdmin(ctx))
                                    }
                                }
                                if (url != null && url.startsWith("https://student.petrsu.ru") && !url.contains("auth")) {
                                    IaisClient.saveWebViewCookies(ctx)
                                    showWebLogin = false
                                    loadIais()
                                }
                            }
                        }
                        loadUrl("https://student.petrsu.ru/auth?authclient=keycloak")
                    }
                },
            )
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Rounded.ChevronLeft, "Назад", tint = textPrimary)
                }
                Column {
                    Text("ИАИС ПетрГУ", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                    Text("Спорт, уведомления и зачётка", fontSize = 12.5.sp, color = textMuted)
                }
            }
            if (iaisData.connected) {
                TextButton(onClick = {
                    IaisClient.clearSession(context)
                    onAuthChanged(false)
                    iaisData = IaisData(connected = false, sport = null, grades = emptyList(), notifications = emptyList())
                }) { Text("Выйти", color = Color(0xFFF07B88)) }
            }
        }

        if (iaisData.staleNotice != null) {
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(14.dp), color = elevatedColor, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(iaisData.staleNotice!!, fontSize = 12.sp, color = Color(0xFFFFD88A), modifier = Modifier.weight(1f))
                    TextButton(onClick = { showWebLogin = true }) { Text("Обновить вход", fontSize = 12.sp, color = accentColor) }
                }
            }
        }

        if (!iaisData.connected) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(22.dp), color = surfaceColor, border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Войти в Цифровое пространство", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                    Text(
                        "Вход через официальный Keycloak / Google. Сессия сохраняется постоянно и не слетает при обновлении или проблемах сети.",
                        fontSize = 13.5.sp, color = textMuted, lineHeight = 19.sp,
                    )
                    Button(onClick = { showWebLogin = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp)) {
                        Text("Войти в ИАИС (Google / Keycloak)")
                    }
                }
            }
        } else {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text("Спорт") })
                FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text("Уведомл. (${iaisData.notifications.size})") })
                FilterChip(selected = subTab == 2, onClick = { subTab = 2 }, label = { Text("Зачётка") })
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { loadIais() }, enabled = !loading) {
                    Text(if (loading) "..." else "↻", fontSize = 16.sp, color = accentColor)
                }
            }

            AnimatedContent(
                targetState = subTab,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val forward = targetState > initialState
                    (fadeIn(tween(170, easing = MotionStandardEasing)) +
                        slideInHorizontally(tween(200, easing = MotionStandardEasing)) { if (forward) it / 9 else -it / 9 })
                        .togetherWith(
                            fadeOut(tween(110)) +
                                slideOutHorizontally(tween(160, easing = MotionStandardEasing)) { if (forward) -it / 12 else it / 12 }
                        )
                },
                label = "iaisSubTab",
            ) { currentSubTab ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                ) {
                    when (currentSubTab) {
                        0 -> {
                            val sport = iaisData.sport
                            if (sport == null) {
                                item {
                                    Surface(shape = RoundedCornerShape(18.dp), color = surfaceColor, modifier = Modifier.fillMaxWidth()) {
                                        Text("Данные по физкультуре ещё не загружены. Нажмите ↻.", color = textMuted, modifier = Modifier.padding(18.dp))
                                    }
                                }
                            } else {
                                item { SportRingHero(sport, sportGoal, heroColor, onSportGoalChanged) }
                                item {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        SportMetricCard("Нормативы", sport.normatives, surfaceColor, borderColor, textPrimary, textMuted, Modifier.weight(1f))
                                        SportMetricCard("Походы", sport.hikes, surfaceColor, borderColor, textPrimary, textMuted, Modifier.weight(1f))
                                    }
                                }
                                item {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        SportMetricCard("Доп. занятия", sport.extra, surfaceColor, borderColor, textPrimary, textMuted, Modifier.weight(1f))
                                        SportMetricCard("Прочая активность", sport.other, surfaceColor, borderColor, textPrimary, textMuted, Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        1 -> {
                            val notifs = iaisData.notifications
                            if (notifs.isEmpty()) {
                                item {
                                    Surface(shape = RoundedCornerShape(18.dp), color = surfaceColor, modifier = Modifier.fillMaxWidth()) {
                                        Text("Уведомлений из ИАИС пока нет.", color = textMuted, modifier = Modifier.padding(18.dp))
                                    }
                                }
                            } else {
                                items(notifs, key = { "${it.date}_${it.subject}_${it.text.hashCode()}" }) { n ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp), color = surfaceColor, border = BorderStroke(1.dp, borderColor),
                                        modifier = Modifier.fillMaxWidth().animateItem(),
                                    ) {
                                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                if (n.subject.isNotBlank()) {
                                                    Text(n.subject, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = textPrimary, modifier = Modifier.weight(1f))
                                                }
                                                if (n.date.isNotBlank()) {
                                                    Text(n.date, fontSize = 11.5.sp, color = accentColor, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                            Text(n.text, fontSize = 13.sp, color = if (n.subject.isNotBlank()) textMuted else textPrimary, lineHeight = 18.5.sp)
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            val grades = iaisData.grades
                            if (grades.isEmpty()) {
                                item {
                                    Surface(shape = RoundedCornerShape(18.dp), color = surfaceColor, modifier = Modifier.fillMaxWidth()) {
                                        Text("Записей в зачётной книжке пока нет.", color = textMuted, modifier = Modifier.padding(18.dp))
                                    }
                                }
                            } else {
                                items(grades, key = { "${it.subject}_${it.kind}_${it.grade}" }) { g ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp), color = surfaceColor, border = BorderStroke(1.dp, borderColor),
                                        modifier = Modifier.fillMaxWidth().animateItem(),
                                    ) {
                                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(g.subject, fontWeight = FontWeight.SemiBold, color = textPrimary, fontSize = 14.5.sp)
                                                Text(g.kind, color = textMuted, fontSize = 12.sp)
                                            }
                                            Surface(shape = RoundedCornerShape(10.dp), color = elevatedColor) {
                                                Text(g.grade, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SportRingHero(
    sport: SportSummary,
    goal: Int,
    heroColor: Color,
    onGoalChanged: (Int) -> Unit,
) {
    val safeGoal = goal.coerceAtLeast(1)
    val targetPct = (sport.total.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val animatedPct by animateFloatAsState(
        targetValue = targetPct,
        animationSpec = tween(420, easing = MotionStandardEasing),
        label = "sportPct",
    )
    val animatedTotal by animateIntAsState(
        targetValue = sport.total,
        animationSpec = tween(320, easing = MotionStandardEasing),
        label = "sportTotal",
    )
    val left = (safeGoal - sport.total).coerceAtLeast(0)
    Surface(shape = RoundedCornerShape(24.dp), color = heroColor, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Box(Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(Color(0x30FFFFFF), -90f, 360f, false, style = Stroke(16f, cap = StrokeCap.Round))
                    drawArc(Color(0xFFF07B9A), -90f, 360f * animatedPct, false, style = Stroke(16f, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$animatedTotal", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("из $safeGoal", color = Color(0xB8FFFFFF), fontSize = 10.sp)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text("Баллы за семестр", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (left > 0) "До зачёта ($safeGoal) ещё $left" else "Зачёт ($safeGoal) набран!",
                    color = Color(0xD6FFFFFF), fontSize = 13.sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Порог:", color = Color(0xA6FFFFFF), fontSize = 12.sp)
                    FilledTonalButton(
                        onClick = { onGoalChanged((safeGoal - 2).coerceAtLeast(10)) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(28.dp),
                    ) { Text("−", fontSize = 14.sp) }
                    Text("$safeGoal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    FilledTonalButton(
                        onClick = { onGoalChanged((safeGoal + 2).coerceAtMost(200)) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(28.dp),
                    ) { Text("+", fontSize = 14.sp) }
                }
            }
        }
    }
}

@Composable
private fun SportMetricCard(
    label: String,
    value: Int,
    surfaceColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textMuted: Color,
    modifier: Modifier = Modifier,
) {
    val animatedVal by animateIntAsState(value, tween(280, easing = MotionStandardEasing), label = "sm")
    Surface(shape = RoundedCornerShape(18.dp), color = surfaceColor, border = BorderStroke(1.dp, borderColor), modifier = modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, fontSize = 12.5.sp, color = textMuted)
            Text("$animatedVal", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textPrimary)
        }
    }
}
