package dev.petrsu.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.petrsu.widgets.data.*
import dev.petrsu.widgets.ui.AdminScreen
import dev.petrsu.widgets.ui.AnnouncementsScreen
import dev.petrsu.widgets.ui.GkMapScreen
import dev.petrsu.widgets.ui.IaisScreen
import dev.petrsu.widgets.ui.OnboardingScreen
import dev.petrsu.widgets.ui.TeacherReviewsScreen
import dev.petrsu.widgets.ui.WidgetBuilderScreen
import dev.petrsu.widgets.widget.DayScheduleWidgetProvider
import dev.petrsu.widgets.widget.NextLessonWidgetProvider
import dev.petrsu.widgets.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class AppPalette(
    val id: String,
    val label: String,
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val elevated: Color,
    val navBg: Color,
    val hero: Color,
    val border: Color,
    val accent: Color,
    val pillBg: Color,
    val pillInk: Color,
    val textPrimary: Color,
    val textMuted: Color,
)

private val APP_PALETTES = listOf(
    AppPalette(
        id = "graphite", label = "Графит", isDark = true,
        bg = Color(0xFF0F1014), surface = Color(0xFF171920), elevated = Color(0xFF20232D),
        navBg = Color(0xFF14161C), hero = Color(0xFF243760), border = Color(0x18FFFFFF),
        accent = Color(0xFF8CB2FF), pillBg = Color(0xFFC5D4FF), pillInk = Color(0xFF0E1A36),
        textPrimary = Color(0xFFF2F3F6), textMuted = Color(0xFF939AA7),
    ),
    AppPalette(
        id = "glass", label = "Стекло", isDark = true,
        bg = Color(0xFF0C1322), surface = Color(0x28FFFFFF), elevated = Color(0x38FFFFFF),
        navBg = Color(0xFF10192D), hero = Color(0x4560A5FA), border = Color(0x42FFFFFF),
        accent = Color(0xFFA5D8FF), pillBg = Color(0xFFD0EBFF), pillInk = Color(0xFF0B1F3A),
        textPrimary = Color(0xFFF8FAFC), textMuted = Color(0xFFBBD0E8),
    ),
    AppPalette(
        id = "forest", label = "Карелия", isDark = true,
        bg = Color(0xFF0C1411), surface = Color(0xFF14201B), elevated = Color(0xFF1C2D26),
        navBg = Color(0xFF101A16), hero = Color(0xFF1B4332), border = Color(0x226EE7B7),
        accent = Color(0xFF6EE7B7), pillBg = Color(0xFFA7F3D0), pillInk = Color(0xFF064E3B),
        textPrimary = Color(0xFFECFDF5), textMuted = Color(0xFF93A89E),
    ),
    AppPalette(
        id = "midnight", label = "Полночь", isDark = true,
        bg = Color(0xFF0A101F), surface = Color(0xFF121B30), elevated = Color(0xFF1B2844),
        navBg = Color(0xFF0E1629), hero = Color(0xFF1E3A70), border = Color(0x2293C5FD),
        accent = Color(0xFF7DD3FC), pillBg = Color(0xFFBAE6FD), pillInk = Color(0xFF082F49),
        textPrimary = Color(0xFFF1F5F9), textMuted = Color(0xFF94A3B8),
    ),
    AppPalette(
        id = "espresso", label = "Янтарь", isDark = true,
        bg = Color(0xFF14110F), surface = Color(0xFF1E1916), elevated = Color(0xFF2A231E),
        navBg = Color(0xFF181412), hero = Color(0xFF4A3118), border = Color(0x24F6C177),
        accent = Color(0xFFF6C177), pillBg = Color(0xFFFDE6B8), pillInk = Color(0xFF2B1805),
        textPrimary = Color(0xFFF5EFEA), textMuted = Color(0xFFA6988D),
    ),
    AppPalette(
        id = "slate", label = "Гранит", isDark = true,
        bg = Color(0xFF121417), surface = Color(0xFF1B1E23), elevated = Color(0xFF252930),
        navBg = Color(0xFF16181D), hero = Color(0xFF3B2824), border = Color(0x20FCA5A5),
        accent = Color(0xFFE07A5F), pillBg = Color(0xFFFAD2C7), pillInk = Color(0xFF2E120B),
        textPrimary = Color(0xFFF4F4F5), textMuted = Color(0xFF9CA3AF),
    ),
    AppPalette(
        id = "amoled", label = "AMOLED", isDark = true,
        bg = Color(0xFF000000), surface = Color(0xFF101115), elevated = Color(0xFF1A1C22),
        navBg = Color(0xFF08090C), hero = Color(0xFF1E2F54), border = Color(0x1CFFFFFF),
        accent = Color(0xFF8CB2FF), pillBg = Color(0xFFC5D4FF), pillInk = Color(0xFF0E1A36),
        textPrimary = Color(0xFFFFFFFF), textMuted = Color(0xFF8C93A0),
    ),
    AppPalette(
        id = "light", label = "Бумага", isDark = false,
        bg = Color(0xFFF6F4EE), surface = Color(0xFFFFFFFF), elevated = Color(0xFFECE8DF),
        navBg = Color(0xFFFFFFFF), hero = Color(0xFF243760), border = Color(0x18181514),
        accent = Color(0xFF2850A8), pillBg = Color(0xFF243760), pillInk = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF16181D), textMuted = Color(0xFF606672),
    ),
)

private val NoteAmber = Color(0xFFFFD88A)
private val DeadlineRed = Color(0xFFF06A78)
private val ExamPurple = Color(0xFFC09BFF)
private val ImportantGreen = Color(0xFF52D18A)

// Дисциплина анимаций /design: cubic-bezier(0.2, 0, 0, 1), учёт prefers-reduced-motion
private val StandardMotionEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private fun isReducedMotionEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}.getOrDefault(false)

private val TelegramPlaneIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "TelegramPlane",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(21.2f, 4.4f)
            lineTo(2.9f, 11.5f)
            lineTo(9.6f, 14.1f)
            lineTo(18.2f, 7.6f)
            lineTo(11.9f, 15.6f)
            lineTo(11.6f, 20.1f)
            lineTo(14.9f, 17.0f)
            lineTo(18.5f, 19.7f)
            close()
        }
    }.build()
}

private fun tagColor(tag: String): Color = when (tag) {
    "deadline" -> DeadlineRed
    "exam" -> ExamPurple
    "important" -> ImportantGreen
    else -> NoteAmber
}

