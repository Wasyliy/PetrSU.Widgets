package dev.petrsu.widgets.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.petrsu.widgets.AppPalette
import dev.petrsu.widgets.data.WidgetConfig
import dev.petrsu.widgets.widget.DayScheduleWidgetProvider
import dev.petrsu.widgets.widget.NextLessonWidgetProvider
import dev.petrsu.widgets.widget.WidgetUpdater

private val BG_SWATCHES = listOf(
    0xFF243760L, // Кобальт
    0xFF7A1D2EL, // Рубин (красноватый)
    0xFF991B1BL, // Гранат (красный)
    0xFF16181FL, // Графит
    0xFF0A0D14L, // Ночь
    0xFF17362AL, // Карелия
    0xFF3B1F47L, // Слива
    0xFF4A2518L, // Терракота
    0xFF1E3A5FL, // Лёд
    0xFFF4F3EEL, // Бумага
)

private val TEXT_SWATCHES = listOf(
    0xFFFFFFFFL,
    0xFFE2E8F0L,
    0xFF16181DL,
    0xFFFCA5A5L, // Нежно-красный
    0xFFF87171L, // Коралловый красный
    0xFFFB7185L, // Розово-алый
    0xFFC5D4FFL,
    0xFFA7F3D0L,
    0xFFFFD88AL,
    0xFFD8B4FEL,
)

