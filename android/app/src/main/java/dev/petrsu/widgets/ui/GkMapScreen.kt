package dev.petrsu.widgets.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.petrsu.widgets.AppPalette
import dev.petrsu.widgets.data.IaisClient
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private data class GkCategory(val id: String, val label: String, val color: Color)

private data class GkPlace(
    val id: String,
    val floor: Int,
    val code: String,
    val name: String,
    val category: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val doorNode: String,
    val description: String,
    val aliases: List<String> = emptyList(),
    val popular: Boolean = false,
) {
    val cx: Float get() = x + w / 2f
    val cy: Float get() = y + h / 2f
}

private data class GkRect(val x: Float, val y: Float, val w: Float, val h: Float)

private data class GkNavNode(
    val id: String,
    val floor: Int,
    val x: Float,
    val y: Float,
    val stairLabel: String? = null,
)

private data class GkEdge(val a: String, val b: String, val customWeight: Float? = null)

private data class GkRouteStep(
    val index: Int,
    val floor: Int,
    val points: List<Offset>,
    val isFirst: Boolean,
    val isLast: Boolean,
    val targetFloor: Int?,
    val transitionUp: Boolean,
    val instruction: String,
)

private data class GkRouteResult(
    val start: GkPlace,
    val end: GkPlace,
    val steps: List<GkRouteStep>,
    val meters: Int,
    val minutes: Int,
)

private object GkMapRepository {
    const val WORLD_W = 1000f
    const val WORLD_H = 720f
    const val METERS_PER_UNIT = 0.14f

    val availableFloors = listOf(2, -1)

    val categories = listOf(
        GkCategory("hall", "Залы и парки", Color(0xFFF59E0B)),
        GkCategory("food", "Еда", Color(0xFFF97316)),
        GkCategory("wardrobe", "Раздевалка", Color(0xFF3B82F6)),
        GkCategory("admin", "Кабинеты", Color(0xFF22C55E)),
        GkCategory("room", "Аудитории", Color(0xFF6366F1)),
        GkCategory("stairs", "Лестницы", Color(0xFF94A3B8)),
        GkCategory("exit", "Выходы", Color(0xFF10B981)),
    )

    fun categoryColor(cat: String): Color =
        categories.firstOrNull { it.id == cat }?.color ?: Color(0xFF6366F1)

    fun floorLabel(f: Int): String = if (f == -1) "−1 этаж (подвал)" else "$f этаж"
    fun floorShort(f: Int): String = if (f == -1) "-1" else "$f"

    fun footprints(floor: Int): List<GkRect> = when (floor) {
        2 -> listOf(
            GkRect(88f, 260f, 108f, 194f),
            GkRect(92f, 454f, 130f, 178f),
            GkRect(196f, 428f, 572f, 98f),
            GkRect(498f, 44f, 114f, 384f),
            GkRect(756f, 266f, 116f, 368f),
        )
        -1 -> listOf(
            GkRect(136f, 286f, 180f, 140f),
            GkRect(316f, 336f, 144f, 76f),
            GkRect(460f, 314f, 98f, 98f),
            GkRect(498f, 66f, 114f, 248f),
            GkRect(520f, 412f, 96f, 156f),
            GkRect(416f, 568f, 258f, 64f),
        )
        else -> emptyList()
    }

    fun corridors(floor: Int): List<GkRect> = when (floor) {
        2 -> listOf(
            GkRect(132f, 274f, 22f, 204f),
            GkRect(132f, 468f, 696f, 20f),
            GkRect(546f, 60f, 20f, 418f),
            GkRect(806f, 280f, 22f, 340f),
        )
        -1 -> listOf(
            GkRect(204f, 298f, 22f, 118f),
            GkRect(204f, 356f, 364f, 24f),
            GkRect(548f, 78f, 20f, 290f),
            GkRect(548f, 374f, 20f, 230f),
            GkRect(428f, 584f, 140f, 20f),
        )
        else -> emptyList()
    }