private fun tagLabel(tag: String): String = when (tag) {
    "deadline" -> "ДЕДЛАЙН"
    "exam" -> "КОНТРОЛЬНАЯ"
    "important" -> "ВАЖНО"
    else -> "ЗАМЕТКА"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PetrsuApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetrsuApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reducedMotion = remember { isReducedMotionEnabled(context) }

    var tab by remember { mutableIntStateOf(0) }
    var themeId by remember { mutableStateOf(PetrsuRepository.getAppTheme(context)) }
    val p = remember(themeId) { APP_PALETTES.firstOrNull { it.id == themeId } ?: APP_PALETTES[0] }

    var group by remember { mutableStateOf(PetrsuRepository.getSelectedGroup(context)) }
    var isIaisLoggedIn by remember { mutableStateOf(IaisClient.isLoggedIn(context)) }
    var isAdmin by remember { mutableStateOf(IaisClient.isAdmin(context)) }
    var bundle by remember { mutableStateOf(if (group.isNotBlank()) PetrsuRepository.getCachedBundle(context, group) else null) }
    var colors by remember { mutableStateOf(PetrsuRepository.getLessonColors(context)) }
    var widgetCfg by remember { mutableStateOf(PetrsuRepository.getWidgetConfig(context)) }
    var notes by remember { mutableStateOf(PetrsuRepository.getAllNotes(context)) }
    var subgroups by remember { mutableStateOf(PetrsuRepository.getSubjectSubgroups(context)) }
    var attended by remember { mutableStateOf(PetrsuRepository.getAttendedMap(context)) }
    var sportTotal by remember { mutableIntStateOf(IaisClient.getCachedSportTotal(context)) }
    var sportGoal by remember { mutableIntStateOf(PetrsuRepository.getSportGoal(context)) }
    var snowMode by remember { mutableStateOf(PetrsuRepository.isSnowMode(context)) }
    var garlandMode by remember { mutableStateOf(PetrsuRepository.isGarlandMode(context)) }
    var customChallenges by remember { mutableStateOf(PetrsuRepository.getCustomChallenges(context)) }
    var globalChallenges by remember { mutableStateOf(CommunityRepository.getCachedGlobalChallenges(context)) }
    var globalProgress by remember { mutableStateOf(CommunityRepository.getGlobalChallengeProgressMap(context)) }

    var topUpdateBanner by remember { mutableStateOf<UpdateInfo?>(null) }
    var showTopUpdateBanner by remember { mutableStateOf(false) }

    var loading by remember { mutableStateOf(group.isNotBlank() && bundle == null) }
    var error by remember { mutableStateOf<String?>(null) }
    var activeLessonSheet by remember { mutableStateOf<Pair<Lesson, String>?>(null) }
    var mapRouteFrom by remember { mutableStateOf<String?>(null) }
    var mapRouteTo by remember { mutableStateOf<String?>(null) }

    fun reload(targetGroup: String = group) {
        if (targetGroup.isBlank()) return
        scope.launch {
            loading = true
            error = null
            try {
                val fresh = withContext(Dispatchers.IO) { PetrsuRepository.fetchBundle(context, targetGroup) }
                bundle = fresh
                withContext(Dispatchers.IO) { WidgetUpdater.updateAllFromCache(context) }
            } catch (_: Exception) {
                error = "Нет сети — показаны сохранённые данные"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(group) {
        if (group.isNotBlank()) {
            bundle = PetrsuRepository.getCachedBundle(context, group)
            reload(group)
        }
    }

    // Фоновая подгрузка глобальных челленджей, анонимный суточный пинг и уведомление об обновлении
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            CommunityRepository.pingDailyUsage(context)
        }
        val fetchedGlobals = withContext(Dispatchers.IO) {
            runCatching { CommunityRepository.fetchGlobalChallenges(context) }.getOrNull()
        }
        if (fetchedGlobals != null) globalChallenges = fetchedGlobals

        val upd = withContext(Dispatchers.IO) {
            runCatching { AppUpdater.checkForUpdate(context) }.getOrNull()
        }
        if (upd != null && upd.hasUpdate && AppUpdater.shouldShowTopNotificationOnce(context, upd.latestVersion)) {
            AppUpdater.markTopNotificationShown(context, upd.latestVersion)
            topUpdateBanner = upd
            showTopUpdateBanner = true
        }
    }

    LaunchedEffect(showTopUpdateBanner) {
        if (showTopUpdateBanner) {
            delay(12_000L)
            showTopUpdateBanner = false
        }
    }

    val colorScheme = if (p.isDark) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.pillInk, background = p.bg, surface = p.surface,
            onBackground = p.textPrimary, onSurface = p.textPrimary,
            secondaryContainer = p.accent.copy(alpha = 0.22f), onSecondaryContainer = p.accent,
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = Color.White, background = p.bg, surface = p.surface,
            onBackground = p.textPrimary, onSurface = p.textPrimary,
            secondaryContainer = p.accent.copy(alpha = 0.14f), onSecondaryContainer = p.accent,
        )
    }

    MaterialTheme(colorScheme = colorScheme) {
        if (group.isBlank()) {
            OnboardingScreen(
                p = p,
                onCompleted = { pickedGroup, pickedSgs ->
                    PetrsuRepository.setSelectedGroup(context, pickedGroup)
                    for ((subj, sg) in pickedSgs) {
                        PetrsuRepository.setSubjectSubgroup(context, subj, sg)
                    }
                    subgroups = PetrsuRepository.getSubjectSubgroups(context)
                    group = pickedGroup
                    WidgetUpdater.updateAllFromCache(context)
                },
            )
            return@MaterialTheme
        }

        val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
        var subTab by remember { mutableStateOf<Int?>(null) }

        BackHandler(enabled = subTab != null) {
            subTab = null
        }

        fun goMainPage(page: Int) {
            subTab = null
            scope.launch {
                if (reducedMotion) pagerState.scrollToPage(page)
                else pagerState.animateScrollToPage(page)
            }
        }

        Scaffold(
            containerColor = p.bg,
            bottomBar = {
                NavigationBar(containerColor = p.navBg, tonalElevation = 0.dp) {
                    NavigationBarItem(
                        selected = subTab == null && pagerState.currentPage == 0,
                        onClick = { goMainPage(0) },
                        icon = { Icon(Icons.Rounded.Today, "Сегодня") },
                        label = { Text("Сегодня", maxLines = 1, softWrap = false, fontSize = 11.sp) },
                    )
                    NavigationBarItem(
                        selected = subTab == null && pagerState.currentPage == 1,
                        onClick = { goMainPage(1) },
                        icon = { Icon(Icons.Rounded.CalendarMonth, "Пары") },
                        label = { Text("Пары", maxLines = 1, softWrap = false, fontSize = 11.sp) },
                    )
                    NavigationBarItem(
                        selected = subTab == null && pagerState.currentPage == 2,
                        onClick = { goMainPage(2) },
                        icon = { Icon(Icons.Rounded.School, "ИАИС") },
                        label = { Text("ИАИС", maxLines = 1, softWrap = false, fontSize = 11.sp) },
                    )
                    NavigationBarItem(
                        selected = subTab != null || pagerState.currentPage == 3,
                        onClick = { goMainPage(3) },
                        icon = { Icon(Icons.Rounded.GridView, "Дополнительно") },
                        label = { Text("Дополнительно", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontSize = 10.5.sp) },
                    )
                }
            },
        ) { padding ->
            val backToMore: () -> Unit = { subTab = null }
                val onSubgroupUpdate: (String, String?) -> Unit = { subj, sg ->
                    PetrsuRepository.setSubjectSubgroup(context, subj, sg)
                    subgroups = PetrsuRepository.getSubjectSubgroups(context)
                    WidgetUpdater.updateAllFromCache(context)
                }
                val onBulkSubgroupUpdate: (Int?) -> Unit = { num ->
                    bundle?.let { b ->
                        PetrsuRepository.applySubgroupToAllNumbered(context, b, num)
                        subgroups = PetrsuRepository.getSubjectSubgroups(context)
                        WidgetUpdater.updateAllFromCache(context)
                    }
                }

                Box(Modifier.fillMaxSize().padding(padding)) {
                    val activeSub = subTab
                    if (activeSub == null) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize().padding(top = if (garlandMode) 22.dp else 0.dp),
                        ) { page ->
                            when (page) {
                                0 -> TodayScreen(
                                    p = p, group = group, bundle = bundle, colors = colors, subgroups = subgroups,
                                    notes = notes, attended = attended, loading = loading, error = error,
                                    reducedMotion = reducedMotion,
                                    isIaisLoggedIn = isIaisLoggedIn,
                                    onRefresh = { reload() },
                                    onOpenDrawer = backToMore,
                                    onLessonClick = { l, d -> activeLessonSheet = l to d },
                                    onRouteToLesson = { fromRoom, toRoom ->
                                        mapRouteFrom = fromRoom
                                        mapRouteTo = toRoom
                                        subTab = 9
                                    },
                                )
                                1 -> ScheduleScreen(
                                    p = p, group = group, bundle = bundle, colors = colors, subgroups = subgroups,
                                    notes = notes, attended = attended, loading = loading,
                                    reducedMotion = reducedMotion,
                                    onRefresh = { reload() },
                                    onSubgroupChanged = onSubgroupUpdate,
                                    onBulkSubgroup = onBulkSubgroupUpdate,
                                    onOpenDrawer = backToMore,
                                    onLessonClick = { l, d -> activeLessonSheet = l to d },
                                )
                                2 -> IaisScreen(
                                    surfaceColor = p.surface, elevatedColor = p.elevated, heroColor = p.hero,
                                    borderColor = p.border, textPrimary = p.textPrimary, textMuted = p.textMuted,
                                    accentColor = p.accent,
                                    sportGoal = sportGoal,
                                    onSportGoalChanged = { g ->
                                        sportGoal = g
                                        PetrsuRepository.setSportGoal(context, g)
                                    },
                                    onSportUpdated = { sportTotal = it },
                                    onAuthChanged = {
                                        isAdmin = it
                                        isIaisLoggedIn = IaisClient.isLoggedIn(context)
                                    },
                                    onOpenDrawer = backToMore,
                                )
                                else -> ProfileScreen(
                                    p = p, currentGroup = group, bundle = bundle, themeId = themeId,
                                    colors = colors, subgroups = subgroups,
                                    reducedMotion = reducedMotion,
                                    isAdmin = isAdmin,
                                    isIaisLoggedIn = isIaisLoggedIn,
                                    snowMode = snowMode,
                                    garlandMode = garlandMode,
                                    onSnowChanged = { enabled ->
                                        snowMode = enabled
                                        PetrsuRepository.setSnowMode(context, enabled)
                                    },
                                    onGarlandChanged = { enabled ->
                                        garlandMode = enabled
                                        PetrsuRepository.setGarlandMode(context, enabled)
                                    },
                                    onNavigate = { targetTab ->
                                        when (targetTab) {
                                            0, 1, 2 -> goMainPage(targetTab)
                                            4 -> goMainPage(3)
                                            else -> subTab = targetTab
                                        }
                                    },
                                    onGroupSelected = { newGroup ->
                                        PetrsuRepository.setSelectedGroup(context, newGroup)
                                        group = newGroup
                                    },
                                    onThemeChanged = { nextId ->
                                        themeId = nextId
                                        PetrsuRepository.setAppTheme(context, nextId)
                                    },
                                    onColorsChanged = { nextColors ->
                                        colors = nextColors
                                        PetrsuRepository.saveLessonColors(context, nextColors)
                                    },
                                    onSubgroupChanged = onSubgroupUpdate,
                                    onBulkSubgroup = onBulkSubgroupUpdate,
                                    onOpenWidgetBuilder = { subTab = 5 },
                                    onOpenDrawer = backToMore,
                                )
                            }
                        }
                    } else {
                        Box(Modifier.fillMaxSize().padding(top = if (garlandMode) 22.dp else 0.dp)) {
                            when (activeSub) {
                                3 -> StatsScreen(
                                    p = p, group = group, bundle = bundle, colors = colors,
                                    subgroups = subgroups, notes = notes, attended = attended,
                                    sportTotal = sportTotal, sportGoal = sportGoal,
                                    isAdmin = isAdmin,
                                    customChallenges = customChallenges,
                                    globalChallenges = globalChallenges,
                                    globalProgress = globalProgress,
                                    onAddPersonalChallenge = { title, sub, tgt ->
                                        customChallenges = PetrsuRepository.addCustomChallenge(context, title, sub, tgt)
                                    },
                                    onAddGlobalChallenge = { title, sub, tgt, metric ->
                                        if (!CommunityRepository.hasAdminToken(context)) {
                                            subTab = 8
                                            Toast.makeText(context, "Подключите GitHub в 1 нажатие в Админ-панели", Toast.LENGTH_LONG).show()
                                        } else {
                                            scope.launch {
                                                val res = withContext(Dispatchers.IO) {
                                                    CommunityRepository.publishGlobalChallenge(context, title, sub, tgt, metric)
                                                }
                                                res.fold(
                                                    onSuccess = {
                                                        globalChallenges = it
                                                        Toast.makeText(context, "Челлендж опубликован для всех!", Toast.LENGTH_SHORT).show()
                                                    },
                                                    onFailure = { e ->
                                                        Toast.makeText(context, "Ошибка публикации: ${e.message}", Toast.LENGTH_LONG).show()
                                                    },
                                                )
                                            }
                                        }
                                    },
                                    onStepChallenge = { id, delta, isGlobalItem ->
                                        if (isGlobalItem) {
                                            globalProgress = CommunityRepository.stepGlobalChallengeProgress(context, id, delta)
                                        } else {
                                            customChallenges = PetrsuRepository.stepCustomChallenge(context, id, delta)
                                        }
                                    },
                                    onDeleteChallenge = { id, isGlobalItem ->
                                        if (isGlobalItem) {
                                            scope.launch {
                                                val res = withContext(Dispatchers.IO) {
                                                    CommunityRepository.deleteGlobalChallengeRemote(context, id)
                                                }
                                                res.onSuccess {
                                                    globalChallenges = it
                                                    Toast.makeText(context, "Глобальный челлендж удалён", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        } else {
                                            customChallenges = PetrsuRepository.deleteCustomChallenge(context, id)
                                        }
                                    },
                                    onRefreshGlobals = {
                                        scope.launch {
                                            withContext(Dispatchers.IO) {
                                                runCatching { CommunityRepository.fetchGlobalChallenges(context) }.getOrNull()
                                            }?.let { globalChallenges = it }
                                        }
                                    },
                                    onOpenDrawer = backToMore,
                                )
                                5 -> WidgetBuilderScreen(
                                    p = p,
                                    group = group,
                                    cfg = widgetCfg,
                                    onCfgChanged = { nextCfg ->
                                        widgetCfg = nextCfg
                                        PetrsuRepository.saveWidgetConfig(context, nextCfg)
                                        WidgetUpdater.forcePushStyleToLauncher(context)
                                    },
                                    onOpenDrawer = backToMore,
                                )
                                6 -> TeacherReviewsScreen(
                                    p = p,
                                    bundle = bundle,
                                    isAdmin = isAdmin,
                                    isIaisLoggedIn = isIaisLoggedIn,
                                    onOpenIais = { goMainPage(2) },
                                    onOpenAdmin = { subTab = 8 },
                                    onOpenDrawer = backToMore,
                                )
                                7 -> AnnouncementsScreen(p = p, isAdmin = isAdmin, onOpenAdmin = { subTab = 8 }, onOpenDrawer = backToMore)
                                8 -> AdminScreen(
                                    p = p,
                                    onGlobalChallengesChanged = { globalChallenges = it },
                                    onOpenDrawer = backToMore,
                                )
                                9 -> GkMapScreen(
                                    p = p,
                                    onOpenDrawer = {
                                        mapRouteFrom = null
                                        mapRouteTo = null
                                        backToMore()
                                    },
                                    onOpenIais = { goMainPage(2) },
                                    initialFromRoom = mapRouteFrom,
                                    initialToRoom = mapRouteTo,
                                )
                                else -> { subTab = null }
                            }
                        }
                    }

                    if (snowMode && !reducedMotion) {
                        SnowfallOverlay(isDark = p.isDark)
                    }
                    if (garlandMode) {
                        NewYearGarlandOverlay(isDark = p.isDark, animated = !reducedMotion)
                    }

                    // Однократное всплывающее сверху уведомление при выходе новой версии приложения
                    AnimatedVisibility(
                        visible = showTopUpdateBanner && topUpdateBanner != null,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        enter = if (reducedMotion) fadeIn(tween(100)) else {
                            slideInVertically(tween(240, easing = StandardMotionEasing)) { -it - 32 } + fadeIn(tween(180))
                        },
                        exit = if (reducedMotion) fadeOut(tween(100)) else {
                            slideOutVertically(tween(180, easing = StandardMotionEasing)) { -it - 32 } + fadeOut(tween(130))
                        },
                    ) {
                        val upd = topUpdateBanner
                        if (upd != null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = p.elevated,
                                border = BorderStroke(1.dp, p.accent.copy(alpha = 0.5f)),
                                shadowElevation = 8.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(Icons.Rounded.SystemUpdate, null, tint = p.accent, modifier = Modifier.size(22.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "Доступно обновление v${upd.latestVersion}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = p.textPrimary,
                                        )
                                        Text(
                                            upd.notes.lineSequence().firstOrNull { it.isNotBlank() }?.take(64)
                                                ?: "Нажмите «Обновить» для загрузки APK",
                                            fontSize = 11.5.sp,
                                            color = p.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            showTopUpdateBanner = false
                                            AppUpdater.startDownload(context, upd)
                                            Toast.makeText(context, "Загрузка обновления началась", Toast.LENGTH_SHORT).show()
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(34.dp),
                                        shape = RoundedCornerShape(99.dp),
                                    ) {
                                        Text("Обновить", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    IconButton(
                                        onClick = { showTopUpdateBanner = false },
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Icon(Icons.Rounded.Close, "Закрыть", tint = p.textMuted, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

        // Шторка заметки, дедлайна и отметки посещения пары
        val sheetTarget = activeLessonSheet
        if (sheetTarget != null) {
            val (lesson, exactDate) = sheetTarget
            val key = lesson.noteKey(exactDate)
            val existingNote = notes[key]
            var draft by remember(key) { mutableStateOf(existingNote?.text ?: "") }
            var selectedTag by remember(key) { mutableStateOf(existingNote?.tag ?: "normal") }
            val isAttended = attended.containsKey(key)

            ModalBottomSheet(
                onDismissRequest = { activeLessonSheet = null },
                containerColor = p.surface,
                contentColor = p.textPrimary,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(lesson.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                    Text(
                        "$exactDate · ${lesson.startTime}–${lesson.endTime} · ауд. ${lesson.cleanClassroom().ifBlank { "—" }}",
                        fontSize = 13.sp, color = p.textMuted,
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isAttended) ImportantGreen.copy(alpha = 0.16f) else p.elevated,
                        border = BorderStroke(1.dp, if (isAttended) ImportantGreen else p.border),
                        modifier = Modifier.fillMaxWidth().clickable {
                            val meta = buildString {
                                append(lesson.kindKey())
                                if (lesson.startTime.startsWith("08:")) append("|early")
                            }
                            PetrsuRepository.toggleAttended(context, key, meta)
                            attended = PetrsuRepository.getAttendedMap(context)
                        },
                    ) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (isAttended) "Пара посещена (засчитано в челленджи)" else "Отметить посещение пары",
                                fontSize = 13.5.sp, fontWeight = FontWeight.Medium,
                                color = if (isAttended) ImportantGreen else p.textPrimary,
                            )
                            Icon(
                                if (isAttended) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                null, tint = if (isAttended) ImportantGreen else p.textMuted,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "normal" to "Заметка",
                            "deadline" to "Дедлайн",
                            "exam" to "Контрольная",
                            "important" to "Важно",
                        ).forEach { (id, label) ->
                            val active = selectedTag == id
                            FilterChip(
                                selected = active,
                                onClick = { selectedTag = id },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = tagColor(id).copy(alpha = 0.24f),
                                    selectedLabelColor = tagColor(id),
                                ),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Что сдать или подготовить к этой дате...") },
                        minLines = 3, maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (existingNote != null) {
                            OutlinedButton(
                                onClick = {
                                    PetrsuRepository.setNote(context, key, "", "normal")
                                    notes = PetrsuRepository.getAllNotes(context)
                                    WidgetUpdater.updateAllFromCache(context)
                                    activeLessonSheet = null
                                },
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(99.dp),
                            ) { Text("Удалить") }
                        }
                        Button(
                            onClick = {
                                PetrsuRepository.setNote(context, key, draft, selectedTag)
                                notes = PetrsuRepository.getAllNotes(context)
                                WidgetUpdater.updateAllFromCache(context)
                                activeLessonSheet = null
                            },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(99.dp),
                        ) { Text("Сохранить") }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun rememberPressScale(
    interactionSource: MutableInteractionSource,
    reducedMotion: Boolean,
    pressedScale: Float = 0.976f,
): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pressScale",
    )
    return scale
}

@Composable
fun AnimatedWavyProgress(progress: Float, animated: Boolean, modifier: Modifier = Modifier) {
    val path = remember { Path() }
    val smoothProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.05f, 1f),
        animationSpec = tween(320, easing = StandardMotionEasing),
        label = "wavePct",
    )
    val phase = if (animated) {
        val infinite = rememberInfiniteTransition(label = "wave")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
            label = "phase",
        ).value
    } else 0f

    Canvas(modifier = modifier.fillMaxWidth().height(16.dp)) {
        val w = size.width
        val cy = size.height / 2f
        val splitX = w * smoothProgress
        if (splitX < w - 6f) {
            drawLine(Color(0x4DB8CBFA), Offset(splitX + 4f, cy), Offset(w - 3f, cy), 4.2f, StrokeCap.Round)
            drawCircle(Color(0x80B8CBFA), 3.2f, Offset(w - 3f, cy))
        }
        path.reset()
        var x = 2f
        var first = true
        while (x <= splitX) {
            val y = cy + sin((x / 34f) * 2f * PI.toFloat() - phase) * 4.2f
            if (first) { path.moveTo(x, y); first = false } else path.lineTo(x, y)
            x += 4f
        }
        drawPath(path, Color(0xFFC5D4FF), style = Stroke(4.6f, cap = StrokeCap.Round))
    }
}

@Composable
fun TodayScreen(
    p: AppPalette,
    group: String,
    bundle: ScheduleBundle?,
    colors: LessonColors,
    subgroups: Map<String, String>,
    notes: Map<String, LessonNote>,
    attended: Map<String, String>,
    loading: Boolean,
    error: String?,
    reducedMotion: Boolean,
    isIaisLoggedIn: Boolean,
    onRefresh: () -> Unit,
    onOpenDrawer: () -> Unit,
    onLessonClick: (Lesson, String) -> Unit,
    onRouteToLesson: (fromRoom: String?, toRoom: String) -> Unit,
) {
    val todayDateStr = remember { LocalDate.now().format(PetrsuRepository.DATE_FMT) }
    val currentOrNext = remember(bundle, subgroups) { bundle?.let { PetrsuRepository.findCurrentOrNext(it, subgroups) } }
    val todayPair = remember(bundle, subgroups) { bundle?.let { PetrsuRepository.todayLessons(it, subgroups) } }
    val todayLessons = todayPair?.second ?: emptyList()
    val weekName = weekRu(todayPair?.first ?: bundle?.week ?: "numerator")
    val nowMin = LocalTime.now().let { it.hour * 60 + it.minute }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
    ) {
        item(key = "h") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Сегодня", fontSize = 25.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary, maxLines = 1)
                    Text("Группа $group · $weekName", fontSize = 13.sp, color = p.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, "Обновить", tint = p.accent)
                }
            }
        }

        if (error != null) item(key = "e") { Text(error, fontSize = 12.sp, color = NoteAmber) }

        if (loading && bundle == null) {
            item(key = "l") { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = p.accent) } }
        } else if (currentOrNext != null) {
            item(key = "hero") {
                val l = currentOrNext.lesson
                val exactDate = LocalDate.now().plusDays(currentOrNext.dayOffset.toLong()).format(PetrsuRepository.DATE_FMT)
                val heroNote = notes[l.noteKey(exactDate)] ?: notes[l.noteKey()]
                val heroInteraction = remember { MutableInteractionSource() }
                val heroScale = rememberPressScale(heroInteraction, reducedMotion, 0.98f)
                val sgTag = remember(l) { PetrsuRepository.subgroupTagOf(l) }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = p.hero,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { scaleX = heroScale; scaleY = heroScale }
                        .clickable(interactionSource = heroInteraction, indication = LocalIndication.current) {
                            onLessonClick(l, exactDate)
                        },
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                when {
                                    currentOrNext.isNow -> "Сейчас"
                                    currentOrNext.dayOffset == 0 -> "Ближайшая пара"
                                    currentOrNext.dayOffset == 1 -> "Завтра"
                                    else -> exactDate
                                },
                                color = Color(0xFFD0DEFA), fontSize = 12.sp,
                            )
                            Text(formatDeltaRu(currentOrNext.leftMinutes, currentOrNext.isNow), color = Color(0xFFE6EEFF), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Text(l.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 25.sp)
                        val sub = listOfNotNull(
                            sgTag.takeIf { it.isNotBlank() },
                            l.type.takeIf { it.isNotBlank() },
                            l.lecturer.takeIf { it.isNotBlank() },
                        ).joinToString(" · ")
                        if (sub.isNotBlank()) Text(sub, color = Color(0xFFC0D0F2), fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)

                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(l.cleanClassroom().ifBlank { "—" }, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(99.dp), color = Color(0xFFC5D4FF)) {
                                Text("${l.startTime}–${l.endTime}", color = Color(0xFF0E1A36), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                            }
                        }
                        if (heroNote != null) {
                            Text("${tagLabel(heroNote.tag)}: ${heroNote.text}", color = tagColor(heroNote.tag), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (isIaisLoggedIn) {
                            val nextAfterCurrent = remember(currentOrNext, todayLessons) {
                                if (!currentOrNext.isNow) null
                                else todayLessons.firstOrNull { it.startMinutes() >= l.endMinutes() && it.cleanClassroom().isNotBlank() }
                            }
                            val routeTargetRoom = nextAfterCurrent?.cleanClassroom() ?: l.cleanClassroom().takeIf { it.isNotBlank() }
                            if (routeTargetRoom != null) {
                                val fromRoom = if (nextAfterCurrent != null) l.cleanClassroom().takeIf { it.isNotBlank() } else null
                                val routeBtnLabel = if (nextAfterCurrent != null) {
                                    "Маршрут к след. паре: ${l.cleanClassroom()} → ${nextAfterCurrent.cleanClassroom()}"
                                } else {
                                    "Маршрут до пары (${routeTargetRoom})"
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onRouteToLesson(fromRoom, routeTargetRoom) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Rounded.Directions, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Text(
                                            routeBtnLabel,
                                            color = Color.White,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        AnimatedWavyProgress(progress = currentOrNext.progress, animated = currentOrNext.isNow && !reducedMotion)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(l.startTime, color = Color(0xFFB8C7EC), fontSize = 11.sp)
                            Text(if (heroNote == null) "Нажмите для заметки / отметки" else l.endTime, color = Color(0xFFB8C7EC), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item(key = "sec_t") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Пары на сегодня", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                Text("${todayLessons.size} шт.", fontSize = 13.sp, color = p.textMuted)
            }
        }

        if (todayLessons.isEmpty()) {
            item(key = "empty") {
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Сегодня пар нет", fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text("Листайте будущие недели во вкладке «Пары», чтобы ставить дедлайны", fontSize = 13.sp, color = p.textMuted, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            itemsIndexed(todayLessons, key = { idx, l -> "${todayDateStr}_${l.startTime}_${l.title}_$idx" }) { idx, lesson ->
                val isNow = nowMin in lesson.startMinutes()..lesson.endMinutes()
                val pct = if (isNow) ((nowMin - lesson.startMinutes()).toFloat() / (lesson.endMinutes() - lesson.startMinutes()).coerceAtLeast(1)).coerceIn(0.05f, 1f) else 0f
                val k = lesson.noteKey(todayDateStr)
                Box(Modifier.animateItem()) {
                    LessonTimelineItem(
                        p = p, lesson = lesson, accentColor = Color(colors.colorFor(lesson)),
                        note = notes[k] ?: notes[lesson.noteKey()],
                        isAttended = attended.containsKey(k),
                        isNow = isNow, progress = pct, showLine = idx < todayLessons.lastIndex,
                        reducedMotion = reducedMotion,
                        onClick = { onLessonClick(lesson, todayDateStr) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    p: AppPalette,
    group: String,
    bundle: ScheduleBundle?,
    colors: LessonColors,
    subgroups: Map<String, String>,
    notes: Map<String, LessonNote>,
    attended: Map<String, String>,
    loading: Boolean,
    reducedMotion: Boolean,
    onRefresh: () -> Unit,
    onSubgroupChanged: (String, String?) -> Unit,
    onBulkSubgroup: (Int?) -> Unit,
    onOpenDrawer: () -> Unit,
    onLessonClick: (Lesson, String) -> Unit,
) {
    val today = remember { LocalDate.now() }
    val todayIdx = (today.dayOfWeek.value - 1).coerceIn(0, 6)
    var weekOffset by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(todayIdx) }
    var showSubgroupsSheet by remember { mutableStateOf(false) }

    val multiSubgroupSubjects = remember(bundle) { bundle?.let { PetrsuRepository.subjectsWithSubgroups(it) } ?: emptyMap() }
    val configuredCount = remember(multiSubgroupSubjects, subgroups) {
        multiSubgroupSubjects.keys.count { subgroups.containsKey(it) }
    }

    val activeWeek = remember(bundle, weekOffset) {
        bundle?.let { PetrsuRepository.weekForOffset(it, weekOffset, today) } ?: "numerator"
    }
    val weekDates = remember(weekOffset) { PetrsuRepository.datesForWeekOffset(weekOffset, today) }
    val selectedDate = weekDates[selectedDay]
    val daysShort = listOf("пн", "вт", "ср", "чт", "пт", "сб", "вс")
    val monthsNom = listOf("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь")
    val nowMin = LocalTime.now().let { it.hour * 60 + it.minute }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    monthsNom[selectedDate.monthValue - 1],
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (weekOffset != 0) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = p.elevated,
                            border = BorderStroke(1.dp, p.border),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .clickable { weekOffset = 0; selectedDay = todayIdx },
                        ) {
                            Text(
                                "Сегодня",
                                color = p.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    IconButton(onClick = { weekOffset-- }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.ChevronLeft, "Предыдущая неделя", tint = p.textPrimary)
                    }
                    IconButton(onClick = { weekOffset++ }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.ChevronRight, "Следующая неделя", tint = p.textPrimary)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${weekRu(activeWeek)} · гр. $group" + when {
                        weekOffset == 0 -> ""
                        weekOffset > 0 -> " · +$weekOffset нед."
                        else -> " · $weekOffset нед."
                    },
                    fontSize = 12.5.sp,
                    color = p.textMuted,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (multiSubgroupSubjects.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = p.elevated,
                        border = BorderStroke(1.dp, p.border),
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clickable { showSubgroupsSheet = true },
                    ) {
                        Text(
                            if (configuredCount > 0) "П/г $configuredCount/${multiSubgroupSubjects.size}" else "Подгруппы",
                            fontSize = 11.5.sp,
                            color = p.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            daysShort.forEachIndexed { idx, label ->
                val dDate = weekDates[idx]
                val dStr = dDate.format(PetrsuRepository.DATE_FMT)
                val dayList = bundle?.let { PetrsuRepository.lessonsFor(it, activeWeek, idx, subgroups) } ?: emptyList()
                val hasDeadline = dayList.any { l ->
                    val nt = notes[l.noteKey(dStr)] ?: notes[l.noteKey()]
                    nt?.tag == "deadline" || nt?.tag == "exam"
                }
                val active = idx == selectedDay
                val bgColor by animateColorAsState(
                    if (active) p.pillBg else Color.Transparent,
                    tween(160, easing = StandardMotionEasing),
                    label = "dayBg",
                )
                val dayInteraction = remember { MutableInteractionSource() }
                val dayScale = rememberPressScale(dayInteraction, reducedMotion, 0.93f)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { scaleX = dayScale; scaleY = dayScale }
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor)
                        .border(
                            width = if (hasDeadline && !active) 1.dp else 0.dp,
                            color = if (hasDeadline && !active) DeadlineRed.copy(alpha = 0.65f) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable(interactionSource = dayInteraction, indication = null) { selectedDay = idx }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(label, fontSize = 11.sp, color = if (active) p.pillInk else p.textMuted)
                    Text("${dDate.dayOfMonth}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = if (active) p.pillInk else p.textPrimary)
                    Spacer(Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(6.dp)) {
                        if (hasDeadline) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(DeadlineRed))
                        }
                        dayList.take(if (hasDeadline) 3 else 4).forEach { l ->
                            Box(Modifier.size(4.5.dp).clip(CircleShape).background(if (active) p.pillInk else Color(colors.colorFor(l))))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        val dayKey = weekOffset * 7 + selectedDay
        AnimatedContent(
            targetState = dayKey,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    val dir = if (targetState >= initialState) 1 else -1
                    (fadeIn(tween(170, easing = StandardMotionEasing)) +
                        slideInHorizontally(tween(200, easing = StandardMotionEasing)) { dir * (it / 10) })
                        .togetherWith(
                            fadeOut(tween(110)) +
                                slideOutHorizontally(tween(160, easing = StandardMotionEasing)) { -dir * (it / 14) }
                        )
                }
            },
            label = "scheduleDaySlide",
        ) { targetDayKey ->
            val targetOffset = Math.floorDiv(targetDayKey, 7)
            val targetDayIdx = Math.floorMod(targetDayKey, 7)
            val targetWeek = bundle?.let { PetrsuRepository.weekForOffset(it, targetOffset, today) } ?: "numerator"
            val targetDateStr = PetrsuRepository.datesForWeekOffset(targetOffset, today)[targetDayIdx].format(PetrsuRepository.DATE_FMT)
            val dayLessons = bundle?.let { PetrsuRepository.lessonsFor(it, targetWeek, targetDayIdx, subgroups) } ?: emptyList()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp),
            ) {
                if (loading && bundle == null) {
                    item(key = "sl") { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = p.accent) } }
                } else if (dayLessons.isEmpty()) {
                    item(key = "se") {
                        Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("В этот день пар нет", fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                Text("Перелистните неделю стрелками сверху", fontSize = 13.sp, color = p.textMuted)
                            }
                        }
                    }
                } else {
                    itemsIndexed(dayLessons, key = { idx, l -> "${targetDateStr}_${l.startTime}_${l.title}_${l.lecturer}_$idx" }) { idx, lesson ->
                        val isNow = targetOffset == 0 && targetDayIdx == todayIdx && nowMin in lesson.startMinutes()..lesson.endMinutes()
                        val pct = if (isNow) ((nowMin - lesson.startMinutes()).toFloat() / (lesson.endMinutes() - lesson.startMinutes()).coerceAtLeast(1)).coerceIn(0.05f, 1f) else 0f
                        val k = lesson.noteKey(targetDateStr)
                        Box(Modifier.animateItem()) {
                            LessonTimelineItem(
                                p = p, lesson = lesson, accentColor = Color(colors.colorFor(lesson)),
                                note = notes[k] ?: (if (targetOffset == 0) notes[lesson.noteKey()] else null),
                                isAttended = attended.containsKey(k),
                                isNow = isNow, progress = pct, showLine = idx < dayLessons.lastIndex,
                                reducedMotion = reducedMotion,
                                onClick = { onLessonClick(lesson, targetDateStr) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSubgroupsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSubgroupsSheet = false },
            containerColor = p.surface,
            contentColor = p.textPrimary,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item {
                    Text("Подгруппы по предметам", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                    Text("Группа $group · выберите свою подгруппу для каждого предмета", fontSize = 12.5.sp, color = p.textMuted)
                }
                item {
                    SubgroupBulkRow(multiSubgroupSubjects, subgroups, onBulkSubgroup)
                }
                items(multiSubgroupSubjects.entries.toList(), key = { it.key }) { (subject, sgList) ->
                    SubgroupSubjectSelector(p, subject, sgList, subgroups[subject] ?: "all", onSubgroupChanged)
                }
            }
        }
    }
}

@Composable
private fun SubgroupBulkRow(
    multiSubgroupSubjects: Map<String, List<String>>,
    subgroups: Map<String, String>,
    onBulkSubgroup: (Int?) -> Unit,
) {
    val hasNumbered = remember(multiSubgroupSubjects) {
        multiSubgroupSubjects.values.flatten().any { it.startsWith("1 подгруппа") || it.startsWith("2 подгруппа") }
    }
    if (hasNumbered || subgroups.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            if (hasNumbered) {
                AssistChip(onClick = { onBulkSubgroup(1) }, label = { Text("Везде 1 п/г", fontSize = 12.sp) })
                AssistChip(onClick = { onBulkSubgroup(2) }, label = { Text("Везде 2 п/г", fontSize = 12.sp) })
            }
            if (subgroups.isNotEmpty()) {
                AssistChip(onClick = { onBulkSubgroup(null) }, label = { Text("Сбросить", fontSize = 12.sp) })
            }
        }
    }
}

@Composable
private fun SubgroupSubjectSelector(
    p: AppPalette,
    subject: String,
    sgList: List<String>,
    picked: String,
    onSubgroupChanged: (String, String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(PetrsuRepository.subjectLabelForUi(subject), fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = p.textPrimary)
        val allOptions = listOf("all" to "Все") + sgList.map { it to it }
        allOptions.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { (valKey, label) ->
                    FilterChip(
                        selected = picked == valKey,
                        onClick = { onSubgroupChanged(subject, if (valKey == "all") null else valKey) },
                        label = { Text(label, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun LessonTimelineItem(
    p: AppPalette,
    lesson: Lesson,
    accentColor: Color,
    note: LessonNote?,
    isAttended: Boolean,
    isNow: Boolean,
    progress: Float,
    showLine: Boolean,
    reducedMotion: Boolean = false,
    onClick: () -> Unit,
) {
    val highlightBorder = when {
        note?.tag == "deadline" -> DeadlineRed.copy(alpha = 0.75f)
        note?.tag == "exam" -> ExamPurple.copy(alpha = 0.75f)
        note?.tag == "important" -> ImportantGreen.copy(alpha = 0.7f)
        isNow -> accentColor.copy(alpha = 0.55f)
        else -> p.border
    }
    val interaction = remember { MutableInteractionSource() }
    val cardScale = rememberPressScale(interaction, reducedMotion, 0.98f)
    val sgTag = remember(lesson) { PetrsuRepository.subgroupTagOf(lesson) }

    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(modifier = Modifier.width(44.dp).padding(top = 4.dp)) {
            Text(lesson.startTime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (isNow) accentColor else p.textPrimary)
            Text(lesson.endTime, fontSize = 11.sp, color = p.textMuted)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(14.dp).fillMaxHeight()) {
            Spacer(Modifier.height(7.dp))
            Box(Modifier.size(10.dp).clip(CircleShape).background(if (note?.tag == "deadline") DeadlineRed else accentColor))
            if (showLine) {
                Box(Modifier.width(2.dp).weight(1f).padding(top = 4.dp).background(accentColor.copy(alpha = 0.28f)))
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isNow) p.elevated else p.surface,
            border = BorderStroke(if (note?.tag == "deadline" || note?.tag == "exam") 1.5.dp else 1.dp, highlightBorder),
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { scaleX = cardScale; scaleY = cardScale }
                .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text(
                        lesson.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                    )
                    if (isAttended) {
                        Icon(Icons.Rounded.CheckCircle, "Посещено", tint = ImportantGreen, modifier = Modifier.size(17.dp).padding(start = 4.dp))
                    }
                }

                val sub = listOfNotNull(
                    sgTag.takeIf { it.isNotBlank() },
                    lesson.type.takeIf { it.isNotBlank() },
                    lesson.lecturer.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                if (sub.isNotBlank()) Text(sub, fontSize = 12.5.sp, color = p.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)

                Text("ауд. ${lesson.cleanClassroom().ifBlank { "—" }}", fontSize = 12.5.sp, color = accentColor, fontWeight = FontWeight.Medium)

                if (note != null) {
                    val tc = tagColor(note.tag)
                    Surface(shape = RoundedCornerShape(9.dp), color = tc.copy(alpha = 0.16f)) {
                        Text(
                            "${tagLabel(note.tag)}: ${note.text}",
                            color = tc, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                if (isNow) {
                    Spacer(Modifier.height(4.dp))
                    AnimatedWavyProgress(progress = progress, animated = !reducedMotion)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    p: AppPalette,
    group: String,
    bundle: ScheduleBundle?,
    colors: LessonColors,
    subgroups: Map<String, String>,
    notes: Map<String, LessonNote>,
    attended: Map<String, String>,
    sportTotal: Int,
    sportGoal: Int,
    isAdmin: Boolean,
    customChallenges: List<ChallengeItem>,
    globalChallenges: List<GlobalChallengeDef>,
    globalProgress: Map<String, Int>,
    onAddPersonalChallenge: (String, String, Int) -> Unit,
    onAddGlobalChallenge: (String, String, Int, String) -> Unit,
    onStepChallenge: (String, Int, Boolean) -> Unit,
    onDeleteChallenge: (String, Boolean) -> Unit,
    onRefreshGlobals: () -> Unit,
    onOpenDrawer: () -> Unit,
) {
    val stats = remember(bundle, subgroups, notes, attended, sportTotal, sportGoal, customChallenges, globalChallenges, globalProgress) {
        bundle?.let {
            PetrsuRepository.computeStats(
                bundle = it,
                subgroups = subgroups,
                notes = notes,
                attended = attended,
                sportTotal = sportTotal,
                sportGoal = sportGoal,
                customChallenges = customChallenges,
                globalChallenges = globalChallenges,
                globalProgress = globalProgress,
            )
        }
    }
    var showCreateSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onRefreshGlobals() }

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
                        Text("Статистика", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text("Группа $group · челленджи", fontSize = 12.5.sp, color = p.textMuted)
                    }
                }
                FilledTonalButton(onClick = { showCreateSheet = true }, shape = RoundedCornerShape(99.dp)) {
                    Text("+ Челлендж", fontSize = 12.5.sp)
                }
            }
        }

        if (stats == null) {
            item { Text("Загрузите расписание для расчёта статистики.", color = p.textMuted) }
        } else {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(p, "Пар в неделю", String.format("%.1f", stats.avgPerWeek), "числ. ${stats.numeratorCount} / знам. ${stats.denominatorCount}", Modifier.weight(1f))
                    StatTile(p, "Часов учёбы", "${stats.hoursPerWeek.toInt()} ч", "окон ~${String.format("%.1f", stats.gapHoursPerWeek)} ч/нед", Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(p, "Подъёмы в 08:00", "${stats.earlyStartsCount}", "первых пар за 2 нед.", Modifier.weight(1f))
                    StatTile(p, "Дедлайны / заметки", "${stats.deadlinesCount} / ${stats.notesCount}", "посещено пар: ${stats.attendedCount}", Modifier.weight(1f))
                }
            }

            item {
                Text("Челленджи", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary, modifier = Modifier.padding(top = 4.dp))
            }
            items(stats.challenges, key = { it.id }) { ch ->
                val animatedProgress by animateFloatAsState(
                    targetValue = ch.progress,
                    animationSpec = tween(260, easing = StandardMotionEasing),
                    label = "chPct",
                )
                val borderCol by animateColorAsState(
                    targetValue = if (ch.done) ImportantGreen.copy(alpha = 0.65f) else p.border,
                    animationSpec = tween(200),
                    label = "chBorder",
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = p.surface,
                    border = BorderStroke(1.dp, borderCol),
                    modifier = Modifier.fillMaxWidth().animateItem(),
                ) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (ch.isGlobal) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = p.accent.copy(alpha = 0.16f)) {
                                        Text(
                                            "ОБЩИЙ",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(ch.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = p.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (ch.manualSteppable) {
                                    TextButton(onClick = { onStepChallenge(ch.id, 1, ch.isGlobal) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                        Text("+1", color = p.accent, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (ch.custom || (ch.isGlobal && isAdmin)) {
                                    TextButton(onClick = { onDeleteChallenge(ch.id, ch.isGlobal) }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                                        Text("✕", color = p.textMuted)
                                    }
                                }
                                Text(
                                    if (ch.done) "Готово" else "${ch.current} / ${ch.target}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (ch.done) ImportantGreen else p.accent,
                                )
                            }
                        }
                        Text(ch.subtitle, fontSize = 12.5.sp, color = p.textMuted)
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)).background(p.elevated)) {
                            Box(Modifier.fillMaxWidth(animatedProgress).fillMaxHeight().clip(RoundedCornerShape(99.dp)).background(if (ch.done) ImportantGreen else p.accent))
                        }
                    }
                }
            }

            item {
                val total = (stats.lectures + stats.practices + stats.labs + stats.exams).coerceAtLeast(1)
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Типы занятий (за 2 недели)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        StatBar(p, "Лекции", stats.lectures, total, Color(colors.lecture))
                        StatBar(p, "Практики", stats.practices, total, Color(colors.practice))
                        StatBar(p, "Лабораторные", stats.labs, total, Color(colors.lab))
                        if (stats.exams > 0) StatBar(p, "Зачёты / экзамены", stats.exams, total, Color(colors.exam))
                    }
                }
            }

            if (stats.topSubjects.isNotEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Главные предметы по объёму", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                            stats.topSubjects.forEach { (subj, cnt) ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(subj, color = p.textPrimary, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text("$cnt пар", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 10.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (stats.topRooms.isNotEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Частые аудитории · пик: ${stats.busiestDay}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                            stats.topRooms.forEach { (room, cnt) ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(room, color = p.textPrimary, fontSize = 14.sp)
                                    Text("$cnt пар", color = p.textMuted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        var cTitle by remember { mutableStateOf("") }
        var cSub by remember { mutableStateOf("") }
        var cTarget by remember { mutableStateOf("10") }
        var publishForEveryone by remember { mutableStateOf(isAdmin) }
        var metric by remember { mutableStateOf("manual") }

        ModalBottomSheet(onDismissRequest = { showCreateSheet = false }, containerColor = p.surface, contentColor = p.textPrimary) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Новый челлендж", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                if (isAdmin) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Опубликовать для всех пользователей", fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = p.textPrimary)
                            Text("Синхронизация через сервер и wasy.is-a.dev", fontSize = 11.5.sp, color = Color(0xFF52D18A))
                        }
                        Switch(checked = publishForEveryone, onCheckedChange = { publishForEveryone = it })
                    }
                }
                OutlinedTextField(value = cTitle, onValueChange = { cTitle = it }, label = { Text("Название") }, placeholder = { Text("Не пропустить ни одной лабы") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = cSub, onValueChange = { cSub = it }, label = { Text("Описание") }, placeholder = { Text("Условие выполнения") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = cTarget, onValueChange = { cTarget = it.filter { ch -> ch.isDigit() } }, label = { Text("Цель (число)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                if (isAdmin && publishForEveryone) {
                    val metrics = listOf(
                        "manual" to "Ручной (+1)",
                        "attended" to "Все пары",
                        "lecture" to "Лекции",
                        "early" to "К 08:00",
                        "notes" to "Дедлайны",
                        "sport" to "Спорт",
                    )
                    metrics.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { (mKey, mLbl) ->
                                FilterChip(
                                    selected = metric == mKey,
                                    onClick = { metric = mKey },
                                    label = { Text(mLbl, fontSize = 11.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        if (cTitle.isNotBlank()) {
                            val tgt = cTarget.toIntOrNull() ?: 10
                            if (isAdmin && publishForEveryone) {
                                onAddGlobalChallenge(cTitle, cSub, tgt, metric)
                            } else {
                                onAddPersonalChallenge(cTitle, cSub, tgt)
                            }
                            showCreateSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(99.dp),
                ) { Text(if (isAdmin && publishForEveryone) "Опубликовать для всех" else "Создать челлендж") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatTile(p: AppPalette, title: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = modifier) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 12.sp, color = p.textMuted)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
            Text(sub, fontSize = 11.5.sp, color = p.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatBar(p: AppPalette, label: String, count: Int, total: Int, color: Color) {
    val frac by animateFloatAsState((count.toFloat() / total).coerceIn(0f, 1f), tween(380, easing = StandardMotionEasing), label = "sb")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 13.sp, color = p.textPrimary)
            Text("$count", fontSize = 13.sp, color = color, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)).background(p.elevated)) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(RoundedCornerShape(99.dp)).background(color))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    p: AppPalette,
    currentGroup: String,
    bundle: ScheduleBundle?,
    themeId: String,
    colors: LessonColors,
    subgroups: Map<String, String>,
    reducedMotion: Boolean,
    isAdmin: Boolean,
    isIaisLoggedIn: Boolean,
    snowMode: Boolean,
    garlandMode: Boolean,
    onSnowChanged: (Boolean) -> Unit,
    onGarlandChanged: (Boolean) -> Unit,
    onNavigate: (Int) -> Unit,
    onGroupSelected: (String) -> Unit,
    onThemeChanged: (String) -> Unit,
    onColorsChanged: (LessonColors) -> Unit,
    onSubgroupChanged: (String, String?) -> Unit,
    onBulkSubgroup: (Int?) -> Unit,
    onOpenWidgetBuilder: () -> Unit,
    onOpenDrawer: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showGroupSheet by remember { mutableStateOf(false) }
    var showSubgroupsExpanded by remember { mutableStateOf(false) }
    var showColorsExpanded by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    val multiSubgroupSubjects = remember(bundle) { bundle?.let { PetrsuRepository.subjectsWithSubgroups(it) } ?: emptyMap() }
    val configuredSgCount = remember(multiSubgroupSubjects, subgroups) { multiSubgroupSubjects.keys.count { subgroups.containsKey(it) } }

    data class ServiceShortcut(val tabId: Int, val title: String, val sub: String, val icon: ImageVector, val tint: Color)
    val services = remember(isIaisLoggedIn, isAdmin, p) {
        buildList {
            add(ServiceShortcut(6, "Преподаватели", "Оценки и отзывы", Icons.Rounded.RateReview, p.accent))
            add(ServiceShortcut(7, "Объявления", "Новости проекта", Icons.Rounded.Campaign, p.accent))
            add(ServiceShortcut(3, "Статистика", "Пары и челленджи", Icons.Rounded.EmojiEvents, p.accent))
            add(ServiceShortcut(5, "Виджет", "Стиль и стекло", Icons.Rounded.Widgets, p.accent))
            if (isIaisLoggedIn) {
                add(ServiceShortcut(9, "Карта корпусов", "ГК и Анохина, 20", Icons.Rounded.Map, p.accent))
            }
            if (isAdmin) {
                add(ServiceShortcut(8, "Админ-панель", "Модерация · 2621142", Icons.Rounded.AdminPanelSettings, Color(0xFF52D18A)))
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Дополнительно", fontSize = 25.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                Text("Сервисы, оформление и настройки · v${AppUpdater.CURRENT_VERSION}", fontSize = 12.5.sp, color = p.textMuted)
            }
        }

        // Карточка учебной группы
        item {
            val gInteraction = remember { MutableInteractionSource() }
            val gScale = rememberPressScale(gInteraction, reducedMotion, 0.98f)
            Surface(
                shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { scaleX = gScale; scaleY = gScale }
                    .clickable(interactionSource = gInteraction, indication = LocalIndication.current) { showGroupSheet = true },
            ) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Учебная группа", fontSize = 12.sp, color = p.textMuted)
                        Text(currentGroup, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                    }
                    Surface(shape = RoundedCornerShape(99.dp), color = p.elevated) {
                        Text("Сменить", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                    }
                }
            }
        }

        // Секция: Сервисы (всё из бывшей левой панели в 2-колоночной сетке)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("СЕРВИСЫ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, color = p.textMuted, modifier = Modifier.padding(start = 4.dp))
                services.chunked(2).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = p.surface,
                                border = BorderStroke(1.dp, p.border),
                                modifier = Modifier.weight(1f).clickable { onNavigate(item.tabId) },
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(item.tint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(item.icon, null, tint = item.tint, modifier = Modifier.size(19.dp))
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.sub, fontSize = 11.5.sp, color = p.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Секция: Новогоднее оформление
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("НОВОГОДНЕЕ ОФОРМЛЕНИЕ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, color = p.textMuted, modifier = Modifier.padding(start = 4.dp))
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.AcUnit, null, tint = p.accent, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Снегопад", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = p.textPrimary)
                                    Text("Живой рандомный снег с ветром", fontSize = 11.5.sp, color = p.textMuted)
                                }
                            }
                            Switch(checked = snowMode, onCheckedChange = onSnowChanged)
                        }
                        HorizontalDivider(color = p.border)
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFFFFD166), modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Новогодняя гирлянда", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = p.textPrimary)
                                    Text("Тёплые огоньки в верхней части экрана", fontSize = 11.5.sp, color = p.textMuted)
                                }
                            }
                            Switch(checked = garlandMode, onCheckedChange = onGarlandChanged)
                        }
                    }
                }
            }
        }

        // Секция: Внешний вид
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ВНЕШНИЙ ВИД", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, color = p.textMuted, modifier = Modifier.padding(start = 4.dp))
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Тема приложения", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        APP_PALETTES.chunked(4).forEach { rowPalettes ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowPalettes.forEach { pal ->
                                    val selected = pal.id == themeId
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f).clickable { onThemeChanged(pal.id) },
                                    ) {
                                        Box(
                                            Modifier.size(38.dp).clip(CircleShape).background(pal.bg)
                                                .border(if (selected) 2.5.dp else 1.dp, if (selected) p.accent else p.border, CircleShape)
                                        ) {
                                            Box(Modifier.size(14.dp).align(Alignment.Center).clip(CircleShape).background(pal.accent))
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(pal.label, fontSize = 10.5.sp, color = if (selected) p.textPrimary else p.textMuted, maxLines = 1)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = p.border)
                        Row(
                            Modifier.fillMaxWidth().clickable { showColorsExpanded = !showColorsExpanded }.padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Цвета типов пар", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = p.textPrimary)
                                Text("Лекция, практика, лабораторная, экзамен", fontSize = 11.5.sp, color = p.textMuted)
                            }
                            Icon(
                                if (showColorsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                null, tint = p.textMuted,
                            )
                        }
                        AnimatedVisibility(visible = showColorsExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                                ColorPickerRow(p, "Лекция", colors.lecture) { onColorsChanged(colors.copy(lecture = it)) }
                                ColorPickerRow(p, "Практика", colors.practice) { onColorsChanged(colors.copy(practice = it)) }
                                ColorPickerRow(p, "Лабораторная", colors.lab) { onColorsChanged(colors.copy(lab = it)) }
                                ColorPickerRow(p, "Зачёт / экзамен", colors.exam) { onColorsChanged(colors.copy(exam = it)) }
                            }
                        }
                    }
                }
            }
        }

        // Секция: Учёба и подгруппы
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("УЧЁБА", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, color = p.textMuted, modifier = Modifier.padding(start = 4.dp))
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clickable { showSubgroupsExpanded = !showSubgroupsExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Подгруппы по предметам", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                Text(
                                    if (multiSubgroupSubjects.isEmpty()) "Нет деления в текущей неделе"
                                    else "Настроено $configuredSgCount из ${multiSubgroupSubjects.size}",
                                    fontSize = 12.sp, color = p.textMuted,
                                )
                            }
                            if (multiSubgroupSubjects.isNotEmpty()) {
                                Icon(
                                    if (showSubgroupsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    null, tint = p.textMuted,
                                )
                            }
                        }
                        AnimatedVisibility(visible = showSubgroupsExpanded && multiSubgroupSubjects.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                                Text("Выберите свою подгруппу — лишние пары скроются в расписании и на виджете.", fontSize = 12.sp, color = p.textMuted)
                                SubgroupBulkRow(multiSubgroupSubjects, subgroups, onBulkSubgroup)
                                multiSubgroupSubjects.forEach { (subject, sgList) ->
                                    SubgroupSubjectSelector(p, subject, sgList, subgroups[subject] ?: "all", onSubgroupChanged)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Секция: Приложение и ссылки
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ПРИЛОЖЕНИЕ И ССЫЛКИ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, color = p.textMuted, modifier = Modifier.padding(start = 4.dp))
                Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Обновления", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                Text("Версия v${AppUpdater.CURRENT_VERSION}", fontSize = 12.sp, color = p.textMuted)
                            }
                            if (updateInfo?.hasUpdate == true) {
                                Button(
                                    onClick = {
                                        AppUpdater.startDownload(context, updateInfo!!)
                                        Toast.makeText(context, "Загрузка APK началась...", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(99.dp),
                                ) { Text("Скачать v${updateInfo!!.latestVersion}", fontSize = 12.5.sp) }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            checkingUpdate = true
                                            updateStatus = null
                                            val info = withContext(Dispatchers.IO) { runCatching { AppUpdater.checkForUpdate(context) }.getOrNull() }
                                            checkingUpdate = false
                                            if (info == null) updateStatus = "Релизов на GitHub пока нет или нет сети"
                                            else if (info.hasUpdate) {
                                                updateInfo = info
                                                updateStatus = "Доступна новая версия v${info.latestVersion}!"
                                            } else {
                                                updateStatus = "Установлена последняя версия (v${AppUpdater.CURRENT_VERSION})"
                                            }
                                        }
                                    },
                                    enabled = !checkingUpdate,
                                    shape = RoundedCornerShape(99.dp),
                                ) { Text(if (checkingUpdate) "Проверяем..." else "Проверить", fontSize = 12.5.sp) }
                            }
                        }
                        if (updateStatus != null) {
                            Text(updateStatus!!, fontSize = 12.5.sp, color = p.accent)
                        }
                        HorizontalDivider(color = p.border)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/petrsuwidgets"))) } },
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(TelegramPlaneIcon, null, tint = p.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Telegram", fontSize = 13.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://moodle2.petrsu.ru/my/courses.php"))) } },
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Moodle 2", fontSize = 13.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGroupSheet) {
        GroupPickerSheet(p, currentGroup, onDismiss = { showGroupSheet = false }, onSelect = { code ->
            onGroupSelected(code)
            showGroupSheet = false
            Toast.makeText(context, "Выбрана группа $code", Toast.LENGTH_SHORT).show()
        })
    }
}

