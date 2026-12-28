package dev.petrsu.widgets.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private data class CatPalette25D(
    val top: Color,
    val front: Color,
    val side: Color,
    val stroke: Color,
    val badge: Color,
)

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

private object GkMapRouter {
    private val palettes = mapOf(
        "room" to CatPalette25D(Color(0xFF242B3A), Color(0xFF181D28), Color(0xFF141822), Color(0x6B8AA8E2), Color(0xFF5B8DEF)),
        "lab" to CatPalette25D(Color(0xFF1D303D), Color(0xFF13212B), Color(0xFF0F1B24), Color(0x7538BDF8), Color(0xFF38BDF8)),
        "hall" to CatPalette25D(Color(0xFF352B1C), Color(0xFF241C12), Color(0xFF1D160E), Color(0x80F59E0B), Color(0xFFF59E0B)),
        "food" to CatPalette25D(Color(0xFF3C2519), Color(0xFF28180F), Color(0xFF20120B), Color(0x8AFB923C), Color(0xFFFB923C)),
        "admin" to CatPalette25D(Color(0xFF1B3027), Color(0xFF12211B), Color(0xFF0E1A15), Color(0x6B34D399), Color(0xFF34D399)),
        "wc" to CatPalette25D(Color(0xFF382030), Color(0xFF251420), Color(0xFF1E101A), Color(0x85F472B6), Color(0xFFF472B6)),
        "stairs" to CatPalette25D(Color(0xFF2B313E), Color(0xFF1C2029), Color(0xFF161922), Color(0x7A94A3B8), Color(0xFF94A3B8)),
        "exit" to CatPalette25D(Color(0xFF17342B), Color(0xFF0E231C), Color(0xFF0B1C16), Color(0x8C10B981), Color(0xFF10B981)),
    )

    val mainStairsPalette = CatPalette25D(Color(0xFF243656), Color(0xFF16243D), Color(0xFF111C30), Color(0xFF60A5FA), Color(0xFF60A5FA))

    fun paletteFor(cat: String): CatPalette25D = palettes[cat] ?: palettes.getValue("room")
    fun categoryColor(cat: String): Color = paletteFor(cat).badge

    fun detectBuildingId(raw: String?): String {
        val s = raw?.lowercase().orEmpty()
        return if ("анохин" in s || "ук-1" in s || "ук 1" in s || "ук1" in s || "корп. 1" in s) "uk1" else "gk"
    }