    val allPlaces: List<GkPlace> = listOf(
        // === 2 этаж ===
        GkPlace("2-act-hall", 2, "АЗ", "Актовый зал", "hall", 98f, 526f, 118f, 98f, "n2-left-hall", "Большой актовый зал ПетрГУ в левом крыле 2-го этажа.", listOf("актовый", "зал"), true),
        GkPlace("2-gp", 2, "ГП", "Гуманитарный парк", "hall", 96f, 404f, 34f, 58f, "n2-left-junc", "Гуманитарный парк ПетрГУ у левой лестницы.", listOf("гп", "парк", "коворкинг"), true),
        GkPlace("2-left-stairs", 2, "Л1", "Левая лестница", "stairs", 156f, 416f, 38f, 48f, "n2-left-stairs", "Основная лестница левого крыла (рядом тактильный стенд).", listOf("лестница", "вход")),
        GkPlace("2-left-north-rooms", 2, "201–216", "Аудитории левого крыла", "room", 96f, 292f, 34f, 108f, "n2-left-mid", "Учебные аудитории вдоль ул. Анохина.", listOf("201", "202", "204", "206", "208", "210", "212", "214", "216")),
        GkPlace("2-left-east-rooms", 2, "217–224", "Кабинеты левого крыла", "room", 156f, 292f, 34f, 118f, "n2-left-mid", "Кабинеты восточной стороны левого крыла.", listOf("217", "218", "220", "222", "224")),
        GkPlace("2-left-top-exit", 2, "ЗВ", "Запасная лестница (левое крыло)", "exit", 132f, 264f, 56f, 24f, "n2-left-top", "Запасной выход левого крыла.", listOf("выход")),

        GkPlace("2-rector", 2, "Р", "Кабинет ректора", "admin", 204f, 432f, 54f, 34f, "n2-c1", "Кабинет ректора ПетрГУ.", listOf("ректор", "ректорат")),
        GkPlace("2-priemnaya", 2, "П", "Приёмная ректора", "admin", 260f, 432f, 28f, 34f, "n2-c1", "Приёмная ректора и первого проректора.", listOf("приемная")),
        GkPlace("2-first-prorector", 2, "ПП", "Первый проректор", "admin", 290f, 432f, 34f, 34f, "n2-c2", "Кабинет первого проректора.", listOf("проректор")),
        GkPlace("2-museum", 2, "МУЗ", "Музей истории ПетрГУ", "hall", 326f, 432f, 54f, 34f, "n2-c3", "Музей истории Петрозаводского государственного университета.", listOf("музей"), true),
        GkPlace("2-ao", 2, "АО", "Информационно-аналитический отдел", "admin", 382f, 432f, 28f, 34f, "n2-c4", "Информационно-аналитический отдел."),
        GkPlace("2-sv", 2, "СВ", "Служба внутреннего контроля", "admin", 412f, 432f, 24f, 34f, "n2-c4", "Служба внутреннего контроля."),
        GkPlace("2-vr", 2, "ВР", "Ведущий редактор", "admin", 438f, 432f, 24f, 34f, "n2-c5", "Кабинет ведущего редактора."),
        GkPlace("2-org", 2, "О", "Орготдел", "admin", 464f, 432f, 24f, 34f, "n2-c5", "Организационный отдел."),
        GkPlace("2-central-stairs", 2, "Л2", "Центральная лестница", "stairs", 490f, 430f, 30f, 36f, "n2-c-stairs", "Центральная лестница, связывающая 2-й этаж с вестибюлем и подвалом (−1 этаж).", listOf("центральная", "лестница")),
        GkPlace("2-archive", 2, "АР", "Архив", "admin", 522f, 432f, 22f, 34f, "n2-north-junc", "Архив университета."),
        GkPlace("2-north-stairs", 2, "Л3", "Лестница у крыла столовой", "stairs", 568f, 414f, 38f, 52f, "n2-north-stairs", "Лестница у примыкания северного крыла (столовая)."),
        GkPlace("2-center-east-north", 2, "240–254", "Аудитории центра (восток)", "room", 616f, 432f, 146f, 34f, "n2-c7", "Учебные аудитории восточной части центрального коридора.", listOf("240", "242", "244", "245", "246", "248", "250", "252", "254")),

        GkPlace("2-ps", 2, "ПС", "Пресс-служба", "admin", 282f, 490f, 42f, 32f, "n2-c2", "Пресс-служба ПетрГУ."),
        GkPlace("2-conf", 2, "КЗ", "Конференц-зал", "hall", 326f, 490f, 88f, 32f, "n2-c3", "Конференц-зал в центральной части 2-го этажа.", listOf("конференц"), true),
        GkPlace("2-kk", 2, "КК", "Кабинет КК", "admin", 416f, 490f, 36f, 32f, "n2-c4", "Служебный кабинет рядом с конференц-залом."),
        GkPlace("2-yuo", 2, "ЮО", "Юридический отдел", "admin", 454f, 490f, 34f, 32f, "n2-c5", "Юридический отдел ПетрГУ."),
        GkPlace("2-po", 2, "ПО", "Профком обучающихся", "admin", 490f, 490f, 34f, 32f, "n2-c-stairs", "Профком обучающихся ПетрГУ — справки, матпомощь, билеты.", listOf("профком", "профсоюз"), true),
        GkPlace("2-kanc", 2, "К", "Канцелярия", "admin", 526f, 490f, 28f, 32f, "n2-north-junc", "Канцелярия университета."),
        GkPlace("2-pv", 2, "ПВ", "Проректор по воспитательной работе", "admin", 556f, 490f, 46f, 32f, "n2-north-junc", "Проректор по воспитательной и социальной работе."),
        GkPlace("2-center-east-south", 2, "231–239", "Аудитории 231–239", "room", 616f, 490f, 146f, 32f, "n2-c7", "Учебные аудитории южной стороны центрального коридора.", listOf("231", "233", "235", "237", "239")),

        GkPlace("2-zav", 2, "З", "Заведующие корпусом", "admin", 568f, 346f, 38f, 52f, "n2-north-1", "Кабинет заведующих главным корпусом."),
        GkPlace("2-north-mid-rooms", 2, "260–276", "Аудитории северного крыла", "room", 504f, 170f, 40f, 228f, "n2-north-2", "Кабинеты и учебные аудитории северного крыла.", listOf("260", "262", "264", "266", "268", "270", "272", "274", "276")),
        GkPlace("2-north-east-rooms", 2, "277–288", "Кабинеты северного крыла", "room", 568f, 170f, 38f, 172f, "n2-north-2", "Кабинеты восточной стороны северного крыла.", listOf("277", "278", "280", "282", "284", "286", "288")),
        GkPlace("2-canteen", 2, "С", "Столовая", "food", 504f, 54f, 102f, 108f, "n2-north-top", "Студенческая столовая в северном крыле 2-го этажа.", listOf("столовая", "еда", "буфет", "обед"), true),

        GkPlace("2-right-stairs", 2, "Л4", "Правая лестница", "stairs", 764f, 422f, 40f, 44f, "n2-right-junc", "Лестница правого крыла (связывает с южным крылом подвала)."),
        GkPlace("2-right-north", 2, "255–259", "Аудитории правого крыла (север)", "room", 764f, 278f, 40f, 136f, "n2-right-top", "Аудитории северной части правого крыла.", listOf("255", "256", "257", "258", "259")),
        GkPlace("2-right-east", 2, "290–298", "Аудитории правого крыла (восток)", "room", 830f, 278f, 36f, 344f, "n2-right-south", "Аудитории вдоль ул. Антикайнена.", listOf("290", "292", "294", "296", "298")),
        GkPlace("2-right-south-exit", 2, "ЗВ2", "Выход правого крыла (юг)", "exit", 774f, 594f, 54f, 32f, "n2-right-bottom", "Торцевой эвакуационный выход правого крыла."),

        // === −1 этаж (Подвал / Раздевалка) ===
        GkPlace("m1-wardrobe-west", -1, "Г1", "Гардероб (основная раздевалка)", "wardrobe", 144f, 296f, 58f, 120f, "nm1-wardrobe-w", "Основная студенческая раздевалка Главного корпуса (−1 этаж).", listOf("гардероб", "раздевалка", "куртки", "подвал"), true),
        GkPlace("m1-wardrobe-east", -1, "Г2", "Раздевалка (восточный зал)", "wardrobe", 230f, 296f, 78f, 56f, "nm1-wardrobe-e", "Вторая секция гардероба рядом с проходом к лестницам.", listOf("гардероб", "раздевалка"), true),
        GkPlace("m1-exit-15", -1, "В15", "Выход 15 (гардероб, север)", "exit", 196f, 286f, 38f, 22f, "nm1-wardrobe-w", "Выход №15 из северной части гардероба.", listOf("15")),
        GkPlace("m1-exit-5", -1, "В5", "Выход 5 (гардероб, запад)", "exit", 136f, 348f, 26f, 30f, "nm1-wardrobe-w", "Западный выход №5 из раздевалки.", listOf("5")),
        GkPlace("m1-exit-16", -1, "В16", "Выход 16 (гардероб, юг)", "exit", 196f, 404f, 38f, 22f, "nm1-wardrobe-w", "Южный выход №16 из гардероба.", listOf("16")),
        GkPlace("m1-exit-17", -1, "В17", "Выход 17", "exit", 248f, 392f, 56f, 28f, "nm1-wardrobe-e", "Выход №17 у восточного зала раздевалки.", listOf("17")),
        GkPlace("m1-stairs-left", -1, "Л1", "Подъём к левой лестнице (Выход 13/14)", "stairs", 342f, 320f, 94f, 32f, "nm1-stairs-left", "Лестница из подвала к 1-му этажу и левому крылу 2-го этажа.", listOf("13", "14", "лестница")),
        GkPlace("m1-stairs-center", -1, "Л2", "Центральная лестница (Выход 4/1)", "stairs", 472f, 318f, 72f, 34f, "nm1-stairs-center", "Главный подъём из подвала в центральный вестибюль и на 2-й этаж.", listOf("4", "1", "лестница"), true),
        GkPlace("m1-exit-1", -1, "В1", "Выход 1 (восток)", "exit", 572f, 354f, 38f, 30f, "nm1-center-junc", "Восточный выход №1 у центрального перекрёстка подвала."),
        GkPlace("m1-north-rooms", -1, "П-С", "Помещения северного крыла подвала", "room", 504f, 112f, 40f, 190f, "nm1-north-mid", "Помещения северного крыла подвала (выходы 7.1 и 7.3).", listOf("7.1", "7.3")),
        GkPlace("m1-exit-7", -1, "В7", "Выход 7 (северный торец)", "exit", 526f, 70f, 58f, 28f, "nm1-north-top", "Северный торцевой выход №7 (под столовой).", listOf("7")),
        GkPlace("m1-stairs-south", -1, "Л4", "Южная лестница (Выход 18/2)", "stairs", 524f, 472f, 86f, 36f, "nm1-stairs-south", "Лестничный узел южного крыла подвала (подъём к правому крылу 2-го этажа).", listOf("18", "2", "лестница")),
        GkPlace("m1-exit-3", -1, "В3", "Выход 3", "exit", 516f, 544f, 46f, 32f, "nm1-south-bot", "Выход №3 в южной части подвала.", listOf("3")),
        GkPlace("m1-exit-19", -1, "В19", "Выход 19 (южный торец)", "exit", 422f, 576f, 68f, 42f, "nm1-exit-19", "Южный выход №19 и помещения южного блока подвала.", listOf("19")),
    )

