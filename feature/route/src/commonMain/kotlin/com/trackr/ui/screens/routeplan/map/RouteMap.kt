package com.trackr.ui.screens.routeplan.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trackr.core.designsystem.theme.TrackrTheme
import com.trackr.core.model.AmapTransitSchemeResult
import com.trackr.core.model.GeoPoint
import com.trackr.feature.route.resources.Res as RouteRes
import com.trackr.feature.route.resources.route_map_recenter
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.cos

/** 地图要的数据；点都已经是 GCJ-02 */
data class RouteMapState(
    /** 方案标签对应的方案：选中的画粗彩线，其余画细灰线 */
    val schemes: List<AmapTransitSchemeResult> = emptyList(),
    val selectedIndex: Int = 0,
    /** 当前定位（GCJ-02）；没有方案时用来取景，null 表示还没定位 */
    val myLocation: GeoPoint? = null,
    /** 当前城市中心（GCJ-02）；定位不可用时的取景兜底，null 时相机不动 */
    val cityCenter: GeoPoint? = null,
    /** 用户填的高德 Android Key；1.0.10 起地图是自绘线路示意，本字段只为调用方兼容保留 */
    val androidKey: String? = null
)

/** 这个平台有没有地图实现：1.0.10 起所有平台都是自绘线路示意（纯 Compose Canvas） */
val isRouteMapSupported: Boolean = true

/** 测试和平台实现共用的「不画地图」底色区的 testTag */
const val ROUTE_PLAN_NO_MAP_TAG = "route_plan_no_map"

/** 自绘线路示意图区的 testTag（1.0.10 起替代高德地图 View） */
const val ROUTE_MAP_SKETCH_TAG = "route_map_sketch"

/** 选中方案各程线路的配色（第 1 程主色，之后换色区分换乘） */
private val LEG_COLORS = listOf(
    Color(0xFF2F6FED),
    Color(0xFFE5484D),
    Color(0xFF12A150),
    Color(0xFFF5A524)
)

/** 起终点 / 换乘 / 定位的配色 */
private val ORIGIN_COLOR = Color(0xFF12A150)
private val DESTINATION_COLOR = Color(0xFFE5484D)
private val TRANSFER_COLOR = Color(0xFFF5A524)
private val MY_LOCATION_COLOR = Color(0xFF1A73E8)

/** 视野下限（度）：方案缩成一个点时按这个跨度取景，约合 2 公里 */
private const val MIN_VIEW_SPAN_DEGREES = 0.02

/**
 * 规划页的全屏地图区（1.0.10 起为**自绘线路示意**）。
 *
 * 去掉高德 3D 地图渲染引擎（`libAMapSDK_MAP` 32.9 MB）后，这里用 Compose Canvas 自己画
 * 「选中方案的线路 + 其他方案的灰线 + 起终点 / 换乘标记 + 当前定位」，
 * 不需要 Android Key、不加载底图瓦片，体积和启动开销都为零。
 *
 * 取舍（已与用户确认）：**不能拖动、不能双指缩放**；换乘结果、步行段、站名、用时费用照常显示。
 * 取景自动跟随选中的方案（[mapFramingFor]），底部方案面板的高度会实时让出来，线路不会被卡片压住。
 *
 * @param bottomInset 底部方案面板的实时高度；回到定位按钮贴着它的上沿
 */
