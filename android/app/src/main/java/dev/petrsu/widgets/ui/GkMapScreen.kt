package dev.petrsu.widgets.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
    fun categoryColor(cat: String): Color =
        GkMapData.categories.firstOrNull { it.id == cat }?.color ?: Color(0xFF5B8DEF)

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

    fun buildRoute(building: CampusBuilding, start: GkPlace, end: GkPlace): GkRouteResult? {
        val nodes = building.nodes
        val adj = mutableMapOf<String, MutableList<Pair<String, Float>>>()
        nodes.keys.forEach { adj[it] = mutableListOf() }
        for (e in building.edges) {
            val na = nodes[e.a] ?: continue
            val nb = nodes[e.b] ?: continue
            val w = e.customWeight ?: hypot((nb.x - na.x).toDouble(), (nb.y - na.y).toDouble()).toFloat()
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

        val totalUnits = dist[end.doorNode] ?: return null
        val pathIds = mutableListOf<String>()
        var cur: String? = end.doorNode
        while (cur != null) {
            pathIds.add(0, cur)
            cur = prev[cur]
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

        val meters = max(8, (totalUnits * building.metersPerUnit).roundToInt())
        val minutes = max(1, ceil(meters / 65.0).toInt())
        return GkRouteResult(start, end, steps, meters, minutes)
    }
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

    var buildingId by remember(initialToRoom, initialFromRoom) {
        mutableStateOf(GkMapRouter.detectBuildingId(initialToRoom ?: initialFromRoom))
    }
    var buildingMenuOpen by remember { mutableStateOf(false) }
    val building = remember(buildingId) { GkMapData.buildingById(buildingId) }

    var floor by remember(buildingId) { mutableIntStateOf(1) }
    var selected by remember(buildingId) { mutableStateOf<GkPlace?>(null) }
    var activeCategory by remember(buildingId) { mutableStateOf<String?>(null) }

    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var routeMode by remember { mutableStateOf(false) }
    var routeStart by remember { mutableStateOf<GkPlace?>(null) }
    var routeEnd by remember { mutableStateOf<GkPlace?>(null) }
    var pickingSlot by remember { mutableStateOf<String?>(null) }
    var slotQuery by remember { mutableStateOf("") }
    var stepIdx by remember { mutableIntStateOf(0) }

    var zoom by remember(buildingId) { mutableFloatStateOf(1f) }
    var pan by remember(buildingId) { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    // Автоматический маршрут до пары при переходе с экрана «Сегодня»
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
                if (startPlace != null) floor = startPlace.floor
            }
        }
    }

    // Плавная анимация потока пунктира маршрута
    val infiniteTransition = rememberInfiniteTransition(label = "routeFlow")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dashPhase",
    )

    val route = remember(building, routeMode, routeStart, routeEnd) {
        if (routeMode && routeStart != null && routeEnd != null) {
            GkMapRouter.buildRoute(building, routeStart!!, routeEnd!!)
        } else null
    }

    LaunchedEffect(route) {
        stepIdx = 0
        route?.steps?.firstOrNull()?.let { floor = it.floor }
    }

    val activeStep = route?.steps?.getOrNull(stepIdx)
    val floorPlaces = remember(building, floor) { building.places.filter { it.floor == floor } }

    val searchResults = remember(building, searchQuery, slotQuery, pickingSlot) {
        val q = if (pickingSlot != null) slotQuery else searchQuery
        if (q.isBlank()) building.places.filter { it.popular }
        else building.places.filter { GkMapRouter.matches(it, q) }.take(12)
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
        val defStart = building.places.firstOrNull { it.id == building.defaultStartId } ?: building.places.first()
        routeStart = if (defStart.id == target.id) building.places.first { it.id != target.id } else defStart
        routeEnd = target
        routeMode = true
        selected = null
        searchOpen = false
        pickingSlot = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101114)),
    ) {
        // Верхняя шапка с выпадающим выбором корпуса
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF16181E))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Назад", tint = Color.White)
            }

            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { buildingMenuOpen = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(Modifier.weight(1f, fill = false)) {
                        Text(
                            building.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "$floor этаж · ${building.address}",
                            fontSize = 11.5.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Выбрать корпус",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(18.dp),
                    )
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
                                    Text(
                                        b.name,
                                        color = if (b.id == building.id) Color(0xFF60A5FA) else Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                    )
                                    Text(
                                        "${b.address} · ${b.availableFloors.size} эт.",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.5.sp,
                                    )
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

            TextButton(
                onClick = {
                    if (routeMode) {
                        routeMode = false
                        pickingSlot = null
                    } else {
                        routeMode = true
                        routeStart = building.places.firstOrNull { it.id == building.defaultStartId } ?: building.places.first()
                        routeEnd = building.places.firstOrNull { it.id == building.defaultEndId } ?: building.places.last()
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

        // Интерактивная область карты
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF101114)),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(buildingId) {
                        detectTransformGestures { _, panChange, zoomChange, _ ->
                            zoom = (zoom * zoomChange).coerceIn(0.75f, 3.5f)
                            pan += panChange
                        }
                    }
                    .pointerInput(buildingId, floor, zoom, pan, canvasSize, routeMode, pickingSlot) {
                        detectTapGestures { tap ->
                            if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                            val baseScale = min(
                                canvasSize.width / GkMapData.WORLD_W,
                                canvasSize.height / GkMapData.WORLD_H,
                            )
                            val effScale = baseScale * zoom
                            val originX = (canvasSize.width - GkMapData.WORLD_W * effScale) / 2f + pan.x
                            val originY = (canvasSize.height - GkMapData.WORLD_H * effScale) / 2f + pan.y
                            val wx = (tap.x - originX) / effScale
                            val wy = (tap.y - originY) / effScale

                            val hit = building.places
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
                val baseScale = min(size.width / GkMapData.WORLD_W, size.height / GkMapData.WORLD_H)
                val effScale = baseScale * zoom
                val ox = (size.width - GkMapData.WORLD_W * effScale) / 2f + pan.x
                val oy = (size.height - GkMapData.WORLD_H * effScale) / 2f + pan.y

                fun sx(x: Float) = ox + x * effScale
                fun sy(y: Float) = oy + y * effScale
                fun sw(w: Float) = w * effScale

                // Контур стен
                for (fp in building.footprintsByFloor[floor].orEmpty()) {
                    drawRoundRect(
                        color = Color(0xFF181B22),
                        topLeft = Offset(sx(fp.x), sy(fp.y)),
                        size = Size(sw(fp.w), sw(fp.h)),
                        cornerRadius = CornerRadius(sw(6f), sw(6f)),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.20f),
                        topLeft = Offset(sx(fp.x), sy(fp.y)),
                        size = Size(sw(fp.w), sw(fp.h)),
                        cornerRadius = CornerRadius(sw(6f), sw(6f)),
                        style = Stroke(width = max(1.5f, sw(2f))),
                    )
                }

                // Коридоры
                for (cor in building.corridorsByFloor[floor].orEmpty()) {
                    drawRoundRect(
                        color = Color(0xFF232732),
                        topLeft = Offset(sx(cor.x), sy(cor.y)),
                        size = Size(sw(cor.w), sw(cor.h)),
                        cornerRadius = CornerRadius(sw(4f), sw(4f)),
                    )
                }

                // Подписи крыльев
                val wingPaint = Paint().apply {
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    color = android.graphics.Color.argb(175, 148, 163, 184)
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

                // Помещения (учитываем полупрозрачность для междуэтажных зон)
                for (pl in floorPlaces) {
                    val catColor = GkMapRouter.categoryColor(pl.category)
                    val isSel = selected?.id == pl.id || (routeMode && (routeStart?.id == pl.id || routeEnd?.id == pl.id))
                    val isFiltered = activeCategory != null && pl.category == activeCategory
                    val dimmed = activeCategory != null && pl.category != activeCategory
                    val baseAlpha = if (pl.mezzanine) 0.48f else 1f
                    val alphaMul = if (dimmed) baseAlpha * 0.22f else baseAlpha

                    drawRoundRect(
                        color = catColor.copy(alpha = 0.18f * alphaMul),
                        topLeft = Offset(sx(pl.x), sy(pl.y)),
                        size = Size(sw(pl.w), sw(pl.h)),
                        cornerRadius = CornerRadius(sw(4f), sw(4f)),
                    )
                    drawRoundRect(
                        color = when {
                            isSel -> Color(0xFF60A5FA)
                            isFiltered -> Color.White
                            else -> catColor.copy(alpha = 0.56f * alphaMul)
                        },
                        topLeft = Offset(sx(pl.x), sy(pl.y)),
                        size = Size(sw(pl.w), sw(pl.h)),
                        cornerRadius = CornerRadius(sw(4f), sw(4f)),
                        style = Stroke(
                            width = if (isSel) max(3f, sw(3f)) else max(1.1f, sw(1.2f)),
                            pathEffect = if (pl.mezzanine && !isSel) PathEffect.dashPathEffect(floatArrayOf(sw(5f), sw(4f))) else null,
                        ),
                    )

                    textPaint.color = android.graphics.Color.argb((240 * alphaMul).toInt(), 241, 245, 249)
                    textPaint.textSize = (if (pl.w < 42f || pl.h < 28f) 8.5f else 10.5f) * effScale
                    drawContext.canvas.nativeCanvas.drawText(
                        pl.code,
                        sx(pl.cx),
                        sy(pl.cy) + textPaint.textSize * 0.35f,
                        textPaint,
                    )
                }

                // Анимированная линия маршрута активного сегмента
                if (activeStep != null && activeStep.floor == floor && activeStep.points.size >= 2) {
                    val path = Path().apply {
                        val first = activeStep.points.first()
                        moveTo(sx(first.x), sy(first.y))
                        for (i in 1 until activeStep.points.size) {
                            val pt = activeStep.points[i]
                            lineTo(sx(pt.x), sy(pt.y))
                        }
                    }

                    // Мягкое свечение маршрута
                    drawPath(
                        path = path,
                        color = Color(0x3D3B82F6),
                        style = Stroke(width = max(13f, sw(14f)), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    // Тёмная подложка
                    drawPath(
                        path = path,
                        color = Color(0xFF0C1220),
                        style = Stroke(width = max(8f, sw(8.5f)), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    // Анимированный поток пунктира
                    drawPath(
                        path = path,
                        color = Color(0xFF60A5FA),
                        style = Stroke(
                            width = max(4.2f, sw(4.5f)),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(sw(10f), sw(7f)), phase = sw(dashPhase)),
                        ),
                    )

                    // Начало сегмента
                    val p0 = activeStep.points.first()
                    val r0 = max(12f, sw(12f))
                    drawCircle(
                        color = if (activeStep.isFirst) Color(0xFF2563EB) else Color(0xFF101114),
                        radius = r0,
                        center = Offset(sx(p0.x), sy(p0.y)),
                    )
                    drawCircle(
                        color = if (activeStep.isFirst) Color.White else Color(0xFF60A5FA),
                        radius = r0,
                        center = Offset(sx(p0.x), sy(p0.y)),
                        style = Stroke(width = max(2.5f, sw(2.5f))),
                    )
                    textPaint.color = android.graphics.Color.WHITE
                    textPaint.textSize = r0 * 0.95f
                    drawContext.canvas.nativeCanvas.drawText(
                        if (activeStep.isFirst) "А" else "${activeStep.floor}",
                        sx(p0.x),
                        sy(p0.y) + textPaint.textSize * 0.35f,
                        textPaint,
                    )

                    // Конец сегмента
                    val pLast = activeStep.points.last()
                    if (activeStep.isLast) {
                        val r1 = max(13f, sw(13f))
                        drawCircle(Color(0xFFF0F2F6), r1, Offset(sx(pLast.x), sy(pLast.y)))
                        drawCircle(Color(0xFF2563EB), r1, Offset(sx(pLast.x), sy(pLast.y)), style = Stroke(max(2.5f, sw(2.5f))))
                        textPaint.color = android.graphics.Color.rgb(16, 17, 20)
                        textPaint.textSize = r1 * 0.95f
                        drawContext.canvas.nativeCanvas.drawText(
                            "Б",
                            sx(pLast.x),
                            sy(pLast.y) + textPaint.textSize * 0.35f,
                            textPaint,
                        )
                    } else if (activeStep.targetFloor != null) {
                        val pw = max(48f, sw(50f))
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
                        textPaint.color = android.graphics.Color.WHITE
                        textPaint.textSize = ph * 0.52f
                        val arrow = if (activeStep.transitionUp) "↑" else "↓"
                        drawContext.canvas.nativeCanvas.drawText(
                            "$arrow ${activeStep.targetFloor}",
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
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xEB181A20),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it; searchOpen = true },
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
                                IconButton(onClick = { searchQuery = ""; searchOpen = false }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Очистить", tint = Color(0xFFCBD5E1), modifier = Modifier.size(16.dp))
                                }
                            } else {
                                IconButton(onClick = { searchOpen = true }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Популярные", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (searchOpen) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xF516181E),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 210.dp)
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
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
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(GkMapRouter.categoryColor(pl.category)))
                                        Column(Modifier.weight(1f)) {
                                            Text(pl.name, fontSize = 13.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${pl.code} · ${pl.floor} этаж", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (cat in GkMapData.categories) {
                                val act = activeCategory == cat.id
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (act) Color(0xFFF0F2F6) else Color(0xE0181A20),
                                    modifier = Modifier
                                        .border(1.dp, if (act) Color.White else Color.White.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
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
                                            color = if (act) Color(0xFF101114) else Color(0xFFE2E8F0),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xF216181E),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp)),
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    RouteSlotRow(
                                        badge = "А",
                                        badgeBg = Color(0xFF2563EB),
                                        badgeFg = Color.White,
                                        text = routeStart?.let { "${it.name} (${it.floor} эт.)" } ?: "Откуда...",
                                        active = pickingSlot == "start",
                                        onClick = { pickingSlot = if (pickingSlot == "start") null else "start"; slotQuery = "" },
                                    )
                                    RouteSlotRow(
                                        badge = "Б",
                                        badgeBg = Color(0xFFF0F2F6),
                                        badgeFg = Color(0xFF101114),
                                        text = routeEnd?.let { "${it.name} (${it.floor} эт.)" } ?: "Куда...",
                                        active = pickingSlot == "end",
                                        onClick = { pickingSlot = if (pickingSlot == "end") null else "end"; slotQuery = "" },
                                    )
                                }
                                IconButton(
                                    onClick = { val tmp = routeStart; routeStart = routeEnd; routeEnd = tmp },
                                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.08f)),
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
                                            Box(Modifier.size(7.dp).clip(CircleShape).background(GkMapRouter.categoryColor(pl.category)))
                                            Text(
                                                "${pl.name} (${pl.floor} эт.)",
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
                                        if (route.steps.size > 1) "${route.steps.size} шага" else "на одном этаже",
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
                                                    onClick = { if (stepIdx > 0) { stepIdx -= 1; floor = route.steps[stepIdx].floor } },
                                                    enabled = stepIdx > 0,
                                                    modifier = Modifier.size(26.dp),
                                                ) { Icon(Icons.Rounded.ChevronLeft, null, tint = Color.White) }
                                                Text("${stepIdx + 1}/${route.steps.size}", fontSize = 12.sp, color = Color.White)
                                                IconButton(
                                                    onClick = { if (stepIdx < route.steps.lastIndex) { stepIdx += 1; floor = route.steps[stepIdx].floor } },
                                                    enabled = stepIdx < route.steps.lastIndex,
                                                    modifier = Modifier.size(26.dp),
                                                ) { Icon(Icons.Rounded.ChevronRight, null, tint = Color.White) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Переключатель этажей справа
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xEB181A20),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            ) {
                Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (fl in building.availableFloors) {
                        val isCur = floor == fl
                        val count = if (activeCategory != null) {
                            building.places.count { it.floor == fl && it.category == activeCategory }
                        } else 0
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCur) Color(0xFFF0F2F6) else Color.Transparent)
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
                                "$fl",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCur) Color(0xFF101114) else Color(0xFFCBD5E1),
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
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            ) {
                Column {
                    IconButton(onClick = { zoom = (zoom * 1.25f).coerceAtMost(3.5f) }, modifier = Modifier.size(38.dp)) {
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

            // Карточка выбранного помещения
            val curSelected = selected
            if (curSelected != null && !routeMode) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xF516181E),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 12.dp, end = 60.dp)
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp)),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(curSelected.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    "${curSelected.code} · ${curSelected.floor} этаж" +
                                        if (curSelected.mezzanine) " · между этажами" else "",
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
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F2F6), contentColor = Color(0xFF101114)),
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
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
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
                modifier = Modifier.size(20.dp).clip(CircleShape).background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(badge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeFg)
            }
            Text(text, fontSize = 12.5.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