    val nodes: Map<String, GkNavNode> = listOf(
        GkNavNode("n2-left-top", 2, 143f, 284f),
        GkNavNode("n2-left-mid", 2, 143f, 352f),
        GkNavNode("n2-left-junc", 2, 143f, 478f),
        GkNavNode("n2-left-hall", 2, 143f, 526f),
        GkNavNode("n2-left-stairs", 2, 175f, 478f, "Левая лестница"),
        GkNavNode("n2-c1", 2, 245f, 478f),
        GkNavNode("n2-c2", 2, 304f, 478f),
        GkNavNode("n2-c3", 2, 362f, 478f),
        GkNavNode("n2-c4", 2, 418f, 478f),
        GkNavNode("n2-c5", 2, 468f, 478f),
        GkNavNode("n2-c-stairs", 2, 505f, 478f, "Центральная лестница"),
        GkNavNode("n2-north-junc", 2, 556f, 478f),
        GkNavNode("n2-c7", 2, 686f, 478f),
        GkNavNode("n2-north-stairs", 2, 556f, 440f, "Лестница у крыла столовой"),
        GkNavNode("n2-north-1", 2, 556f, 372f),
        GkNavNode("n2-north-2", 2, 556f, 256f),
        GkNavNode("n2-north-top", 2, 556f, 158f),
        GkNavNode("n2-right-junc", 2, 817f, 478f, "Правая лестница"),
        GkNavNode("n2-right-top", 2, 817f, 344f),
        GkNavNode("n2-right-south", 2, 817f, 544f),
        GkNavNode("n2-right-bottom", 2, 817f, 604f),

        GkNavNode("nm1-wardrobe-w", -1, 215f, 368f),
        GkNavNode("nm1-wardrobe-e", -1, 274f, 368f),
        GkNavNode("nm1-stairs-left", -1, 388f, 368f, "Подъём к левой лестнице"),
        GkNavNode("nm1-stairs-center", -1, 506f, 368f, "Центральная лестница"),
        GkNavNode("nm1-center-junc", -1, 558f, 368f),
        GkNavNode("nm1-north-mid", -1, 558f, 210f),
        GkNavNode("nm1-north-top", -1, 558f, 98f),
        GkNavNode("nm1-stairs-south", -1, 558f, 490f, "Южная лестница"),
        GkNavNode("nm1-south-bot", -1, 558f, 594f),
        GkNavNode("nm1-exit-19", -1, 468f, 594f),
    ).associateBy { it.id }