    fun cleanRoom(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw
            .replace(Regex("""\s*(ГК|УК-?1|УК\s*1|Анохина\s*,?\s*20|Ленина\s*,?\s*33)\s*""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""^(ауд\.?|каб\.?)\s*""", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    fun matches(p: GkPlace, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return false
        return p.code.lowercase().contains(q) ||
            p.name.lowercase().contains(q) ||
            p.description.lowercase().contains(q) ||
            p.aliases.any { it.lowercase().contains(q) }
    }

    fun findBestPlace(building: CampusBuilding, rawRoom: String?): GkPlace? {
        val q = cleanRoom(rawRoom).lowercase()
        if (q.isEmpty()) return null
        return building.places.firstOrNull { it.code.lowercase() == q }
            ?: building.places.firstOrNull { it.aliases.any { a -> a.lowercase() == q } }
            ?: building.places.firstOrNull { matches(it, q) }
    }

    fun buildRoute(
        building: CampusBuilding,
        start: GkPlace,
        end: GkPlace,
        preferMainStairs: Boolean = true,
    ): GkRouteResult? {
        val nodes = building.nodes
        val adj = mutableMapOf<String, MutableList<Pair<String, Float>>>()
        nodes.keys.forEach { adj[it] = mutableListOf() }
        for (e in building.edges) {
            val na = nodes[e.a] ?: continue
            val nb = nodes[e.b] ?: continue
            var w = e.customWeight ?: hypot((nb.x - na.x).toDouble(), (nb.y - na.y).toDouble()).toFloat()
            if (na.floor != nb.floor && preferMainStairs && building.id == "gk") {
                val isMain = "-n-stairs-s" in e.a || "-n-stairs-s" in e.b || "-n-stairs-m" in e.a || "-n-stairs-m" in e.b
                w = if (isMain) 55f else 460f
            }
            adj[e.a]?.add(e.b to w)
            adj[e.b]?.add(e.a to w)
        }

        val dist = mutableMapOf(start.doorNode to 0f)
        val prev = mutableMapOf<String, String>()
        val visited = mutableSetOf<String>()
        val queue = mutableListOf(start.doorNode to 0f)

        while (queue.isNotEmpty()) {
            queue.sortBy { it.second }
            val (cur, d) = queue.removeAt(0)
            if (!visited.add(cur)) continue
            if (cur == end.doorNode) break
            for ((to, w) in adj[cur].orEmpty()) {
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

        if (!dist.containsKey(end.doorNode)) return null
        val pathIds = mutableListOf<String>()
        var cur: String? = end.doorNode
        while (cur != null) {
            pathIds.add(0, cur)
            cur = prev[cur]
        }

        // Real geometric distance (independent of main-stair preference penalty)
        var realUnits = 0f
        for (i in 1 until pathIds.size) {
            val a = nodes[pathIds[i - 1]] ?: continue
            val b = nodes[pathIds[i]] ?: continue
            realUnits += if (a.floor != b.floor) 95f else hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
        }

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
                if (up) "Поднимитесь на $nextFloor этаж$hint"
                else "Спуститесь на $nextFloor этаж$hint"
            } else {
                "К точке Б (${end.name})"
            }

            GkRouteStep(idx, fl, pts, isFirst, isLast, nextFloor, up, instruction)
        }

        val meters = max(8, (realUnits * building.metersPerUnit).roundToInt())
        val minutes = max(1, ceil(meters / 65.0).toInt())
        return GkRouteResult(start, end, steps, meters, minutes)
    }
}

private fun DrawScope.drawExtrudedBox(
    sx: (Float) -> Float,
    sy: (Float) -> Float,
    sw: (Float) -> Float,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    dx: Float,
    dy: Float,
    topColor: Color,
    frontColor: Color,
    sideColor: Color,
    strokeColor: Color,
    strokeWidth: Float,
    dashed: Boolean = false,
) {
    val tx = x - dx
    val ty = y - dy
    if (dx != 0f || dy != 0f) {
        val front = Path().apply {
            moveTo(sx(tx), sy(ty + h))
            lineTo(sx(tx + w), sy(ty + h))
            lineTo(sx(x + w), sy(y + h))
            lineTo(sx(x), sy(y + h))
            close()
        }
        drawPath(front, frontColor)

        val side = Path().apply {
            moveTo(sx(tx + w), sy(ty))
            lineTo(sx(x + w), sy(y))
            lineTo(sx(x + w), sy(y + h))
            lineTo(sx(tx + w), sy(ty + h))
            close()
        }
        drawPath(side, sideColor)
    }

    val r = sw(1.5f)
    drawRoundRect(
        color = topColor,
        topLeft = Offset(sx(tx), sy(ty)),
        size = Size(sw(w), sw(h)),
        cornerRadius = CornerRadius(r, r),
    )
    drawRoundRect(
        color = strokeColor,
        topLeft = Offset(sx(tx), sy(ty)),
        size = Size(sw(w), sw(h)),
        cornerRadius = CornerRadius(r, r),
        style = Stroke(
            width = max(1f, sw(strokeWidth)),
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(sw(4.5f), sw(3.5f))) else null,
        ),
    )
    // Subtle top edge highlight
    drawLine(
        color = Color.White.copy(alpha = if (dashed) 0.08f else 0.16f),
        start = Offset(sx(tx + 1.5f), sy(ty + 0.8f)),
        end = Offset(sx(tx + w - 1.5f), sy(ty + 0.8f)),
        strokeWidth = max(0.8f, sw(0.8f)),
    )
}

@Composable
fun GkMapScreen(
    p: AppPalette,
    onOpenDrawer: () -> Unit,
    onOpenIais: () -> Unit,
    initialFromRoom: String? = null,
    initialToRoom: String? = null,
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
                Text("Карта корпусов", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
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
                        "В целях безопасности интерактивные поэтажные планы корпусов ПетрГУ и построение маршрутов открываются только после входа в ИАИС.",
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

    val scope = rememberCoroutineScope()
    var buildingId by remember(initialToRoom, initialFromRoom) {
        mutableStateOf(GkMapRouter.detectBuildingId(initialToRoom ?: initialFromRoom))
    }
    var buildingMenuOpen by remember { mutableStateOf(false) }
    val building = remember(buildingId) { GkMapData.buildingById(buildingId) }

    var floor by remember(buildingId) { mutableIntStateOf(1) }
    var selected by remember(buildingId) { mutableStateOf<GkPlace?>(null) }
    var activeCategory by remember(buildingId) { mutableStateOf<String?>(null) }
    var sheetCollapsed by remember { mutableStateOf(false) }
    var preferMainStairs by remember { mutableStateOf(true) }

    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var routeMode by remember { mutableStateOf(false) }
    var routeStart by remember { mutableStateOf<GkPlace?>(null) }
    var routeEnd by remember { mutableStateOf<GkPlace?>(null) }
    var pickingSlot by remember { mutableStateOf<String?>(null) }
    var slotQuery by remember { mutableStateOf("") }
    var stepIdx by remember { mutableIntStateOf(0) }

    val zoomAnim = remember(buildingId) { Animatable(1.15f) }
    val panXAnim = remember(buildingId) { Animatable(0f) }
    val panYAnim = remember(buildingId) { Animatable(0f) }
    val routeDrawAnim = remember { Animatable(1f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    fun animateCameraToPoints(pts: List<Offset>) {
        if (pts.isEmpty() || canvasSize.width == 0 || canvasSize.height == 0) return
        val minX = pts.minOf { it.x }
        val maxX = pts.maxOf { it.x }
        val minY = pts.minOf { it.y }
        val maxY = pts.maxOf { it.y }
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        val baseScale = min(canvasSize.width / GkMapData.WORLD_W, canvasSize.height / GkMapData.WORLD_H)
        val spanW = max(240f, (maxX - minX) + 180f)
        val spanH = max(240f, (maxY - minY) + 180f)
        val targetZoom = min(canvasSize.width / (spanW * baseScale), canvasSize.height / (spanH * baseScale))
            .coerceIn(0.9f, 2.5f)
        val effScale = baseScale * targetZoom
        val targetPanX = (GkMapData.WORLD_W / 2f - cx) * effScale
        val targetPanY = (GkMapData.WORLD_H / 2f - cy) * effScale
        scope.launch {
            launch { zoomAnim.animateTo(targetZoom, tween(340, easing = FastOutSlowInEasing)) }
            launch { panXAnim.animateTo(targetPanX, tween(340, easing = FastOutSlowInEasing)) }
            launch { panYAnim.animateTo(targetPanY, tween(340, easing = FastOutSlowInEasing)) }
        }
    }

    fun triggerRouteDrawAnimation() {
        scope.launch {
            routeDrawAnim.snapTo(0f)
            routeDrawAnim.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
    }

    // Автоматический маршрут до пары с экрана «Сегодня»
    LaunchedEffect(initialFromRoom, initialToRoom, buildingId) {
        if (!initialToRoom.isNullOrBlank()) {
            val endPlace = GkMapRouter.findBestPlace(building, initialToRoom)
            if (endPlace != null) {
                val fromSameBldg = !initialFromRoom.isNullOrBlank() &&
                    GkMapRouter.detectBuildingId(initialFromRoom) == building.id
                val startPlace = (if (fromSameBldg) GkMapRouter.findBestPlace(building, initialFromRoom) else null)
                    ?.takeIf { it.id != endPlace.id }
                    ?: building.places.firstOrNull { it.id == building.defaultStartId }
                    ?: building.places.firstOrNull { it.id != endPlace.id }
                routeStart = startPlace
                routeEnd = endPlace
                routeMode = true
                selected = null
                searchOpen = false
                pickingSlot = null
                sheetCollapsed = false
                if (startPlace != null) floor = startPlace.floor
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "routeFlow")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -32f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart),
        label = "dashPhase",
    )

    val route = remember(building, routeMode, routeStart, routeEnd, preferMainStairs) {
        if (routeMode && routeStart != null && routeEnd != null) {
            GkMapRouter.buildRoute(building, routeStart!!, routeEnd!!, preferMainStairs)
        } else null
    }

    LaunchedEffect(route) {
        stepIdx = 0
        route?.steps?.firstOrNull()?.let { st ->
            floor = st.floor
            triggerRouteDrawAnimation()
            animateCameraToPoints(st.points)
        }
    }

    val activeStep = route?.steps?.getOrNull(stepIdx)
    val floorPlaces = remember(building, floor) {
        building.places.filter { it.floor == floor }.sortedWith(compareBy<GkPlace> { it.y + it.h }.thenBy { it.x })
    }

    val searchResults = remember(building, searchQuery, slotQuery, pickingSlot) {
        val q = if (pickingSlot != null) slotQuery else searchQuery
        if (q.isBlank()) building.places.filter { it.popular }.take(8)
        else building.places.filter { GkMapRouter.matches(it, q) }.take(10)
    }

    fun goStep(nextIdx: Int) {
        val r = route ?: return
        if (nextIdx !in r.steps.indices) return
        stepIdx = nextIdx
        val st = r.steps[nextIdx]
        floor = st.floor
        triggerRouteDrawAnimation()
        animateCameraToPoints(st.points)
    }

    fun selectPlace(place: GkPlace) {
        if (routeMode && pickingSlot != null) {
            if (pickingSlot == "start") routeStart = place else routeEnd = place
            pickingSlot = null
            slotQuery = ""
            floor = place.floor
            sheetCollapsed = false
            return
        }
        floor = place.floor
        selected = place
        searchOpen = false
        searchQuery = ""
        sheetCollapsed = false
        animateCameraToPoints(listOf(Offset(place.x, place.y), Offset(place.x + place.w, place.y + place.h)))
    }

    fun startRouteTo(target: GkPlace) {
        val defStart = building.places.firstOrNull { it.id == building.defaultStartId } ?: building.places.first()
        routeStart = if (defStart.id == target.id) building.places.first { it.id != target.id } else defStart
        routeEnd = target
        routeMode = true
        selected = null
        searchOpen = false
        pickingSlot = null
        sheetCollapsed = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1116)),
    ) {
        // Компактная верхняя шапка с выпадающим выбором корпуса
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF161921))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onOpenDrawer, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Назад", tint = Color.White)
            }

            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { buildingMenuOpen = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Column(Modifier.weight(1f, fill = false)) {
                        Text(building.name, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("$floor этаж · ${building.address}", fontSize = 11.sp, color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Выбрать корпус", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                }

                DropdownMenu(
                    expanded = buildingMenuOpen,
                    onDismissRequest = { buildingMenuOpen = false },
                    modifier = Modifier.background(Color(0xFF1A1D25)),
                ) {
                    for (b in GkMapData.buildings) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(b.name, color = if (b.id == building.id) Color(0xFF60A5FA) else Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("${b.address} · ${b.availableFloors.size} эт.", color = Color(0xFF94A3B8), fontSize = 11.5.sp)
                                }
                            },
                            onClick = {
                                buildingMenuOpen = false
                                if (b.id != buildingId) {
                                    buildingId = b.id
                                    routeMode = false
                                    routeStart = null
                                    routeEnd = null
                                    searchOpen = false
                                    searchQuery = ""
                                }
                            },
                        )
                    }
                }
            }
        }

        // Основная 2.5D область карты (верх полностью свободен!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF0F1116)),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(buildingId) {
                        detectTransformGestures { _, panChange, zoomChange, _ ->
                            scope.launch {
                                zoomAnim.snapTo((zoomAnim.value * zoomChange).coerceIn(0.75f, 3.8f))
                                panXAnim.snapTo(panXAnim.value + panChange.x)
                                panYAnim.snapTo(panYAnim.value + panChange.y)
                            }
                        }
                    }
                    .pointerInput(buildingId, floor, canvasSize, routeMode, pickingSlot) {
                        detectTapGestures { tap ->
                            if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                            val baseScale = min(canvasSize.width / GkMapData.WORLD_W, canvasSize.height / GkMapData.WORLD_H)
                            val effScale = baseScale * zoomAnim.value
                            val ox = (canvasSize.width - GkMapData.WORLD_W * effScale) / 2f + panXAnim.value
                            val oy = (canvasSize.height - GkMapData.WORLD_H * effScale) / 2f + panYAnim.value
                            val wx = (tap.x - ox) / effScale
                            val wy = (tap.y - oy) / effScale

                            val hit = building.places
                                .filter { it.floor == floor }
                                .firstOrNull { wx in (it.x - 5f)..(it.x + it.w) && wy in (it.y - 10f)..(it.y + it.h) }
                            if (hit != null) {
                                selectPlace(hit)
                            } else {
                                selected = null
                                searchOpen = false
                            }
                        }
                    },
            ) {
                val baseScale = min(size.width / GkMapData.WORLD_W, size.height / GkMapData.WORLD_H)
                val effScale = baseScale * zoomAnim.value
                val ox = (size.width - GkMapData.WORLD_W * effScale) / 2f + panXAnim.value
                val oy = (size.height - GkMapData.WORLD_H * effScale) / 2f + panYAnim.value

                fun sx(x: Float) = ox + x * effScale
                fun sy(y: Float) = oy + y * effScale
                fun sw(w: Float) = w * effScale

                // 1. Тень и 2.5D-цоколь этажа
                for (fp in building.footprintsByFloor[floor].orEmpty()) {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.42f),
                        topLeft = Offset(sx(fp.x + 8f), sy(fp.y + 14f)),
                        size = Size(sw(fp.w), sw(fp.h)),
                        cornerRadius = CornerRadius(sw(3f), sw(3f)),
                    )
                    drawExtrudedBox(
                        ::sx, ::sy, ::sw, fp.x, fp.y, fp.w, fp.h,
                        dx = -5f, dy = -10f,
                        topColor = Color(0xFF181C24), frontColor = Color(0xFF0E1118), sideColor = Color(0xFF0B0D13),
                        strokeColor = Color.White.copy(alpha = 0.18f), strokeWidth = 1.4f,
                    )
                    drawRoundRect(
                        color = Color(0xFF181C24),
                        topLeft = Offset(sx(fp.x), sy(fp.y)),
                        size = Size(sw(fp.w), sw(fp.h)),
                        cornerRadius = CornerRadius(sw(2f), sw(2f)),
                    )
                }

                // 2. Коридоры
                for (cor in building.corridorsByFloor[floor].orEmpty()) {
                    drawRoundRect(
                        color = Color(0xFF232834),
                        topLeft = Offset(sx(cor.x), sy(cor.y)),
                        size = Size(sw(cor.w), sw(cor.h)),
                        cornerRadius = CornerRadius(sw(1.5f), sw(1.5f)),
                    )
                }

                // 3. Заблокированный правый коридор на 1 этаже ГК
                if (building.id == "gk" && floor == 1) {
                    drawRoundRect(
                        color = Color(0xFF13161D),
                        topLeft = Offset(sx(668f), sy(468f)),
                        size = Size(sw(292f), sw(130f)),
                        cornerRadius = CornerRadius(sw(2f), sw(2f)),
                    )
                    drawRoundRect(
                        color = Color(0x47EF4444),
                        topLeft = Offset(sx(668f), sy(468f)),
                        size = Size(sw(292f), sw(130f)),
                        cornerRadius = CornerRadius(sw(2f), sw(2f)),
                        style = Stroke(max(1f, sw(1.2f)), pathEffect = PathEffect.dashPathEffect(floatArrayOf(sw(5f), sw(4f)))),
                    )
                    drawRoundRect(
                        color = Color(0x28EF4444),
                        topLeft = Offset(sx(668f), sy(518f)),
                        size = Size(sw(292f), sw(26f)),
                        cornerRadius = CornerRadius(sw(1.5f), sw(1.5f)),
                    )
                    drawLine(Color(0xFFEF4444), Offset(sx(670f), sy(516f)), Offset(sx(670f), sy(546f)), max(2.5f, sw(3f)))
                    val blkPaint = Paint().apply {
                        isAntiAlias = true
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        color = android.graphics.Color.rgb(252, 165, 165)
                        textSize = 9.5f * effScale
                    }
                    drawContext.canvas.nativeCanvas.drawText("Проход закрыт · через 2 эт.", sx(814f), sy(534f), blkPaint)
                }

                // 4. Подписи крыльев
                val wingPaint = Paint().apply {
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    color = android.graphics.Color.argb(180, 148, 163, 184)
                    textSize = 10.5f * effScale
                }
                for (wl in building.wingLabelsByFloor[floor].orEmpty()) {
                    drawContext.canvas.nativeCanvas.drawText(wl.text, sx(wl.x), sy(wl.y), wingPaint)
                }

                val textPaint = Paint().apply {
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }

                // 5. Объёмные 2.5D-помещения с интерьерами
                for (pl in floorPlaces) {
                    val isMainStairs = "central-stairs" in pl.id || "n-stairs-s" in pl.id
                    val pal = if (isMainStairs) GkMapRouter.mainStairsPalette else GkMapRouter.paletteFor(pl.category)
                    val isSel = selected?.id == pl.id || (routeMode && (routeStart?.id == pl.id || routeEnd?.id == pl.id))
                    val isFiltered = activeCategory != null && pl.category == activeCategory
                    val dimmed = activeCategory != null && pl.category != activeCategory
                    val baseAlpha = if (pl.mezzanine) 0.72f else 1f
                    val alphaMul = if (dimmed) baseAlpha * 0.18f else baseAlpha

                    val dx = if (pl.mezzanine) 2.2f else if (isSel || isMainStairs) 5f else 3.5f
                    val dy = if (pl.mezzanine) 4f else if (isSel || isMainStairs) 9f else 6.5f
                    val tx = pl.x - dx
                    val ty = pl.y - dy

                    drawExtrudedBox(
                        ::sx, ::sy, ::sw, pl.x, pl.y, pl.w, pl.h,
                        dx = dx, dy = dy,
                        topColor = pal.top.copy(alpha = alphaMul),
                        frontColor = pal.front.copy(alpha = alphaMul),
                        sideColor = pal.side.copy(alpha = alphaMul),
                        strokeColor = when {
                            isSel -> Color(0xFF93C5FD)
                            isMainStairs -> Color(0xFF60A5FA)
                            isFiltered -> Color.White
                            else -> pal.stroke.copy(alpha = pal.stroke.alpha * alphaMul)
                        },
                        strokeWidth = if (isSel) 2.2f else if (isMainStairs || isFiltered) 1.8f else 1.0f,
                        dashed = pl.mezzanine && !isSel,
                    )

                    val cx = tx + pl.w / 2f
                    val cy = ty + pl.h / 2f

                    when {
                        pl.category == "stairs" -> {
                            val horiz = !isMainStairs && (pl.w >= pl.h)
                            val treadColor = if (isMainStairs) Color(0x7A93C5FD) else Color(0x57E2E8F0)
                            val arrowColor = if (isMainStairs) Color(0xFF93C5FD) else Color(0xB8FFFFFF)
                            if (horiz) {
                                val n = max(5, min(10, floor((pl.w - 8f) / 5.5f).toInt()))
                                val step = (pl.w - 8f) / n
                                for (i in 1 until n) {
                                    val lx = tx + 4f + i * step
                                    drawLine(treadColor, Offset(sx(lx), sy(ty + 4f)), Offset(sx(lx), sy(ty + pl.h - 4f)), max(1f, sw(1.2f)))
                                }
                                drawLine(arrowColor, Offset(sx(tx + 6f), sy(cy)), Offset(sx(tx + pl.w - 8f), sy(cy)), max(1.2f, sw(1.4f)))
                            } else {
                                val n = max(5, min(10, floor((pl.h - 8f) / 5.5f).toInt()))
                                val step = (pl.h - 8f) / n
                                for (i in 1 until n) {
                                    val ly = ty + 4f + i * step
                                    drawLine(treadColor, Offset(sx(tx + 4f), sy(ly)), Offset(sx(tx + pl.w - 4f), sy(ly)), max(1f, sw(if (isMainStairs) 1.5f else 1.2f)))
                                }
                                drawLine(arrowColor, Offset(sx(cx), sy(ty + pl.h - 6f)), Offset(sx(cx), sy(ty + 8f)), max(1.4f, sw(if (isMainStairs) 2f else 1.4f)))
                                if (isMainStairs) {
                                    textPaint.color = android.graphics.Color.argb((235 * alphaMul).toInt(), 219, 234, 254)
                                    textPaint.textSize = 7.5f * effScale
                                    drawContext.canvas.nativeCanvas.drawText("ГЛАВНАЯ ЛЕСТНИЦА", sx(cx), sy(ty + pl.h - 2.5f), textPaint)
                                }
                            }
                        }
                        pl.id == "gk-3-gym" -> {
                            drawRoundRect(Color(0x855E4326), Offset(sx(tx + 2f), sy(ty + 2f)), Size(sw(pl.w - 4f), sw(pl.h - 4f)), CornerRadius(sw(1f), sw(1f)))
                            val pad = 8f
                            drawRect(Color(0x85FFF5E1), Offset(sx(tx + pad), sy(ty + pad)), Size(sw(pl.w - pad * 2), sw(pl.h - pad * 2)), style = Stroke(max(1f, sw(1.2f))))
                            drawLine(Color(0x85FFF5E1), Offset(sx(tx + pad), sy(cy)), Offset(sx(tx + pl.w - pad), sy(cy)), max(1f, sw(1.1f)))
                            drawCircle(Color(0x8CFFF5E1), sw(14f), Offset(sx(cx), sy(cy)), style = Stroke(max(1f, sw(1.2f))))
                            textPaint.color = android.graphics.Color.argb((245 * alphaMul).toInt(), 255, 247, 230)
                            textPaint.textSize = 10f * effScale
                            drawContext.canvas.nativeCanvas.drawText("СПОРТЗАЛ", sx(cx), sy(cy) + textPaint.textSize * 0.35f, textPaint)
                        }
                        pl.id == "gk-2-act-hall" -> {
                            var ry = ty + 14f
                            while (ry < ty + pl.h - 36f) {
                                drawLine(Color(0x4DFBBF24), Offset(sx(tx + 12f), sy(ry)), Offset(sx(tx + pl.w - 12f), sy(ry)), max(1.4f, sw(2f)))
                                ry += 11f
                            }
                            textPaint.color = android.graphics.Color.argb((240 * alphaMul).toInt(), 254, 243, 199)
                            textPaint.textSize = 10f * effScale
                            drawContext.canvas.nativeCanvas.drawText("АКТОВЫЙ ЗАЛ", sx(cx), sy(cy) + textPaint.textSize * 0.35f, textPaint)
                        }
                        pl.id == "gk-1-reading-hall" -> {
                            var t2 = ty + 16f
                            while (t2 < ty + pl.h - 20f) {
                                drawRect(Color(0x33FBBF24), Offset(sx(tx + 14f), sy(t2)), Size(sw(36f), sw(9f)))
                                drawRect(Color(0x33FBBF24), Offset(sx(tx + pl.w - 50f), sy(t2)), Size(sw(36f), sw(9f)))
                                t2 += 20f
                            }
                            textPaint.color = android.graphics.Color.argb((240 * alphaMul).toInt(), 254, 243, 199)
                            textPaint.textSize = 9.5f * effScale
                            drawContext.canvas.nativeCanvas.drawText("ЧИТАЛЬНЫЙ ЗАЛ", sx(cx), sy(cy) + textPaint.textSize * 0.35f, textPaint)
                        }
                        else -> {
                            textPaint.color = android.graphics.Color.argb((242 * alphaMul).toInt(), 241, 245, 249)
                            textPaint.textSize = (if (pl.w < 44f || pl.h < 28f) 8.5f else 10.5f) * effScale
                            drawContext.canvas.nativeCanvas.drawText(pl.code, sx(cx), sy(cy) + textPaint.textSize * 0.35f, textPaint)
                        }
                    }
                }

                // 6. Рамка полуэтажа для северного крыла ГК
                if (building.id == "gk") {
                    val hz = when (floor) {
                        1 -> Triple(GkRect(557f, 136f, 130f, 288f), "1.5 ЭТ. · МЕЖДУ ЭТАЖАМИ", 136f)
                        2 -> Triple(GkRect(557f, 68f, 130f, 358f), "2.5 ЭТ. · МЕЖДУ ЭТАЖАМИ", 68f)
                        3 -> Triple(GkRect(557f, 32f, 130f, 394f), "3.5 ЭТ. · МЕЖДУ ЭТАЖАМИ", 32f)
                        4 -> Triple(GkRect(557f, 30f, 130f, 400f), "4.5 ЭТ. · МЕЖДУ ЭТАЖАМИ", 30f)
                        5 -> Triple(GkRect(557f, 32f, 130f, 234f), "ПРИСТРОЙКА · 5 ЭТ.", 32f)
                        else -> null
                    }
                    if (hz != null) {
                        val (r, lbl, topY) = hz
                        drawRoundRect(
                            color = Color(0x70F59E0B),
                            topLeft = Offset(sx(r.x), sy(r.y)),
                            size = Size(sw(r.w), sw(r.h)),
                            cornerRadius = CornerRadius(sw(3f), sw(3f)),
                            style = Stroke(max(1f, sw(1.2f)), pathEffect = PathEffect.dashPathEffect(floatArrayOf(sw(5f), sw(4f)))),
                        )
                        drawRoundRect(
                            color = Color(0x2BF59E0B),
                            topLeft = Offset(sx(r.x), sy(topY - 16f)),
                            size = Size(sw(r.w), sw(15f)),
                            cornerRadius = CornerRadius(sw(3f), sw(3f)),
                        )
                        val mezPaint = Paint().apply {
                            isAntiAlias = true
                            textAlign = Paint.Align.CENTER
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                            color = android.graphics.Color.rgb(252, 211, 77)
                            textSize = 8.5f * effScale
                        }
                        drawContext.canvas.nativeCanvas.drawText(lbl, sx(r.x + r.w / 2f), sy(topY - 5.5f), mezPaint)
                    }
                }

                // 7. Анимированная линия маршрута активного сегмента (с плавной прорисовкой по шагу!)
                if (activeStep != null && activeStep.floor == floor && activeStep.points.size >= 2) {
                    val drawFrac = routeDrawAnim.value.coerceIn(0.02f, 1f)
                    val segLengths = FloatArray(activeStep.points.size - 1) { i ->
                        val a = activeStep.points[i]
                        val b = activeStep.points[i + 1]
                        hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
                    }
                    val totalLen = segLengths.sum().coerceAtLeast(1f)
                    var remaining = totalLen * drawFrac
                    val path = Path().apply {
                        val f0 = activeStep.points.first()
                        moveTo(sx(f0.x - 2f), sy(f0.y - 4f))
                        for (i in segLengths.indices) {
                            val a = activeStep.points[i]
                            val b = activeStep.points[i + 1]
                            val len = segLengths[i]
                            if (remaining >= len) {
                                lineTo(sx(b.x - 2f), sy(b.y - 4f))
                                remaining -= len
                            } else {
                                val t = (remaining / len.coerceAtLeast(0.001f)).coerceIn(0f, 1f)
                                lineTo(sx(a.x + (b.x - a.x) * t - 2f), sy(a.y + (b.y - a.y) * t - 4f))
                                break
                            }
                        }
                    }

                    drawPath(path, Color(0x423B82F6), style = Stroke(max(12f, sw(13f)), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(path, Color(0xFF0A101D), style = Stroke(max(7.5f, sw(8f)), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(
                        path,
                        Color(0xFF60A5FA),
                        style = Stroke(
                            width = max(4f, sw(4.2f)),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(sw(9f), sw(6f)), phase = sw(dashPhase)),
                        ),
                    )

                    val p0 = activeStep.points.first()
                    val r0 = max(12f, sw(12.5f))
                    drawCircle(if (activeStep.isFirst) Color(0xFF2563EB) else Color(0xFF101218), r0, Offset(sx(p0.x - 2f), sy(p0.y - 4f)))
                    drawCircle(if (activeStep.isFirst) Color.White else Color(0xFF60A5FA), r0, Offset(sx(p0.x - 2f), sy(p0.y - 4f)), style = Stroke(max(2.3f, sw(2.4f))))
                    textPaint.color = android.graphics.Color.WHITE
                    textPaint.textSize = r0 * 0.92f
                    drawContext.canvas.nativeCanvas.drawText(if (activeStep.isFirst) "А" else "${activeStep.floor}", sx(p0.x - 2f), sy(p0.y - 4f) + textPaint.textSize * 0.35f, textPaint)

                    if (drawFrac > 0.7f) {
                        val pLast = activeStep.points.last()
                        if (activeStep.isLast) {
                            val r1 = max(12.5f, sw(13f))
                            drawCircle(Color(0xFFF1F4F9), r1, Offset(sx(pLast.x - 2f), sy(pLast.y - 4f)))
                            drawCircle(Color(0xFF2563EB), r1, Offset(sx(pLast.x - 2f), sy(pLast.y - 4f)), style = Stroke(max(2.4f, sw(2.4f))))
                            textPaint.color = android.graphics.Color.rgb(15, 17, 22)
                            textPaint.textSize = r1 * 0.92f
                            drawContext.canvas.nativeCanvas.drawText("Б", sx(pLast.x - 2f), sy(pLast.y - 4f) + textPaint.textSize * 0.35f, textPaint)
                        } else if (activeStep.targetFloor != null) {
                            val pw = max(48f, sw(50f))
                            val ph = max(24f, sw(26f))
                            drawRoundRect(Color(0xFF2563EB), Offset(sx(pLast.x - 2f) - pw / 2f, sy(pLast.y - 4f) - ph / 2f), Size(pw, ph), CornerRadius(ph / 2f, ph / 2f))
                            drawRoundRect(Color.White, Offset(sx(pLast.x - 2f) - pw / 2f, sy(pLast.y - 4f) - ph / 2f), Size(pw, ph), CornerRadius(ph / 2f, ph / 2f), style = Stroke(max(2f, sw(2f))))
                            textPaint.color = android.graphics.Color.WHITE
                            textPaint.textSize = ph * 0.52f
                            val arrow = if (activeStep.transitionUp) "↑" else "↓"
                            drawContext.canvas.nativeCanvas.drawText("$arrow ${activeStep.targetFloor}", sx(pLast.x - 2f), sy(pLast.y - 4f) + textPaint.textSize * 0.35f, textPaint)
                        }
                    }
                }
            }

            // Правая компактная рейка: этажи + зум (строго 40dp шириной!)
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xEB161921),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.11f)),
                ) {
                    Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (fl in building.availableFloors) {
                            val isCur = floor == fl
                            val count = if (activeCategory != null) building.places.count { it.floor == fl && it.category == activeCategory } else 0
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCur) Color(0xFFF1F4F9) else Color.Transparent)
                                    .clickable {
                                        floor = fl
                                        if (routeMode && route != null) {
                                            val idx = route.steps.indexOfFirst { it.floor == fl }
                                            if (idx >= 0) goStep(idx)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("$fl", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isCur) Color(0xFF0F1116) else Color(0xFFCBD5E1))
                                if (count > 0) {
                                    Box(
                                        modifier = Modifier.align(Alignment.TopEnd).size(15.dp).clip(CircleShape).background(Color(0xFF2563EB)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("$count", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xEB161921),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.11f)),
                ) {
                    Column(Modifier.width(42.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { scope.launch { zoomAnim.animateTo((zoomAnim.value * 1.28f).coerceAtMost(3.8f), tween(180)) } }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = "Приблизить", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        HorizontalDivider(modifier = Modifier.width(22.dp), color = Color.White.copy(alpha = 0.09f))
                        IconButton(onClick = { scope.launch { zoomAnim.animateTo((zoomAnim.value * 0.78f).coerceAtLeast(0.75f), tween(180)) } }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Отдалить", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        HorizontalDivider(modifier = Modifier.width(22.dp), color = Color.White.copy(alpha = 0.09f))
                        IconButton(
                            onClick = {
                                scope.launch {
                                    launch { zoomAnim.animateTo(1.05f, tween(240, easing = FastOutSlowInEasing)) }
                                    launch { panXAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing)) }
                                    launch { panYAnim.animateTo(0f, tween(240, easing = FastOutSlowInEasing)) }
                                }
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(Icons.Rounded.CropFree, contentDescription = "Показать весь корпус", tint = Color.White, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        // НИЖНЯЯ ПАНЕЛЬ (Яндекс.Карты Bottom Sheet) — карта сверху всегда открыта!
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            color = Color(0xFF161921),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Ручка свернуть / развернуть
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { sheetCollapsed = !sheetCollapsed }
                        .padding(vertical = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                    )
                    Text(
                        if (sheetCollapsed) "Развернуть" else "Свернуть",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.align(Alignment.CenterEnd),
                    )
                }

                if (sheetCollapsed) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${building.name} · $floor этаж", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Button(
                            onClick = { sheetCollapsed = false },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        ) { Text("Открыть", fontSize = 12.sp) }
                    }
                } else if (routeMode) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            if (route != null) "Маршрут · ~${route.minutes} мин · ${route.meters} м" else "Маршрут · ${building.name}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        IconButton(onClick = { routeMode = false; pickingSlot = null }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Закрыть маршрут", tint = Color(0xFFCBD5E1), modifier = Modifier.size(16.dp))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            RouteSlotRow(
                                badge = "А", badgeBg = Color(0xFF2563EB), badgeFg = Color.White,
                                text = routeStart?.let { "${it.name} (${it.floor} эт.)" } ?: "Откуда...",
                                active = pickingSlot == "start",
                                onClick = { pickingSlot = if (pickingSlot == "start") null else "start"; slotQuery = "" },
                            )
                            RouteSlotRow(
                                badge = "Б", badgeBg = Color(0xFFF1F4F9), badgeFg = Color(0xFF0F1116),
                                text = routeEnd?.let { "${it.name} (${it.floor} эт.)" } ?: "Куда...",
                                active = pickingSlot == "end",
                                onClick = { pickingSlot = if (pickingSlot == "end") null else "end"; slotQuery = "" },
                            )
                        }
                        IconButton(
                            onClick = { val tmp = routeStart; routeStart = routeEnd; routeEnd = tmp },
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = 0.08f)),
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
                        LazyColumn(Modifier.heightIn(max = 135.dp)) {
                            items(searchResults) { pl ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { selectPlace(pl) }.padding(vertical = 7.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(GkMapRouter.categoryColor(pl.category)))
                                    Text("${pl.name} (${pl.floor} эт.)", fontSize = 12.5.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    } else if (route != null && activeStep != null) {
                        if (building.id == "gk") {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                RoutePrefChip("Через главную", preferMainStairs, Modifier.weight(1f)) { preferMainStairs = true }
                                RoutePrefChip("Быстрее (доп.)", !preferMainStairs, Modifier.weight(1f)) { preferMainStairs = false }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0x223B82F6),
                            border = BorderStroke(1.dp, Color(0x573B82F6)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(activeStep.instruction, fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f), lineHeight = 16.sp)
                                if (route.steps.size > 1) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(onClick = { goStep(stepIdx - 1) }, enabled = stepIdx > 0, modifier = Modifier.size(26.dp)) {
                                            Icon(Icons.Rounded.ChevronLeft, null, tint = Color.White)
                                        }
                                        Text("${stepIdx + 1}/${route.steps.size}", fontSize = 12.sp, color = Color.White)
                                        IconButton(onClick = { goStep(stepIdx + 1) }, enabled = stepIdx < route.steps.lastIndex, modifier = Modifier.size(26.dp)) {
                                            Icon(Icons.Rounded.ChevronRight, null, tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (selected != null) {
                    val sel = selected!!
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(sel.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                "${sel.code} · " + if (sel.mezzanine) "между ${sel.floor} и ${sel.floor + 1} эт. (${sel.floor}.5)" else "${sel.floor} этаж",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8),
                            )
                        }
                        IconButton(onClick = { selected = null }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = Color(0xFFCBD5E1), modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(sel.description, fontSize = 12.5.sp, color = Color(0xFFCBD5E1), lineHeight = 17.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { startRouteTo(sel) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F4F9), contentColor = Color(0xFF0F1116)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("Маршрут сюда", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                        OutlinedButton(
                            onClick = { routeStart = sel; routeEnd = null; routeMode = true; pickingSlot = "end"; selected = null },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        ) { Text("Отсюда", fontSize = 13.sp, color = Color.White) }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.11f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                TextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it; searchOpen = true },
                                    placeholder = { Text("Аудитория, спортзал, WC...", fontSize = 12.5.sp, color = Color(0xFF64748B)) },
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
                                    IconButton(onClick = { searchQuery = ""; searchOpen = false }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Очистить", tint = Color(0xFFCBD5E1), modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = {
                                routeMode = true
                                routeStart = building.places.firstOrNull { it.id == building.defaultStartId } ?: building.places.first()
                                routeEnd = building.places.firstOrNull { it.id == building.defaultEndId } ?: building.places.last()
                                selected = null
                                searchOpen = false
                            },
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        ) { Text("Маршрут", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) }
                    }

                    if (searchOpen) {
                        LazyColumn(Modifier.heightIn(max = 160.dp)) {
                            items(searchResults) { pl ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { selectPlace(pl) }.padding(horizontal = 6.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                ) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(GkMapRouter.categoryColor(pl.category)))
                                    Column(Modifier.weight(1f)) {
                                        Text(pl.name, fontSize = 13.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${pl.code} · ${pl.floor} этаж", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                    }
                                }
                            }
                        }
                    } else {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (cat in GkMapData.categories) {
                                val act = activeCategory == cat.id
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (act) Color(0xFFF1F4F9) else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, if (act) Color.White else Color.White.copy(alpha = 0.11f)),
                                    modifier = Modifier.clickable { activeCategory = if (act) null else cat.id },
                                ) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(cat.color))
                                        Text(cat.label, fontSize = 12.sp, fontWeight = if (act) FontWeight.SemiBold else FontWeight.Normal, color = if (act) Color(0xFF0F1116) else Color(0xFFE2E8F0))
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
private fun RoutePrefChip(label: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (active) Color(0x2E3B82F6) else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(1.dp, if (active) Color(0x8C60A5FA) else Color.White.copy(alpha = 0.10f)),
        modifier = modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick),
    ) {
        Box(Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color(0xFFDBEAFE) else Color(0xFF94A3B8))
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
        shape = RoundedCornerShape(9.dp),
        color = if (active) Color(0x263B82F6) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, if (active) Color(0xFF3B82F6) else Color.White.copy(alpha = 0.11f)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(19.dp).clip(CircleShape).background(badgeBg), contentAlignment = Alignment.Center) {
                Text(badge, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = badgeFg)
            }
            Text(text, fontSize = 12.5.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