@Composable
fun RouteMap(
    state: RouteMapState,
    modifier: Modifier = Modifier,
    bottomInset: () -> Dp = { 0.dp }
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = TrackrTheme.isDark
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    // 「以我为中心」取景：定位刷出来之后才允许
    var focusOnMe by rememberSaveable { mutableStateOf(false) }
    val hasLocation = state.myLocation != null

    val bottomPanelHeight = bottomInset()
    val bottomPaddingPx = with(density) { bottomPanelHeight.toPx() } + with(density) { 20.dp.toPx() }
    val sidePaddingPx = with(density) { 20.dp.toPx() }
    // 顶部留白要盖过起终点输入卡（含阴影）再留出一段，否则线路与标记会被卡片压住
    val topPaddingPx = with(density) { 130.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.surfaceContainerLow)
            .testTag(ROUTE_MAP_SKETCH_TAG)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 1. 底色网格：没有底图瓦片，用淡淡的经纬网提供「地图」的空间感
            val gridStep = 44.dp.toPx()
            val gridColor = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.22f else 0.35f)
            var gx = 0f
            while (gx <= size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = 0f
            while (gy <= size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridStep
            }

            val padding = MapFramingPadding(
                left = sidePaddingPx.toInt(),
                right = sidePaddingPx.toInt(),
                top = topPaddingPx.toInt(),
                bottom = bottomPaddingPx.toInt()
            )

            val selected = state.schemes.getOrNull(state.selectedIndex)
            val framing = when {
                focusOnMe -> state.myLocation?.let { MapFraming.Point(it) }
                else -> mapFramingFor(state.schemes, state.selectedIndex)
            } ?: state.myLocation?.let { MapFraming.Point(it) }
                ?: state.cityCenter?.let { MapFraming.Point(it) }

            if (framing == null) {
                // 还没有方案也没有定位：只留网格，中间一行说明
                drawCenteredHint(
                    textMeasurer = textMeasurer,
                    text = "规划路线后在这里显示线路示意",
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
                return@Canvas
            }

            val sketch = sketchFor(
                framing = framing,
                width = size.width,
                height = size.height,
                padding = padding
            )

            // 2. 未选中方案：细灰线，作参考（对比度要够，否则与选中方案分不清）
            val ghostColor = colorScheme.onSurfaceVariant.copy(alpha = if (isDark) 0.45f else 0.58f)
            state.schemes.forEachIndexed { index, scheme ->
                if (index == state.selectedIndex) return@forEachIndexed
                schemeLines(scheme).forEach { line ->
                    drawPolyline(
                        points = line.points,
                        project = sketch::project,
                        color = ghostColor,
                        width = 2.5.dp.toPx(),
                        dashed = line.isWalk
                    )
                }
            }

            // 3. 选中方案：步行虚线 + 乘车彩线 + 标记
            if (selected != null) {
                val overlays = selectedSchemeOverlays(selected)
                val markers = overlays.filterIsInstance<RouteMapOverlay.Marker>()

                overlays.forEach { overlay ->
                    when (overlay) {
                        is RouteMapOverlay.Walk -> drawPolyline(
                            points = overlay.points,
                            project = sketch::project,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            width = 2.5.dp.toPx(),
                            dashed = true
                        )

                        is RouteMapOverlay.Ride -> drawPolyline(
                            points = overlay.points,
                            project = sketch::project,
                            color = LEG_COLORS[overlay.legIndex % LEG_COLORS.size],
                            width = 5.dp.toPx(),
                            dashed = false
                        )

                        // 标记统一放在最后画，避免被线盖住
                        is RouteMapOverlay.Marker -> Unit
                    }
                }

                markers.forEach { marker ->
                    val color = when {
                        marker.title.startsWith("起点") -> ORIGIN_COLOR
                        marker.title.startsWith("终点") -> DESTINATION_COLOR
                        else -> TRANSFER_COLOR
                    }
                    drawMarker(
                        offset = sketch.project(marker.point),
                        color = color,
                        label = marker.title,
                        textMeasurer = textMeasurer,
                        labelColor = colorScheme.onSurface,
                        labelBackground = colorScheme.surface.copy(alpha = 0.92f),
                        textSize = 10.sp
                    )
                }
            }

            // 4. 当前定位
            val myLocation = state.myLocation
            if (myLocation != null) {
                val offset = sketch.project(myLocation)
                if (offset.x in -40f..(size.width + 40f) && offset.y in -40f..(size.height + 40f)) {
                    drawCircle(MY_LOCATION_COLOR.copy(alpha = 0.18f), radius = 16.dp.toPx(), center = offset)
                    drawCircle(Color.White, radius = 6.5.dp.toPx(), center = offset)
                    drawCircle(MY_LOCATION_COLOR, radius = 5.dp.toPx(), center = offset)
                }
            }

            // 5. 比例尺（左下角，随视野自动选一个整长度）+ 上方「线路示意」角标
            // 两者在同一个绘制函数里按同一份排版结果定位，保证角标稳定压在刻度文字上方、不遮挡
            drawScaleBar(
                sketch = sketch,
                color = colorScheme.onSurfaceVariant,
                badgeColor = colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                badgeBackground = colorScheme.surface.copy(alpha = 0.85f),
                width = size.width,
                height = size.height,
                bottomInsetPx = bottomPaddingPx,
                textMeasurer = textMeasurer
            )
        }

        // 回到定位：贴着底部方案面板上沿；没有定位时不显示
        if (hasLocation) {
            FloatingActionButton(
                onClick = { focusOnMe = !focusOnMe },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp)
                    .offset { IntOffset(0, -(bottomPanelHeight.roundToPx() + 12.dp.roundToPx())) }
                    .size(42.dp)
                    .testTag("btn_recenter"),
                shape = CircleShape,
                containerColor = if (focusOnMe) {
                    colorScheme.primaryContainer
                } else {
                    colorScheme.surface.copy(alpha = 0.92f)
                },
                contentColor = colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = stringResource(RouteRes.string.route_map_recenter),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------- 投影

/**
 * 等距圆柱投影的轻量版：城市范围内误差可忽略，也不需要高德任何 SDK。
 * [pxPerDegreeLat] 同时用于经度方向（乘中心纬度的 cos 收缩）。
 */
private class MapSketch(
    private val centerLat: Double,
    private val centerLng: Double,
    private val pxPerDegreeLat: Double,
    private val anchorX: Float,
    private val anchorY: Float
) {
    private val cosLat = cos(Math.toRadians(centerLat)).coerceAtLeast(0.1)

    fun project(point: GeoPoint): Offset = Offset(
        x = anchorX + ((point.lng - centerLng) * cosLat * pxPerDegreeLat).toFloat(),
        y = anchorY - ((point.lat - centerLat) * pxPerDegreeLat).toFloat()
    )

    /** 每像素对应的米数（用于比例尺）：1 度纬度 ≈ 111 320 米 */
    fun metersPerPixel(): Double = 111_320.0 / pxPerDegreeLat
}

private fun sketchFor(
    framing: MapFraming,
    width: Float,
    height: Float,
    padding: MapFramingPadding
): MapSketch {
    val availWidth = (width - padding.left - padding.right).coerceAtLeast(64f)
    val availHeight = (height - padding.top - padding.bottom).coerceAtLeast(64f)
    val anchorX = padding.left + availWidth / 2f
    val anchorY = padding.top + availHeight / 2f

    return when (framing) {
        is MapFraming.Bounds -> {
            val centerLat = (framing.south + framing.north) / 2.0
            val centerLng = (framing.west + framing.east) / 2.0
            val cosLat = cos(Math.toRadians(centerLat)).coerceAtLeast(0.1)
            val latSpan = (framing.north - framing.south).coerceAtLeast(MIN_VIEW_SPAN_DEGREES)
            val lngSpan = ((framing.east - framing.west) * cosLat).coerceAtLeast(MIN_VIEW_SPAN_DEGREES)
            // 取两个方向里更紧的比例，保证整条线路都在可视区
            val pxPerDegree = minOf(availHeight / latSpan, availWidth / lngSpan)
            MapSketch(centerLat, centerLng, pxPerDegree, anchorX, anchorY)
        }

        is MapFraming.Point -> {
            val pxPerDegree = availHeight / MIN_VIEW_SPAN_DEGREES
            MapSketch(framing.point.lat, framing.point.lng, pxPerDegree, anchorX, anchorY)
        }
    }
}

// ---------------------------------------------------------------- 绘制

private fun DrawScope.drawPolyline(
    points: List<GeoPoint>,
    project: (GeoPoint) -> Offset,
    color: Color,
    width: Float,
    dashed: Boolean
) {
    if (points.size < 2) return
    val path = Path()
    points.forEachIndexed { index, point ->
        val offset = project(point)
        if (index == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = width,
            cap = StrokeCap.Round,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f) else null
        )
    )
}

private fun DrawScope.drawMarker(
    offset: Offset,
    color: Color,
    label: String,
    textMeasurer: TextMeasurer,
    labelColor: Color,
    labelBackground: Color,
    textSize: TextUnit
) {
    if (offset.x.isNaN() || offset.y.isNaN()) return
    val radius = 5.5.dp.toPx()
    drawCircle(Color.White, radius = radius + 2f, center = offset)
    drawCircle(color, radius = radius, center = offset)

    // 标签画在点的右上方，太长就截断，避免遮挡线路
    val shortLabel = if (label.length > 14) label.take(13) + "…" else label
    if (shortLabel.isBlank()) return
    val layout = textMeasurer.measure(
        text = AnnotatedString(shortLabel),
        style = TextStyle(fontSize = textSize, color = labelColor, fontWeight = FontWeight.Medium)
    )
    val padH = 5.dp.toPx()
    val padV = 2.5.dp.toPx()
    val gap = radius + 4f
    val bubbleW = layout.size.width + padH * 2
    // 右侧放不下就翻到点的左边，避免换乘站名被画布裁掉
    val left = if (offset.x + gap + bubbleW > size.width - 4f) {
        (offset.x - gap - bubbleW).coerceAtLeast(2f)
    } else {
        offset.x + gap
    }
    val top = offset.y - layout.size.height - radius
    drawRoundRect(
        color = labelBackground,
        topLeft = Offset(left - padH, top - padV),
        size = Size(
            width = bubbleW,
            height = layout.size.height + padV * 2
        ),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
    drawText(textLayoutResult = layout, topLeft = Offset(left, top))
}

/** 一行居中的说明文字（没有方案也没有定位时） */
private fun DrawScope.drawCenteredHint(
    textMeasurer: TextMeasurer,
    text: String,
    color: Color
) {
    val layout = textMeasurer.measure(
        text = AnnotatedString(text),
        style = TextStyle(fontSize = 12.sp, color = color)
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(
            (size.width - layout.size.width) / 2f,
            (size.height - layout.size.height) / 2f
        )
    )
}

/** 左下角的「线路示意」角标（水平按中心点定位，竖直按底边定位） */
private fun DrawScope.drawSketchBadge(
    textMeasurer: TextMeasurer,
    text: String,
    color: Color,
    background: Color,
    centerX: Float,
    bottomY: Float
) {
    val layout = textMeasurer.measure(
        text = AnnotatedString(text),
        style = TextStyle(fontSize = 10.sp, color = color, fontWeight = FontWeight.Medium)
    )
    val padH = 6.dp.toPx()
    val padV = 3.dp.toPx()
    val boxWidth = layout.size.width + padH * 2
    val left = centerX - boxWidth / 2
    val top = bottomY - (layout.size.height + padV * 2)
    drawRoundRect(
        color = background,
        topLeft = Offset(left, top),
        size = Size(
            width = layout.size.width + padH * 2,
            height = layout.size.height + padV * 2
        ),
        cornerRadius = CornerRadius(6.dp.toPx())
    )
    drawText(textLayoutResult = layout, topLeft = Offset(left + padH, top + padV))
}

/**
 * 比例尺 + 上方「线路示意」角标。
 * - 刻度文字（如「1 km」）水平居中于横线；
 * - 角标在同一函数里定位，底边压在刻度文字上沿再上移 8dp，避免背景盖住文字。
 */
private fun DrawScope.drawScaleBar(
    sketch: MapSketch,
    color: Color,
    badgeColor: Color,
    badgeBackground: Color,
    width: Float,
    height: Float,
    bottomInsetPx: Float,
    textMeasurer: TextMeasurer
) {
    val metersPerPixel = sketch.metersPerPixel()
    if (metersPerPixel.isNaN() || metersPerPixel <= 0.0) return
    val targetPx = 72.dp.toPx()
    val candidates = listOf(20, 50, 100, 200, 500, 1000, 2000, 5000)
    val meters = candidates.minByOrNull { abs(it / metersPerPixel - targetPx) } ?: return
    val barPx = (meters / metersPerPixel).toFloat()
    if (barPx.isNaN() || barPx < 8f || barPx > width * 0.6f) return

    val label = if (meters >= 1000) "${meters / 1000} km" else "$meters m"
    val labelLayout = textMeasurer.measure(
        text = AnnotatedString(label),
        style = TextStyle(fontSize = 9.sp, color = color)
    )

    val left = 20.dp.toPx()
    val y = (height - bottomInsetPx + 12.dp.toPx()).coerceAtMost(height - 8.dp.toPx())
    drawLine(color, Offset(left, y), Offset(left + barPx, y), strokeWidth = 2.dp.toPx())
    drawLine(color, Offset(left, y - 3.dp.toPx()), Offset(left, y + 3.dp.toPx()), strokeWidth = 2.dp.toPx())
    drawLine(
        color,
        Offset(left + barPx, y - 3.dp.toPx()),
        Offset(left + barPx, y + 3.dp.toPx()),
        strokeWidth = 2.dp.toPx()
    )

    // 刻度文字居中于横线；排版高度偶尔报 0，兜底按 12dp 算，避免文字压到横线
    val labelH: Float = labelLayout.size.height.let { if (it > 0) it.toFloat() else 12.dp.toPx() }
    val labelLeft = left + (barPx - labelLayout.size.width) / 2
    val labelTop = y - labelH - 4.dp.toPx()
    drawText(textLayoutResult = labelLayout, topLeft = Offset(labelLeft, labelTop))

    drawSketchBadge(
        textMeasurer = textMeasurer,
        text = "线路示意",
        color = badgeColor,
        background = badgeBackground,
        // 水平与刻度文字同轴：都对齐比例尺横线中点；
        // 竖直以横线为基准（上方 24dp），不依赖文字排版返回的高度
        centerX = left + barPx / 2,
        bottomY = y - 24.dp.toPx()
    )
}