    private val edges: List<GkEdge> = listOf(
        GkEdge("n2-left-top", "n2-left-mid"),
        GkEdge("n2-left-mid", "n2-left-junc"),
        GkEdge("n2-left-junc", "n2-left-hall"),
        GkEdge("n2-left-junc", "n2-left-stairs"),
        GkEdge("n2-left-stairs", "n2-c1"),
        GkEdge("n2-c1", "n2-c2"),
        GkEdge("n2-c2", "n2-c3"),
        GkEdge("n2-c3", "n2-c4"),
        GkEdge("n2-c4", "n2-c5"),
        GkEdge("n2-c5", "n2-c-stairs"),
        GkEdge("n2-c-stairs", "n2-north-junc"),
        GkEdge("n2-north-junc", "n2-c7"),
        GkEdge("n2-c7", "n2-right-junc"),
        GkEdge("n2-north-junc", "n2-north-stairs"),
        GkEdge("n2-north-stairs", "n2-north-1"),
        GkEdge("n2-north-1", "n2-north-2"),
        GkEdge("n2-north-2", "n2-north-top"),
        GkEdge("n2-right-junc", "n2-right-top"),
        GkEdge("n2-right-junc", "n2-right-south"),
        GkEdge("n2-right-south", "n2-right-bottom"),

        GkEdge("nm1-wardrobe-w", "nm1-wardrobe-e"),
        GkEdge("nm1-wardrobe-e", "nm1-stairs-left"),
        GkEdge("nm1-stairs-left", "nm1-stairs-center"),
        GkEdge("nm1-stairs-center", "nm1-center-junc"),
        GkEdge("nm1-center-junc", "nm1-north-mid"),
        GkEdge("nm1-north-mid", "nm1-north-top"),
        GkEdge("nm1-center-junc", "nm1-stairs-south"),
        GkEdge("nm1-stairs-south", "nm1-south-bot"),
        GkEdge("nm1-south-bot", "nm1-exit-19"),

        // Межэтажные лестницы (−1 ↔ 2 через 1 этаж)
        GkEdge("nm1-stairs-left", "n2-left-stairs", 180f),
        GkEdge("nm1-stairs-center", "n2-c-stairs", 165f),
        GkEdge("nm1-stairs-south", "n2-right-junc", 195f),
    )

    private val adjacency: Map<String, List<Pair<String, Float>>> by lazy {
        val map = mutableMapOf<String, MutableList<Pair<String, Float>>>()
        nodes.keys.forEach { map[it] = mutableListOf() }
        for (e in edges) {
            val na = nodes[e.a] ?: continue
            val nb = nodes[e.b] ?: continue
            val w = e.customWeight ?: hypot((nb.x - na.x).toDouble(), (nb.y - na.y).toDouble()).toFloat()
            map[e.a]?.add(e.b to w)
            map[e.b]?.add(e.a to w)
        }
        map
    }

    fun matches(p: GkPlace, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return false
        return p.code.lowercase().contains(q) ||
            p.name.lowercase().contains(q) ||
            p.description.lowercase().contains(q) ||
            p.aliases.any { it.lowercase().contains(q) }
    }