@Composable
fun WidgetBuilderScreen(
    p: AppPalette,
    group: String,
    cfg: WidgetConfig,
    onCfgChanged: (WidgetConfig) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    val context = LocalContext.current
    var lightPreviewWallpaper by remember { mutableStateOf(false) }
    var activeCount by remember { mutableIntStateOf(WidgetUpdater.activeWidgetsCount(context)) }

    // Генерируем превью тем же самым Bitmap-рендером, что и виджет на рабочем столе (100% совпадение)
    val previewBitmap = remember(cfg) {
        WidgetUpdater.renderWidgetBackgroundBitmap(cfg, widthPx = 680, heightPx = 390, densityScale = 2.6f).asImageBitmap()
    }
    val fgMain by animateColorAsState(Color(cfg.textColor), tween(150), label = "fgMain")
    val fgMuted by animateColorAsState(Color(cfg.mutedColor), tween(150), label = "fgMuted")
    val fgAccent by animateColorAsState(Color(cfg.accentColor), tween(150), label = "fgAccent")
    val pillInk = remember(cfg.accentColor) { Color(WidgetUpdater.pillInkColorFor(cfg.accentColor.toInt())) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onOpenDrawer) { Icon(Icons.Rounded.ChevronLeft, "Назад", tint = p.textPrimary) }
                    Column {
                        Text("Конструктор виджета", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                        Text("1:1 превью рабочего стола Android", fontSize = 12.5.sp, color = p.textMuted)
                    }
                }
                TextButton(onClick = { lightPreviewWallpaper = !lightPreviewWallpaper }) {
                    Text(if (lightPreviewWallpaper) "Тёмные обои" else "Светлые обои", fontSize = 12.sp, color = p.accent)
                }
            }
        }

        // Реальное WYSIWYG Live-превью поверх нейтральной имитации обоев
        item {
            val wallpaper = if (lightPreviewWallpaper) {
                Brush.linearGradient(listOf(Color(0xFF93A8C4), Color(0xFFB5C4D4), Color(0xFF8395A7)))
            } else {
                Brush.linearGradient(listOf(Color(0xFF1A2536), Color(0xFF273445), Color(0xFF18202C)))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(wallpaper)
                    .padding(18.dp),
            ) {
                val align = if (cfg.alignCenter) TextAlign.Center else TextAlign.Start
                Box(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.matchParentSize(),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                if (cfg.showWeek) "Сейчас · гр. ${group.ifBlank { "—" }} · Числитель" else "Сейчас · гр. ${group.ifBlank { "—" }}",
                                color = fgMuted, fontSize = 11.5.sp,
                            )
                            Text("ещё 34 мин ↻", color = fgMain, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                        }
                        Text(
                            "Математический анализ",
                            color = fgMain, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                            textAlign = align, modifier = Modifier.fillMaxWidth(),
                        )
                        if (!cfg.compact && (cfg.showType || cfg.showLecturer)) {
                            val m = listOfNotNull(
                                if (cfg.showType) "Лекция" else null,
                                if (cfg.showLecturer) "Иванов И. И." else null,
                            ).joinToString(" · ")
                            Text(m, color = fgMuted, fontSize = 12.sp, textAlign = align, modifier = Modifier.fillMaxWidth())
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (cfg.showRoom) {
                                Text("348 ГК", color = fgMain, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            } else Spacer(Modifier.width(1.dp))
                            Surface(shape = RoundedCornerShape(99.dp), color = fgAccent) {
                                Text(
                                    "09:45–11:20",
                                    color = pillInk,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (cfg.showNote) {
                            Text(
                                "ДЕДЛАЙН: Сдать расчётную работу",
                                color = fgAccent, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
                                textAlign = align, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        // Кнопка принудительного применения к активным виджетам (важно для Xiaomi HyperOS / MIUI)
        item {
            Button(
                onClick = {
                    WidgetUpdater.forcePushStyleToLauncher(context)
                    activeCount = WidgetUpdater.activeWidgetsCount(context)
                    val msg = if (activeCount > 0) {
                        "Стиль применён к виджетам на экране ($activeCount шт.)"
                    } else {
                        "Стиль сохранён. Добавьте виджет на рабочий стол кнопкой внизу"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(99.dp),
            ) {
                Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (activeCount > 0) "Применить к виджетам на столе ($activeCount)" else "Сохранить стиль виджета",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Быстрые пресеты
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Стиль и пресеты", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                    val presets = listOf(
                        "glass" to "Жидкое стекло",
                        "transparent" to "Прозрачный",
                        "solid" to "Плотный",
                        "gradient" to "Градиент",
                    )
                    presets.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { (id, label) ->
                                FilterChip(
                                    selected = cfg.style == id,
                                    onClick = {
                                        val next = when (id) {
                                            "glass" -> cfg.copy(style = "glass", bgAlpha = 36, borderAlpha = 52, cornerRadius = 26)
                                            "transparent" -> cfg.copy(style = "transparent", bgAlpha = 0, borderAlpha = 24)
                                            "gradient" -> cfg.copy(style = "gradient", bgAlpha = 92, borderAlpha = 24)
                                            else -> cfg.copy(style = "solid", bgAlpha = 96, borderAlpha = 18)
                                        }
                                        onCfgChanged(next)
                                    },
                                    label = { Text(label, fontSize = 12.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    SliderRow(p, "Непрозрачность фона", "${cfg.bgAlpha}%", cfg.bgAlpha.toFloat(), 0f..100f) {
                        onCfgChanged(cfg.copy(bgAlpha = it.toInt()))
                    }
                    SliderRow(p, "Скругление углов", "${cfg.cornerRadius} dp", cfg.cornerRadius.toFloat(), 8f..32f) {
                        onCfgChanged(cfg.copy(cornerRadius = it.toInt()))
                    }
                    SliderRow(p, "Стеклянная рамка", "${cfg.borderAlpha}%", cfg.borderAlpha.toFloat(), 0f..80f) {
                        onCfgChanged(cfg.copy(borderAlpha = it.toInt()))
                    }
                }
            }
        }

        // Цвета фона, текста и акцента (капсула времени + заметки)
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Цвета виджета", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                    SwatchGrid(p, "Цвет фона / стекла", BG_SWATCHES, cfg.bgColor) { col ->
                        val isLightBg = col == 0xFFF4F3EEL
                        // Если стояла 0% прозрачность и пользователь нажал на цвет фона — поднимаем до 36%, чтобы оттенок был виден!
                        val nextAlpha = if (cfg.bgAlpha == 0) 36 else cfg.bgAlpha
                        onCfgChanged(
                            cfg.copy(
                                bgColor = col,
                                bgAlpha = nextAlpha,
                                textColor = if (isLightBg) 0xFF16181DL else if (cfg.textColor == 0xFF16181DL) 0xFFFFFFFFL else cfg.textColor,
                                mutedColor = if (isLightBg) 0xFF555D6EL else if (cfg.mutedColor == 0xFF555D6EL) 0xFFC8D6F7L else cfg.mutedColor,
                            )
                        )
                    }
                    SwatchGrid(p, "Капсула времени, рамка и заметки", TEXT_SWATCHES, cfg.accentColor) { onCfgChanged(cfg.copy(accentColor = it)) }
                    SwatchGrid(p, "Основной текст", TEXT_SWATCHES, cfg.textColor) { onCfgChanged(cfg.copy(textColor = it)) }
                    SwatchGrid(p, "Второстепенный текст", TEXT_SWATCHES, cfg.mutedColor) { onCfgChanged(cfg.copy(mutedColor = it)) }
                }
            }
        }

        // Содержимое виджета
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = p.surface, border = BorderStroke(1.dp, p.border), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Содержимое виджета", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                    BuilderToggle(p, "Преподаватель", cfg.showLecturer) { onCfgChanged(cfg.copy(showLecturer = it)) }
                    BuilderToggle(p, "Тип занятия", cfg.showType) { onCfgChanged(cfg.copy(showType = it)) }
                    BuilderToggle(p, "Аудитория", cfg.showRoom) { onCfgChanged(cfg.copy(showRoom = it)) }
                    BuilderToggle(p, "Заметки и дедлайны", cfg.showNote) { onCfgChanged(cfg.copy(showNote = it)) }
                    BuilderToggle(p, "Неделя (числ./знам.)", cfg.showWeek) { onCfgChanged(cfg.copy(showWeek = it)) }
                    BuilderToggle(p, "Компактный режим", cfg.compact) { onCfgChanged(cfg.copy(compact = it)) }
                    BuilderToggle(p, "Выравнивание по центру", cfg.alignCenter) { onCfgChanged(cfg.copy(alignCenter = it)) }
                }
            }
        }

        // Кнопки закрепления нового виджета на рабочий стол
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        requestPinWidget(context, NextLessonWidgetProvider::class.java)
                        activeCount = WidgetUpdater.activeWidgetsCount(context)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(99.dp),
                ) { Text("Добавить на стол «Ближайшая пара»") }

                OutlinedButton(
                    onClick = {
                        requestPinWidget(context, DayScheduleWidgetProvider::class.java)
                        activeCount = WidgetUpdater.activeWidgetsCount(context)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(99.dp),
                ) { Text("Добавить на стол «Пары на сегодня»") }
            }
        }
    }
}

@Composable
private fun SliderRow(
    p: AppPalette,
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 13.sp, color = p.textMuted)
            Text(valueText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun SwatchGrid(
    p: AppPalette,
    label: String,
    swatches: List<Long>,
    selected: Long,
    onPick: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontSize = 13.sp, color = p.textMuted)
        swatches.chunked(5).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { hex ->
                    val isSelected = hex == selected
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = when {
                            pressed -> 0.90f
                            isSelected -> 1.08f
                            else -> 1f
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "swScale",
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) p.accent else p.border,
                                shape = CircleShape,
                            )
                            .clickable(interactionSource = interaction, indication = null) { onPick(hex) },
                    ) {
                        if (isSelected) {
                            val checkTint = if (WidgetUpdater.pillInkColorFor(hex.toInt()) == android.graphics.Color.WHITE) Color.White else Color(0xFF0E1A36)
                            Icon(Icons.Rounded.Check, null, tint = checkTint, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuilderToggle(p: AppPalette, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.5.sp, color = p.textPrimary)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun requestPinWidget(context: Context, providerClass: Class<*>) {
    val mgr = AppWidgetManager.getInstance(context)
    val provider = ComponentName(context, providerClass)
    if (mgr.isRequestPinAppWidgetSupported) mgr.requestPinAppWidget(provider, null, null)
    else Toast.makeText(context, "Добавьте виджет через долгое нажатие на рабочий стол", Toast.LENGTH_LONG).show()
}