@Composable
private fun ColorPickerRow(p: AppPalette, label: String, selectedColor: Long, onPick: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 13.sp, color = p.textMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PetrsuRepository.COLOR_SWATCHES.forEach { hex ->
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(Color(hex))
                        .border(if (hex == selectedColor) 2.5.dp else 0.dp, p.textPrimary, CircleShape)
                        .clickable { onPick(hex) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupPickerSheet(p: AppPalette, currentGroup: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var groups by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    val ctx = LocalContext.current
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { runCatching { PetrsuRepository.fetchGroups(ctx) }.getOrNull() }?.let { groups = it }
        loading = false
    }

    val filtered by remember(groups, query) {
        derivedStateOf {
            val q = query.trim().lowercase()
            if (q.isBlank()) groups.take(50) else groups.filter { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }.take(50)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.surface, contentColor = p.textPrimary) {
        Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Выбор группы ПетрГУ", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("Поиск группы (например 66101)...") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
            )
            if (loading) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = p.accent) }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(filtered, key = { it.first }) { (code, title) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (code == currentGroup) p.hero else p.elevated,
                            modifier = Modifier.fillMaxWidth().clickable { onSelect(code) },
                        ) {
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(code, fontWeight = FontWeight.SemiBold, color = if (code == currentGroup) Color.White else p.textPrimary)
                                Text(title, fontSize = 12.sp, color = if (code == currentGroup) Color(0xFFD0DEFA) else p.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private class SnowParticle(
    var x: Float,
    var y: Float,
    var radius: Float,
    var speedY: Float,
    var driftX: Float,
    var swayAmp: Float,
    var swayFreq: Float,
    var phase: Float,
    var alpha: Float,
    var isCrystal: Boolean,
    var angle: Float,
    var spinSpeed: Float,
)

private fun randomSnowParticle(rng: Random, startRandomY: Boolean): SnowParticle {
    val depth = rng.nextFloat() // 0 = дальний мелкий, 1 = ближний крупный
    val isCrystal = depth > 0.78f
    return SnowParticle(
        x = rng.nextFloat(),
        y = if (startRandomY) rng.nextFloat() else -rng.nextFloat() * 0.12f,
        radius = 1.4f + depth * 3.4f,
        speedY = 0.032f + depth * 0.068f + rng.nextFloat() * 0.015f,
        driftX = (rng.nextFloat() - 0.5f) * 0.014f,
        swayAmp = 0.008f + rng.nextFloat() * 0.022f,
        swayFreq = 0.6f + rng.nextFloat() * 1.4f,
        phase = rng.nextFloat() * (2f * PI.toFloat()),
        alpha = 0.22f + depth * 0.56f,
        isCrystal = isCrystal,
        angle = rng.nextFloat() * (2f * PI.toFloat()),
        spinSpeed = (rng.nextFloat() - 0.5f) * 1.1f,
    )
}

@Composable
fun SnowfallOverlay(isDark: Boolean) {
    val rng = remember { Random(System.nanoTime()) }
    val particles = remember { List(56) { randomSnowParticle(rng, startRandomY = true) } }
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        var elapsed = 0f
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    elapsed += dt
                    val windGust = (sin(elapsed * 0.37) * 0.012 + sin(elapsed * 0.13 + 1.4) * 0.008).toFloat()
                    for (p in particles) {
                        p.y += p.speedY * dt
                        p.x += (p.driftX + windGust + sin((elapsed * p.swayFreq + p.phase).toDouble()).toFloat() * p.swayAmp) * dt
                        p.angle += p.spinSpeed * dt
                        if (p.y > 1.04f) {
                            val fresh = randomSnowParticle(rng, startRandomY = false)
                            p.x = fresh.x
                            p.y = fresh.y
                            p.radius = fresh.radius
                            p.speedY = fresh.speedY
                            p.driftX = fresh.driftX
                            p.swayAmp = fresh.swayAmp
                            p.swayFreq = fresh.swayFreq
                            p.phase = fresh.phase
                            p.alpha = fresh.alpha
                            p.isCrystal = fresh.isCrystal
                            p.angle = fresh.angle
                            p.spinSpeed = fresh.spinSpeed
                        }
                        if (p.x < -0.04f) p.x += 1.08f
                        if (p.x > 1.04f) p.x -= 1.08f
                    }
                    frameTick = now
                }
                lastNanos = now
            }
        }
    }

    val baseColor = if (isDark) Color(0xFFF2F7FF) else Color(0xFF7CA4DE)
    Canvas(modifier = Modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        val w = size.width
        val h = size.height
        val densityScale = density
        for (f in particles) {
            val cx = f.x * w
            val cy = f.y * h
            val r = f.radius * densityScale * 0.62f
            val a = if (isDark) f.alpha else (f.alpha * 0.85f).coerceAtMost(0.75f)
            if (f.isCrystal && r > 2.2f) {
                // Мягкий ореол + 6-лучевая снежинка
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(baseColor.copy(alpha = a * 0.45f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r * 2.2f,
                    ),
                    radius = r * 2.2f,
                    center = Offset(cx, cy),
                )
                val armLen = r * 1.35f
                val strokeW = (r * 0.24f).coerceAtLeast(1f)
                for (k in 0 until 3) {
                    val theta = f.angle + k * (PI.toFloat() / 3f)
                    val dx = cos(theta.toDouble()).toFloat() * armLen
                    val dy = sin(theta.toDouble()).toFloat() * armLen
                    drawLine(
                        color = baseColor.copy(alpha = a),
                        start = Offset(cx - dx, cy - dy),
                        end = Offset(cx + dx, cy + dy),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                }
            } else {
                // Пушистая мягкая снежинка с радиальным градиентом
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(baseColor.copy(alpha = a), baseColor.copy(alpha = a * 0.35f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r * 1.45f,
                    ),
                    radius = r * 1.45f,
                    center = Offset(cx, cy),
                )
            }
        }
    }
}

@Composable
fun NewYearGarlandOverlay(isDark: Boolean, animated: Boolean) {
    val bulbColors = remember {
        listOf(
            Color(0xFFFFD166), // тёплый янтарь
            Color(0xFFFF6B6B), // мягкий коралл
            Color(0xFF52D18A), // хвойный зелёный
            Color(0xFF7CC6FE), // ледяной голубой
            Color(0xFFFFE8A3), // тёплый белый
        )
    }
    var phase by remember { mutableFloatStateOf(0f) }
    if (animated) {
        LaunchedEffect(Unit) {
            var last = 0L
            while (true) {
                withFrameNanos { now ->
                    if (last != 0L) {
                        val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        phase = (phase + dt * 1.8f) % (2f * PI.toFloat() * 100f)
                    }
                    last = now
                }
            }
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
    ) {
        val w = size.width
        val sag = 13.dp.toPx()
        val topY = 2.dp.toPx()
        val wireColor = if (isDark) Color(0x6694A3B8) else Color(0x66334155)

        // Провисающий провод из 2 мягких дуг
        val wirePath = Path().apply {
            moveTo(0f, topY)
            quadraticTo(w * 0.25f, topY + sag * 1.55f, w * 0.5f, topY + sag * 0.35f)
            quadraticTo(w * 0.75f, topY + sag * 1.55f, w, topY)
        }
        drawPath(wirePath, color = wireColor, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))

        val bulbCount = 13
        for (i in 0 until bulbCount) {
            val tGlobal = (i + 0.5f) / bulbCount
            val bx = tGlobal * w
            val by = if (tGlobal <= 0.5f) {
                val u = tGlobal * 2f
                val y0 = topY
                val y1 = topY + sag * 1.55f
                val y2 = topY + sag * 0.35f
                (1 - u) * (1 - u) * y0 + 2 * (1 - u) * u * y1 + u * u * y2
            } else {
                val u = (tGlobal - 0.5f) * 2f
                val y0 = topY + sag * 0.35f
                val y1 = topY + sag * 1.55f
                val y2 = topY
                (1 - u) * (1 - u) * y0 + 2 * (1 - u) * u * y1 + u * u * y2
            }

            val base = bulbColors[i % bulbColors.size]
            val pulse = if (animated) (0.58f + 0.42f * sin((phase + i * 0.85f).toDouble()).toFloat()) else 0.85f
            val socketY = by + 2.5.dp.toPx()
            val bulbY = by + 6.5.dp.toPx()

            // Цоколь
            drawLine(
                color = wireColor,
                start = Offset(bx, by),
                end = Offset(bx, socketY + 1.5.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // Мягкое свечение
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(base.copy(alpha = (if (isDark) 0.42f else 0.26f) * pulse), Color.Transparent),
                    center = Offset(bx, bulbY),
                    radius = 12.dp.toPx(),
                ),
                radius = 12.dp.toPx(),
                center = Offset(bx, bulbY),
            )
            // Сама лампочка
            drawCircle(
                color = base.copy(alpha = 0.55f + 0.45f * pulse),
                radius = 3.1.dp.toPx(),
                center = Offset(bx, bulbY),
            )
            // Блик в центре лампочки
            drawCircle(
                color = Color.White.copy(alpha = 0.65f * pulse),
                radius = 1.1.dp.toPx(),
                center = Offset(bx - 0.7.dp.toPx(), bulbY - 0.8.dp.toPx()),
            )
        }
    }
}