    fun buildRoute(start: GkPlace, end: GkPlace): GkRouteResult? {
        val dist = mutableMapOf(start.doorNode to 0f)
        val prev = mutableMapOf<String, String>()
        val visited = mutableSetOf<String>()
        val queue = mutableListOf(start.doorNode to 0f)

        while (queue.isNotEmpty()) {
            queue.sortBy { it.second }
            val (cur, d) = queue.removeAt(0)
            if (!visited.add(cur)) continue
            if (cur == end.doorNode) break
            for ((to, w) in adjacency[cur].orEmpty()) {
                if (to in visited) continue
                val nd = d + w
                val old = dist[to]
                if (old == null || nd < old) {
                    dist[to] = nd
                    prev[to] = cur
                    queue.add(to to nd)
                }
            }
        }

        val totalUnits = dist[end.doorNode] ?: return null
        val pathIds = mutableListOf<String>()
        var cur: String? = end.doorNode
        while (cur != null) {
            pathIds.add(0, cur)
            cur = prev[cur]
        }

        // Разбиение на шаги по этажам
        val grouped = mutableListOf<Pair<Int, MutableList<GkNavNode>>>()
        for (nid in pathIds) {
            val node = nodes[nid] ?: continue
            if (grouped.isEmpty() || grouped.last().first != node.floor) {
                grouped.add(node.floor to mutableListOf(node))
            } else {
                grouped.last().second.add(node)
            }
        }

        val steps = grouped.mapIndexed { idx, (fl, segNodes) ->
            val isFirst = idx == 0
            val isLast = idx == grouped.lastIndex
            val nextFloor = grouped.getOrNull(idx + 1)?.first
            val pts = mutableListOf<Offset>()
            if (isFirst) pts.add(Offset(start.cx, start.cy))
            segNodes.forEach { pts.add(Offset(it.x, it.y)) }
            if (isLast) pts.add(Offset(end.cx, end.cy))

            val up = (nextFloor ?: fl) > fl
            val instruction = if (!isLast && nextFloor != null) {
                val hint = segNodes.lastOrNull()?.stairLabel?.let { " ($it)" } ?: ""
                val via = if (kotlin.math.abs(nextFloor - fl) > 1) " через 1 этаж" else ""
                if (up) "По лестнице вверх на ${floorLabel(nextFloor)}$via$hint"
                else "По лестнице вниз на ${floorLabel(nextFloor)}$via$hint"
            } else {
                "К точке Б (${end.name})"
            }

            GkRouteStep(
                index = idx,
                floor = fl,
                points = pts,
                isFirst = isFirst,
                isLast = isLast,
                targetFloor = nextFloor,
                transitionUp = up,
                instruction = instruction,
            )
        }

        val meters = max(8, (totalUnits * METERS_PER_UNIT).roundToInt())
        val minutes = max(1, ceil(meters / 65.0).toInt())
        return GkRouteResult(start, end, steps, meters, minutes)
    }
}

@Composable
fun GkMapScreen(
    p: AppPalette,
    onOpenDrawer: () -> Unit,
    onOpenIais: () -> Unit,
) {
    val context = LocalContext.current
    val isIaisAuthorized = remember { IaisClient.isLoggedIn(context) }

    if (!isIaisAuthorized) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(p.bg)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Назад", tint = p.textPrimary)
                }
                Text("Карта ГК", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = p.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, p.border, RoundedCornerShape(20.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = p.accent)
                        Text("Доступ только через ИАИС", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                    }
                    Text(
                        "В целях безопасности интерактивная карта Главного корпуса (2 этаж и −1 этаж с раздевалкой) и прокладка маршрутов открываются только после входа в ИАИС.",
                        fontSize = 14.sp,
                        color = p.textMuted,
                        lineHeight = 20.sp,
                    )
                    Button(
                        onClick = onOpenIais,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.pillInk),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Войти через ИАИС", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        return
    }

    var floor by remember { mutableIntStateOf(2) }
    var selected by remember { mutableStateOf<GkPlace?>(null) }
    var activeCategory by remember { mutableStateOf<String?>(null) }

    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var routeMode by remember { mutableStateOf(false) }
    var routeStart by remember { mutableStateOf<GkPlace?>(null) }
    var routeEnd by remember { mutableStateOf<GkPlace?>(null) }
    var pickingSlot by remember { mutableStateOf<String?>(null) } // "start" | "end"
    var slotQuery by remember { mutableStateOf("") }
    var stepIdx by remember { mutableIntStateOf(0) }

    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val route = remember(routeMode, routeStart, routeEnd) {
        if (routeMode && routeStart != null && routeEnd != null) {
            GkMapRepository.buildRoute(routeStart!!, routeEnd!!)
        } else null
    }

    LaunchedEffect(route) {
        stepIdx = 0
        route?.steps?.firstOrNull()?.let { floor = it.floor }
    }

    val activeStep = route?.steps?.getOrNull(stepIdx)

    val floorPlaces = remember(floor) {
        GkMapRepository.allPlaces.filter { it.floor == floor }
    }

    val searchResults = remember(searchQuery, slotQuery, pickingSlot) {
        val q = if (pickingSlot != null) slotQuery else searchQuery
        if (q.isBlank()) GkMapRepository.allPlaces.filter { it.popular }
        else GkMapRepository.allPlaces.filter { GkMapRepository.matches(it, q) }.take(12)
    }

    fun selectPlace(place: GkPlace) {
        if (routeMode && pickingSlot != null) {
            if (pickingSlot == "start") routeStart = place else routeEnd = place
            pickingSlot = null
            slotQuery = ""
            floor = place.floor
            return
        }
        floor = place.floor
        selected = place
        searchOpen = false
        searchQuery = ""
    }

    fun startRouteTo(target: GkPlace) {
        val defStart = if (target.floor == 2) {
            GkMapRepository.allPlaces.first { it.id == "m1-wardrobe-west" }
        } else {
            GkMapRepository.allPlaces.first { it.id == "2-central-stairs" }
        }
        routeStart = if (defStart.id == target.id) GkMapRepository.allPlaces.first { it.id != target.id } else defStart
        routeEnd = target
        routeMode = true
        selected = null
        searchOpen = false
        pickingSlot = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121316)),
    ) {
        // Верхняя шапка с меню и поиском
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF17191F))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Назад", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Главный корпус · ПетрГУ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "${GkMapRepository.floorLabel(floor)} · пр. Ленина, 33",
                    fontSize = 11.5.sp,
                    color = Color(0xFF94A3B8),
                )
            }
            TextButton(
                onClick = {
                    if (routeMode) {
                        routeMode = false
                        pickingSlot = null
                    } else {
                        routeMode = true
                        routeStart = GkMapRepository.allPlaces.first { it.id == "m1-wardrobe-west" }
                        routeEnd = GkMapRepository.allPlaces.first { it.id == "2-canteen" }
                        selected = null
                        searchOpen = false
                    }
                },
            ) {
                Text(
                    if (routeMode) "Закрыть" else "Маршрут",
                    color = Color(0xFF60A5FA),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Основная интерактивная область карты
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF121316)),
        ) {
            // Интерактивный Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, panChange, zoomChange, _ ->
                            zoom = (zoom * zoomChange).coerceIn(0.75f, 3.2f)
                            pan += panChange
                        }
                    }
                    .pointerInput(floor, zoom, pan, canvasSize, routeMode, pickingSlot) {
                        detectTapGestures { tap ->
                            if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                            val baseScale = min(
                                canvasSize.width / GkMapRepository.WORLD_W,
                                canvasSize.height / GkMapRepository.WORLD_H,
                            )
                            val effScale = baseScale * zoom
                            val originX = (canvasSize.width - GkMapRepository.WORLD_W * effScale) / 2f + pan.x
                            val originY = (canvasSize.height - GkMapRepository.WORLD_H * effScale) / 2f + pan.y
                            val wx = (tap.x - originX) / effScale
                            val wy = (tap.y - originY) / effScale

                            val hit = GkMapRepository.allPlaces
                                .filter { it.floor == floor }
                                .firstOrNull { wx in it.x..(it.x + it.w) && wy in it.y..(it.y + it.h) }
                            if (hit != null) {
                                selectPlace(hit)
                            } else {
                                selected = null
                                searchOpen = false
                            }
                        }
                    },
            ) {
                val baseScale = min(size.width / GkMapRepository.WORLD_W, size.height / GkMapRepository.WORLD_H)
                val effScale = baseScale * zoom
                val ox = (size.width - GkMapRepository.WORLD_W * effScale) / 2f + pan.x
                val oy = (size.height - GkMapRepository.WORLD_H * effScale) / 2f + pan.y

                fun sx(x: Float) = ox + x * effScale
                fun sy(y: Float) = oy + y * effScale
                fun sw(w: Float) = w * effScale

                // Контур стен
                for (fp in GkMapRepository.footprints(floor)) {
                    drawRoundRect(
                        color = Color(0xFF1B1E25),
                        topLeft = Offset(sx(fp.x), sy(fp.y)),
                        size = Size(sw(fp.w), sw(fp.h)),
                        cornerRadius = CornerRadius(sw(6f), sw(6f)),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.24f),
                        topLeft = Offset(sx(fp.x), sy(fp.y)),
                        size = Size(sw(fp.w), sw(fp.h)),
                        cornerRadius = CornerRadius(sw(6f), sw(6f)),
                        style = Stroke(width = max(1.5f, sw(2f))),
                    )
                }

                // Коридоры
                for (cor in GkMapRepository.corridors(floor)) {
                    drawRoundRect(
                        color = Color(0xFF252933),
                        topLeft = Offset(sx(cor.x), sy(cor.y)),
                        size = Size(sw(cor.w), sw(cor.h)),
                        cornerRadius = CornerRadius(sw(4f), sw(4f)),
                    )
                }

                val textPaint = Paint().apply {
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }

                // Помещения
                for (pl in floorPlaces) {
                    val catColor = GkMapRepository.categoryColor(pl.category)
                    val isSel = selected?.id == pl.id || (routeMode && (routeStart?.id == pl.id || routeEnd?.id == pl.id))
                    val isFiltered = activeCategory != null && pl.category == activeCategory
                    val dimmed = activeCategory != null && pl.category != activeCategory
                    val alphaMul = if (dimmed) 0.22f else 1f

                    drawRoundRect(
                        color = catColor.copy(alpha = 0.19f * alphaMul),
                        topLeft = Offset(sx(pl.x), sy(pl.y)),
                        size = Size(sw(pl.w), sw(pl.h)),
                        cornerRadius = CornerRadius(sw(5f), sw(5f)),
                    )
                    drawRoundRect(
                        color = when {
                            isSel -> Color(0xFF3B82F6)
                            isFiltered -> Color.White
                            else -> catColor.copy(alpha = 0.6f * alphaMul)
                        },
                        topLeft = Offset(sx(pl.x), sy(pl.y)),
                        size = Size(sw(pl.w), sw(pl.h)),
                        cornerRadius = CornerRadius(sw(5f), sw(5f)),
                        style = Stroke(width = if (isSel) max(3f, sw(3.2f)) else max(1.2f, sw(1.2f))),
                    )

                    textPaint.color = android.graphics.Color.argb((240 * alphaMul).toInt(), 248, 250, 252)
                    textPaint.textSize = (if (pl.w < 38f) 9.5f else 11.5f) * effScale
                    drawContext.canvas.nativeCanvas.drawText(
                        pl.code,
                        sx(pl.cx),
                        sy(pl.cy) + textPaint.textSize * 0.35f,
                        textPaint,
                    )
                }

                // Линия маршрута активного сегмента
                if (activeStep != null && activeStep.floor == floor && activeStep.points.size >= 2) {
                    val path = Path().apply {
                        val first = activeStep.points.first()
                        moveTo(sx(first.x), sy(first.y))
                        for (i in 1 until activeStep.points.size) {
                            val pt = activeStep.points[i]
                            lineTo(sx(pt.x), sy(pt.y))
                        }
                    }

                    // Тёмная обводка
                    drawPath(
                        path = path,
                        color = Color(0xFF0B1120),
                        style = Stroke(width = max(8f, sw(9f)), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    // Яркая синяя пунктирная линия
                    drawPath(
                        path = path,
                        color = Color(0xFF3B82F6),
                        style = Stroke(
                            width = max(4.5f, sw(5f)),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(sw(10f), sw(6f))),
                        ),
                    )

                    // Начало сегмента (А или номер этажа)
                    val p0 = activeStep.points.first()
                    val r0 = max(12f, sw(12f))
                    drawCircle(
                        color = if (activeStep.isFirst) Color(0xFF2563EB) else Color(0xFF121316),
                        radius = r0,
                        center = Offset(sx(p0.x), sy(p0.y)),
                    )
                    drawCircle(
                        color = if (activeStep.isFirst) Color.White else Color(0xFF3B82F6),
                        radius = r0,
                        center = Offset(sx(p0.x), sy(p0.y)),
                        style = Stroke(width = max(2.5f, sw(2.5f))),
                    )
                    textPaint.color = android.graphics.Color.WHITE
                    textPaint.textSize = r0 * 0.95f
                    drawContext.canvas.nativeCanvas.drawText(
                        if (activeStep.isFirst) "А" else GkMapRepository.floorShort(activeStep.floor),
                        sx(p0.x),
                        sy(p0.y) + textPaint.textSize * 0.35f,
                        textPaint,
                    )

                    // Конец сегмента (Б или переход ↑/↓)
                    val pLast = activeStep.points.last()
                    if (activeStep.isLast) {
                        val r1 = max(13f, sw(13f))
                        drawCircle(Color(0xFF3B82F6), r1, Offset(sx(pLast.x), sy(pLast.y)))
                        drawCircle(Color.White, r1, Offset(sx(pLast.x), sy(pLast.y)), style = Stroke(max(2.5f, sw(2.5f))))
                        textPaint.textSize = r1 * 0.95f
                        drawContext.canvas.nativeCanvas.drawText(
                            "Б",
                            sx(pLast.x),
                            sy(pLast.y) + textPaint.textSize * 0.35f,
                            textPaint,
                        )
                    } else if (activeStep.targetFloor != null) {
                        val pw = max(46f, sw(48f))
                        val ph = max(24f, sw(26f))
                        drawRoundRect(
                            color = Color(0xFF2563EB),
                            topLeft = Offset(sx(pLast.x) - pw / 2f, sy(pLast.y) - ph / 2f),
                            size = Size(pw, ph),
                            cornerRadius = CornerRadius(ph / 2f, ph / 2f),
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(sx(pLast.x) - pw / 2f, sy(pLast.y) - ph / 2f),
                            size = Size(pw, ph),
                            cornerRadius = CornerRadius(ph / 2f, ph / 2f),
                            style = Stroke(max(2f, sw(2f))),
                        )
                        textPaint.textSize = ph * 0.52f
                        val arrow = if (activeStep.transitionUp) "↑" else "↓"
                        drawContext.canvas.nativeCanvas.drawText(
                            "$arrow ${GkMapRepository.floorShort(activeStep.targetFloor)}",
                            sx(pLast.x),
                            sy(pLast.y) + textPaint.textSize * 0.35f,
                            textPaint,
                        )
                    }
                }
            }

            // Плавающий поиск / панель маршрута сверху
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 10.dp, end = 62.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!routeMode) {
                    // Поиск
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xEB181A20),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            TextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    searchOpen = true
                                },
                                placeholder = { Text("Аудитория или место...", fontSize = 13.sp, color = Color(0xFF64748B)) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            if (searchQuery.isNotEmpty() || searchOpen) {
                                IconButton(
                                    onClick = { searchQuery = ""; searchOpen = false },
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Очистить", tint = Color(0xFFCBD5E1), modifier = Modifier.size(16.dp))
                                }
                            } else {
                                IconButton(
                                    onClick = { searchOpen = true },
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Популярные", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Выпадающий список поиска
                    if (searchOpen) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xF516181E),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 210.dp)
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                        ) {
                            LazyColumn {
                                items(searchResults) { pl ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectPlace(pl) }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(GkMapRepository.categoryColor(pl.category)),
                                        )
                                        Column(Modifier.weight(1f)) {
                                            Text(pl.name, fontSize = 13.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${pl.code} · ${GkMapRepository.floorLabel(pl.floor)}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Чипы категорий
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (cat in GkMapRepository.categories) {
                                val act = activeCategory == cat.id
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (act) Color.White else Color(0xE0181A20),
                                    modifier = Modifier
                                        .border(1.dp, if (act) Color.White else Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                                        .clickable { activeCategory = if (act) null else cat.id },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(cat.color))
                                        Text(
                                            cat.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (act) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (act) Color(0xFF111216) else Color(0xFFE2E8F0),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Панель маршрута А -> Б
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xF216181E),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    RouteSlotRow(
                                        badge = "А",
                                        badgeBg = Color(0xFF2563EB),
                                        badgeFg = Color.White,
                                        text = routeStart?.let { "${it.name} (${GkMapRepository.floorShort(it.floor)} эт.)" } ?: "Откуда...",
                                        active = pickingSlot == "start",
                                        onClick = { pickingSlot = if (pickingSlot == "start") null else "start"; slotQuery = "" },
                                    )
                                    RouteSlotRow(
                                        badge = "Б",
                                        badgeBg = Color.White,
                                        badgeFg = Color(0xFF111216),
                                        text = routeEnd?.let { "${it.name} (${GkMapRepository.floorShort(it.floor)} эт.)" } ?: "Куда...",
                                        active = pickingSlot == "end",
                                        onClick = { pickingSlot = if (pickingSlot == "end") null else "end"; slotQuery = "" },
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val tmp = routeStart
                                        routeStart = routeEnd
                                        routeEnd = tmp
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.08f)),
                                ) {
                                    Icon(Icons.Rounded.SwapVert, contentDescription = "Поменять местами", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }

                            if (pickingSlot != null) {
                                OutlinedTextField(
                                    value = slotQuery,
                                    onValueChange = { slotQuery = it },
                                    placeholder = { Text("Поиск или нажмите на плане...", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFF3B82F6),
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    ),
                                )
                                LazyColumn(Modifier.heightIn(max = 140.dp)) {
                                    items(searchResults) { pl ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectPlace(pl) }
                                                .padding(vertical = 7.dp, horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(Modifier.size(7.dp).clip(CircleShape).background(GkMapRepository.categoryColor(pl.category)))
                                            Text(
                                                "${pl.name} (${GkMapRepository.floorShort(pl.floor)} эт.)",
                                                fontSize = 12.5.sp,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            } else if (route != null && activeStep != null) {
                                Text(
                                    "${route.minutes} мин · ${route.meters} м · " +
                                        if (route.steps.size > 1) "с переходом по лестнице" else "в пределах этажа",
                                    fontSize = 12.sp,
                                    color = Color(0xFF93C5FD),
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0x243B82F6),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0x593B82F6), RoundedCornerShape(10.dp)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            activeStep.instruction,
                                            fontSize = 12.sp,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f),
                                            lineHeight = 16.sp,
                                        )
                                        if (route.steps.size > 1) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                IconButton(
                                                    onClick = {
                                                        if (stepIdx > 0) {
                                                            stepIdx -= 1
                                                            floor = route.steps[stepIdx].floor
                                                        }
                                                    },
                                                    enabled = stepIdx > 0,
                                                    modifier = Modifier.size(26.dp),
                                                ) {
                                                    Icon(Icons.Rounded.ChevronLeft, null, tint = Color.White)
                                                }
                                                Text("${stepIdx + 1}/${route.steps.size}", fontSize = 12.sp, color = Color.White)
                                                IconButton(
                                                    onClick = {
                                                        if (stepIdx < route.steps.lastIndex) {
                                                            stepIdx += 1
                                                            floor = route.steps[stepIdx].floor
                                                        }
                                                    },
                                                    enabled = stepIdx < route.steps.lastIndex,
                                                    modifier = Modifier.size(26.dp),
                                                ) {
                                                    Icon(Icons.Rounded.ChevronRight, null, tint = Color.White)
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

            // Переключатель этажей справа (2 и -1)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xEB181A20),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
            ) {
                Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (fl in GkMapRepository.availableFloors) {
                        val isCur = floor == fl
                        val count = if (activeCategory != null) {
                            GkMapRepository.allPlaces.count { it.floor == fl && it.category == activeCategory }
                        } else 0
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCur) Color.White else Color.Transparent)
                                .clickable {
                                    floor = fl
                                    if (routeMode && route != null) {
                                        val idx = route.steps.indexOfFirst { it.floor == fl }
                                        if (idx >= 0) stepIdx = idx
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                GkMapRepository.floorShort(fl),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCur) Color(0xFF111216) else Color(0xFFCBD5E1),
                            )
                            if (count > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF2563EB)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("$count", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Кнопки масштаба внизу справа
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xEB181A20),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 12.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
            ) {
                Column {
                    IconButton(onClick = { zoom = (zoom * 1.25f).coerceAtMost(3.2f) }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "Приблизить", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    IconButton(onClick = { zoom = (zoom * 0.8f).coerceAtLeast(0.75f) }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Отдалить", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    IconButton(onClick = { zoom = 1f; pan = Offset.Zero }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "По центру", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }
            }

            // Карточка выбранного помещения («Сведения»)
            val curSelected = selected
            if (curSelected != null && !routeMode) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xF516181E),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 12.dp, end = 60.dp)
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(curSelected.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    "${curSelected.code} · ${GkMapRepository.floorLabel(curSelected.floor)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8),
                                )
                            }
                            IconButton(onClick = { selected = null }, modifier = Modifier.size(26.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = Color(0xFFCBD5E1), modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(curSelected.description, fontSize = 12.5.sp, color = Color(0xFFCBD5E1), lineHeight = 17.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { startRouteTo(curSelected) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF111216)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Маршрут сюда", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = {
                                    routeStart = curSelected
                                    routeEnd = null
                                    routeMode = true
                                    pickingSlot = "end"
                                    selected = null
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            ) {
                                Text("Отсюда", fontSize = 13.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteSlotRow(
    badge: String,
    badgeBg: Color,
    badgeFg: Color,
    text: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) Color(0x263B82F6) else Color.White.copy(alpha = 0.06f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (active) Color(0xFF3B82F6) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeFg)
            }
            Text(text, fontSize = 12.5.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
