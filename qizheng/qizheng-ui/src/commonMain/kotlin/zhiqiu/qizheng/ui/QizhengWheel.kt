package zhiqiu.qizheng.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import zhiqiu.qizheng.AstroMath
import zhiqiu.qizheng.MingGong
import zhiqiu.qizheng.PalaceGuaZhi
import zhiqiu.qizheng.QizhengChart
import zhiqiu.qizheng.StarView
import zhiqiu.qizheng.XiuTable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val Red = Color(0xFFC62828)
private val MercuryMag = Color(0xFFC2185B)
private val MoonTeal = Color(0xFF00897B)
private val SunGold = Color(0xFFF9A825)
private val AccentGreen = Color(0xFF1B5E20)

private const val WRing = 1.8f
private const val WSpoke = 1.4f
private const val WTick = 1.2f

/**
 * 环序（外→内）：
 * 年份 → 岁数刻度 → 神煞(年) → 神煞(日) → 七政四余(按黄道度) → 二十八宿 → 十二宫名 → 宫主卦支 → 立命盘心
 */
@Composable
fun QizhengWheel(
    chart: QizhengChart,
    size: Dp,
    modifier: Modifier = Modifier,
    xiuColors: List<Color>? = null,
    onXiuClick: ((Int) -> Unit)? = null,
    darkTheme: Boolean = false,
    themeConfig: QizhengThemeConfig = QizhengThemeConfig.Default,
    /** 是否允许双指缩放/拖拽。档案页外层已有缩放，保持 false；独立盘面可开启。 */
    enableZoom: Boolean = false,
) {
    val c = themeConfig.colors(darkTheme)
    val Paper = c.paper
    val Cream = c.cream
    val Hairline = c.hairline
    val Line = c.line
    val Soft = c.soft
    val Tick = c.tick
    val Ink = c.ink
    val measurer = rememberTextMeasurer()
    val basePx = with(LocalDensity.current) { size.toPx() }
    val cX = basePx / 2f
    val cY = basePx / 2f
    val rTintIn = min(cX, cY) * 0.84f * 0.52f
    val rTintOut = min(cX, cY) * 0.84f * 0.59f
    val ming = chart.mingBranchIndex
    // 宿零点随岁差走，绘制必须与排盘用同一个值（取代原先的全局状态）
    val xiuZero = chart.xiuZeroDeg
    // 宿界框架（今宿界/回归古宿/古宿岁差），绘制与排盘须同一框架
    val xiuFrame = chart.config.xiuFrame
    val customXiu = chart.config.customXiuWidths
    // 赤道恒星制：盘面全按赤经布
    val eq = chart.config.equatorial
    // 天盘时分的宫序重映射在 Builder 完成（新命宫居下）；此处不再叠视觉转角
    val spans = chart.daXianSpans.ifEmpty { List(12) { 10.0 } }
    val totalYears = spans.sum().coerceAtLeast(1.0)
    val yearShen = chart.yearShenShaByBranch.ifEmpty { chart.shenShaByBranch }
    val dayShen = chart.dayShenShaByBranch

    // 双指缩放/拖拽状态（仅 enableZoom 时挂到 Canvas；档案页外层已有缩放）
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val zoomMod = if (enableZoom) Modifier
        .graphicsLayer {
            scaleX = zoom
            scaleY = zoom
            translationX = pan.x
            translationY = pan.y
        }
        .transformable(
            state = androidx.compose.foundation.gestures.rememberTransformableState { z, p, _ ->
                zoom = (zoom * z).coerceIn(1f, 4f)
                pan = if (zoom > 1.01f) pan + p else Offset.Zero
            },
        )
        .pointerInput(Unit) {
            detectTapGestures(onDoubleTap = { zoom = 1f; pan = Offset.Zero })
        }
    else Modifier

    Canvas(
        modifier = modifier
            .size(size)
            .then(zoomMod)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val dist = kotlin.math.hypot(offset.x - cX, offset.y - cY)
                    if (dist < rTintIn || dist > rTintOut) return@detectTapGestures
                    val a = kotlin.math.atan2(-(offset.y - cY), (offset.x - cX))
                    var best = -1
                    var bestD = Double.MAX_VALUE
                    for (idx in 0 until 28) {
                        val start = XiuTable.startOf(idx, xiuZero, xiuFrame, eq, customXiu)
                        val width = XiuTable.widthAt(idx, xiuZero, xiuFrame, eq, customXiu)
                        val aMid = lonScreenAngle(start + width / 2.0, ming, eq, chart.zodiacOffset)
                        val d = kotlin.math.abs(
                            kotlin.math.atan2(
                                kotlin.math.sin(a - aMid),
                                kotlin.math.cos(a - aMid),
                            ),
                        )
                        val half = width * (PI * 2 / 360.0) / 2.0
                        if (d <= half && d < bestD) { bestD = d; best = idx }
                    }
                    if (best >= 0) onXiuClick?.invoke(best)
                }
            },
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        // 收缩绘制半径，外圈留白：年份等文字贴边会被画布裁掉
        val r = min(cx, cy) * 0.84f
        val tickUnit = r * 0.012f
        // 字号随盘面尺寸自适应：以 340dp 为基准，窄屏缩小、宽屏放大但有上限，避免环间挤压
        val fontScale = (size.value / 340f).coerceIn(0.65f, 1.35f)
        fun fs(base: Int) = (base * fontScale).sp
        // 按环的径向厚度换算字号：径向竖排的 2 字词占「2 字宽」的径向空间，
        // 故字号取环厚的 ~42%，确保不跨到相邻环造成叠字。
        fun ringFs(rOutR: Float, rInR: Float, maxSp: Int): androidx.compose.ui.unit.TextUnit {
            val allowancePx = (rOutR - rInR) * 0.42f
            val sp = (allowancePx / density).coerceIn(4f, maxSp.toFloat()) * fontScale
            return sp.sp
        }

        // 外→内半径
        val rAgeOut = r
        val rAgeIn = r * 0.915f
        val rShenYOut = rAgeIn
        val rShenYIn = r * 0.80f
        val rShenDOut = rShenYIn
        val rShenDIn = r * 0.72f
        val rStarOut = rShenDIn
        val rStarIn = r * 0.59f
        val rXiuOut = rStarIn
        val rXiuIn = r * 0.52f
        val rPalaceOut = rXiuIn
        val rPalaceIn = r * 0.40f
        val rGuaOut = rPalaceIn
        val rGuaIn = r * 0.28f
        val rCore = r * 0.20f
        val rStar = (rStarOut + rStarIn) / 2f

        fun angOfLon(lon: Double): Double = lonScreenAngle(lon, ming, eq, chart.zodiacOffset)

        /** 宫 i 的宫头经度（赤道制为赤经） */
        fun palaceStart(i: Int): Double =
            if (eq) AstroMath.rightAscension(
                MingGong.branchIndexToLonStart(i, chart.zodiacOffset)
            ) else MingGong.branchIndexToLonStart(i, chart.zodiacOffset)

        val ageZero = angOfLon(palaceStart(ming))
        fun angOfAgeFraction(frac: Double): Double = ageZero - frac * (PI * 2)

        fun pt(ang: Double, rr: Float): Offset = Offset(
            cx + (rr * cos(ang)).toFloat(),
            cy - (rr * sin(ang)).toFloat(),
        )

        drawCircle(Paper, rAgeOut * 1.08f, Offset(cx, cy))

        // 二十八宿染色：只填宿环格子。屏幕角走短弧（不按黄经逐点，避免宫界处锯齿）
        if (xiuColors != null) {
            for (idx in 0 until 28) {
                val start = XiuTable.startOf(idx, xiuZero, xiuFrame, eq, customXiu)
                val width = XiuTable.widthAt(idx, xiuZero, xiuFrame, eq, customXiu)
                val a0 = angOfLon(start)
                val sweep = shortDelta(a0, angOfLon(start + width))
                val steps = 16
                val path = Path().apply {
                    for (k in 0..steps) {
                        val p = pt(a0 + sweep * k / steps, rXiuOut)
                        if (k == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                    }
                    for (k in steps downTo 0) {
                        val p = pt(a0 + sweep * k / steps, rXiuIn)
                        lineTo(p.x, p.y)
                    }
                    close()
                }
                drawPath(path, xiuColors.getOrElse(idx) { Paper })
            }
        }

        listOf(rAgeOut, rAgeIn, rShenYIn, rShenDIn, rStarIn, rXiuIn, rPalaceIn, rGuaIn, rCore)
            .forEach { rr -> drawCircle(Line, rr, Offset(cx, cy), style = Stroke(WRing)) }

        // 十二宫辐条
        for (i in 0 until 12) {
            val a = angOfLon(palaceStart(i))
            drawLine(Line, pt(a, rCore), pt(a, rAgeOut), strokeWidth = WSpoke)
        }
        // 立命红线：指向**命度**（命宫宫头 + 太阳宫内度，盘心「箕四立」之点）。
        // 大限环仍以命宫宫头为起点（ageZero），两者相差太阳宫内度。
        val mingDuAng = angOfLon(chart.mingDuLon)
        drawLine(Red, Offset(cx, cy), pt(mingDuAng, rAgeOut * 1.02f), strokeWidth = 3.0f)

        // 1) 外圈年份
        var cum = 0.0
        for (step in spans.indices) {
            val a = angOfAgeFraction(cum / totalYears)
            val year = chart.daXianYears.getOrElse(step) { chart.year }
            val layout = measurer.measure(
                year.toString(),
                TextStyle(fontSize = fs(11), color = Ink, fontWeight = FontWeight.Bold),
            )
            drawRadialText(layout, pt(a, rAgeOut * 1.055f), a)
            cum += spans[step]
        }

        // 2) 岁数刻度
        val ageMax = minOf(100, kotlin.math.ceil(totalYears).toInt())
        for (age in 0 until ageMax) {
            val frac = age / totalYears
            if (frac > 1.0) break
            val aEdge = angOfAgeFraction(frac)
            drawLine(Soft, pt(aEdge, rAgeOut), pt(aEdge, rAgeIn), strokeWidth = WTick)
        }
        for (age in 1..ageMax) {
            val frac = (age - 0.5) / totalYears
            if (frac > 1.0) break
            val aMid = angOfAgeFraction(frac)
            val layout = measurer.measure(age.toString(), TextStyle(fontSize = fs(5), color = Ink))
            drawRadialText(layout, pt(aMid, (rAgeOut + rAgeIn) / 2f), aMid)
        }

        // 3) 外侧神煞（年）
        drawShenShaRing(
            measurer, yearShen, rShenYOut, rShenYIn, tickUnit, ming, ::angOfLon, ::pt,
            palaceStart = ::palaceStart, fontScale = fontScale,
            textColor = Ink,
        )
        // 4) 内侧神煞（日）
        drawShenShaRing(
            measurer, dayShen, rShenDOut, rShenDIn, tickUnit, ming, ::angOfLon, ::pt,
            palaceStart = ::palaceStart, fontScale = fontScale,
            textColor = Ink,
        )

        // 5) 七政四余：黄道度刻度（画在星曜层内缘，明显）+ 星曜错开 + 引线连回真实刻度
        val starRad = (r * 0.024f).coerceIn(7f, 10f)
        // 刻度贴星环内缘，星曜圈贴外缘，两者径向不重叠；引线只在这条带内连接。
        val rTickBase = rStarIn + 1.5f
        val tickMaxLen = tickUnit * 2.0f

        // ---- 黄道度刻度（函数化：星层之后再画一次，确保不被星圈盖住）----
        fun drawDegreeTicks() {
            for (deg in 0 until 360) {
                val a = angOfLon(if (eq) AstroMath.rightAscension(deg.toDouble()) else deg.toDouble())
                val len = when {
                    deg % 30 == 0 -> tickUnit * 2.0f   // 宫界长刻度
                    deg % 5 == 0 -> tickUnit * 1.35f   // 五度中刻度
                    else -> tickUnit * 0.8f            // 每度短刻度
                }
                drawLine(
                    Tick, pt(a, rTickBase), pt(a, rTickBase + len),
                    strokeWidth = when {
                        deg % 30 == 0 -> 1.6f
                        deg % 5 == 0 -> 1.15f
                        else -> 0.7f
                    },
                )
            }
        }
        drawDegreeTicks()

        // ---- 星曜层（避让 + 引线 + 星徽 + 文字 + 庙旺）----
        // 注意：此层在宫名/卦支之后绘制，避免宿环界线与宿名盖住星曜文字下缘；
        // 度刻度会在星层后再画一遍，保证刻度始终可见。
        fun drawStarLayer() {
            // 切向避让：角距不足则顺延，避免星曜互相叠压
            data class StarItem(val index: Int, val star: StarView, val angle: Double)
            val sortedStars = chart.stars.mapIndexed { i, s -> StarItem(i, s, angOfLon(s.longitude)) }
                .sortedBy { it.angle }
            // 每颗星预测量文字，圈半径要能完整包住文字（文字外围画圈线）
            val starLabelFs = fs(10)
            val labelStyle = TextStyle(fontSize = starLabelFs, fontWeight = FontWeight.Bold)
            val layouts = chart.stars.map { measurer.measure(it.label, labelStyle) }
            // 圈半径：取文字宽/高的一半再加内边距，保证文字不撑出圈
            val rawLabelRads = layouts.map { lay ->
                maxOf(starRad, lay.size.width / 2f + 4f, lay.size.height / 2f + 3f)
            }
            // 刻度带：内缘短刻度 + 引线落点；星圈内缘不得侵入此带
            val tickReserve = tickMaxLen + 4f
            val band = (rStarOut - rStarIn - tickReserve - 4f).coerceAtLeast(starRad * 2f)
            // 单侧最大半径：整圈直径不超过可用带宽，否则缩圈以免压住度刻度
            val maxAllowedR = (band / 2f).coerceAtLeast(starRad * 0.85f)
            val labelRads = rawLabelRads.map { it.coerceAtMost(maxAllowedR) }
            val maxLabelR = labelRads.maxOrNull() ?: starRad
            // 圈贴外缘；若仍可能压刻度则整体内移到安全中线
            val rStarCenterIdeal = rStarOut - maxLabelR - 2f
            val rStarCenterMin = rStarIn + tickReserve + maxLabelR
            val rStarCenter = maxOf(rStarCenterMin, minOf(rStarCenterIdeal, rStarOut - maxLabelR - 2f))
            val count = sortedStars.size
            // 最小角距按「圈 + 两侧辅助标记」算，避免切线方向的小字压到邻星
            val minSep = minOf(
                (maxLabelR * 2f + 28f) / rStarCenter.coerceAtLeast(1f),
                (2.0 * PI / count).toFloat() * 0.95f,
            )
            val adj = DoubleArray(count) { sortedStars[it].angle }
            val twoPi = 2.0 * PI

            // 正向贪心：逐个确保与前一个拉开 minSep
            for (i in 1 until count) {
                if (adj[i] - adj[i - 1] < minSep) adj[i] = adj[i - 1] + minSep
            }
            // 环形闭合：末尾若顶到起点（绕回），反向回推
            if (count > 1 && adj[count - 1] + minSep > adj[0] + twoPi) {
                adj[count - 1] = adj[0] + twoPi - minSep
                for (i in count - 2 downTo 0) {
                    if (adj[i + 1] - adj[i] < minSep) adj[i] = adj[i + 1] - minSep
                }
            }
            val adjMap = HashMap<Int, Double>(count)
            sortedStars.forEachIndexed { i, item -> adjMap[item.index] = adj[i] }

            // 引线 + 圈线 + 文字
            chart.stars.forEachIndexed { idx, star ->
                val realAng = angOfLon(star.longitude)
                val shownAng = adjMap[idx] ?: realAng   // 避让后的展示角
                val p = pt(shownAng, rStarCenter)
                val rad = labelRads.getOrElse(idx) { starRad }
                val style = planetStyle(star.key, Paper, Ink)
                val ringColor = if (style.badge) style.fill else Ink

                // ★ 引线：从真实黄道角度（内圈刻度）连到侧方错位的圈边，指明该星真实落点
                val pTick = pt(realAng, rTickBase + tickMaxLen * 0.62f)
                val dx = p.x - pTick.x
                val dy = p.y - pTick.y
                val dist = kotlin.math.hypot(dx, dy).coerceAtLeast(0.001f)
                // 线止于圈边（不穿进圈内），起点贴刻度
                val edge = Offset(p.x - dx / dist * rad, p.y - dy / dist * rad)
                drawLine(ringColor.copy(alpha = 0.65f), pTick, edge, strokeWidth = 1.1f, cap = StrokeCap.Round)
                // 真实落点小圆点
                drawCircle(ringColor, 2f, pTick)

                // 星曜文字外围的圈线：badge 星用彩色底+白圈线（配白字），
                // 非 badge 星用白底+深色圈线，避免小绿字在浅色盘面上发虚
                drawCircle(if (style.badge) style.fill else Paper, rad, p)
                drawCircle(
                    if (style.badge) Color.White else Ink,
                    rad, p, style = Stroke(1.6f),
                )

                val layout = measurer.measure(star.label, labelStyle.copy(color = style.text))
                drawText(
                    layout,
                    topLeft = Offset(p.x - layout.size.width / 2f, p.y - layout.size.height / 2f),
                )
                // 辅助标记只沿切线偏移，留在同一星带内，不越界压到刻度、宿名或宫名。
                val tx = (-sin(shownAng)).toFloat()
                val ty = (-cos(shownAng)).toFloat()
                if (star.retro) {
                    val rp = Offset(p.x + tx * (rad + 5f), p.y + ty * (rad + 5f))
                    drawCircle(Paper, 3.4f, rp)
                    drawCircle(Red, 2.2f, rp)
                } else if (star.motion in setOf("迟", "留", "伏")) {
                    val mLayout = measurer.measure(
                        star.motion,
                        TextStyle(fontSize = fs(6), color = Red, fontWeight = FontWeight.Bold),
                    )
                    val mp = Offset(p.x + tx * (rad + 7f), p.y + ty * (rad + 7f))
                    drawText(
                        mLayout,
                        topLeft = Offset(mp.x - mLayout.size.width / 2f, mp.y - mLayout.size.height / 2f),
                    )
                }
                chart.dignity[star.key]?.let { level ->
                    val dLayout = measurer.measure(
                        level,
                        TextStyle(fontSize = fs(6), color = SunGold, fontWeight = FontWeight.Bold),
                    )
                    val dp = Offset(p.x - tx * (rad + 7f), p.y - ty * (rad + 7f))
                    drawText(
                        dLayout,
                        topLeft = Offset(dp.x - dLayout.size.width / 2f, dp.y - dLayout.size.height / 2f),
                    )
                }
            }
        }

        // 6) 二十八宿（染色时加粗宿界，避免色块糊边）
        val xiuBorder = if (xiuColors != null) Ink else Soft
        val xiuBorderW = if (xiuColors != null) 1.8f else 1.3f
        for (idx in 0 until 28) {
            val start = XiuTable.startOf(idx, xiuZero, xiuFrame, eq, customXiu)
            val a0 = angOfLon(start)
            drawLine(xiuBorder, pt(a0, rXiuOut), pt(a0, rXiuIn), strokeWidth = xiuBorderW)
            val mid = start + XiuTable.widthAt(idx, xiuZero, xiuFrame, eq, customXiu) / 2.0
            val a = angOfLon(mid)
            val layout = measurer.measure(
                XiuTable.names()[idx],
            TextStyle(fontSize = ringFs(rXiuOut, rXiuIn, 12), color = Ink, fontWeight = FontWeight.Bold),
            )
            drawRadialText(layout, pt(a, (rXiuOut + rXiuIn) / 2f), a)
        }

        // 7) 十二宫名（疾厄、夫妻…）整词径向，不竖排
        for (i in 0 until 12) {
            val a = angOfLon(palaceStart(i) + 15.0)
            val palace = chart.palaces.firstOrNull { it.branch == MingGong.Branches[i] }
            val layout = measurer.measure(
                palace?.name.orEmpty(),
                TextStyle(fontSize = ringFs(rPalaceOut, rPalaceIn, 12), color = Ink, fontWeight = FontWeight.SemiBold),
            )
            drawRadialText(layout, pt(a, (rPalaceOut + rPalaceIn) / 2f), a)
        }

        // 8) 宫主+卦+支（月坤未…）整词径向，不竖排
        for (i in 0 until 12) {
            val a = angOfLon(palaceStart(i) + 15.0)
            val layout = measurer.measure(
                PalaceGuaZhi.label(i),
                TextStyle(fontSize = ringFs(rGuaOut, rGuaIn, 10), color = Ink, fontWeight = FontWeight.SemiBold),
            )
            drawRadialText(layout, pt(a, (rGuaOut + rGuaIn) / 2f), a)
        }

        // 星曜层：盖住宿名/宫名环线，但自身不侵入刻度带
        drawStarLayer()
        // 度刻度压在星层之上，避免引线/圆标挡住刻度
        drawDegreeTicks()

        // 9) 盘心立命
        val top = measurer.measure(
            chart.mingCenterTop,
            TextStyle(fontSize = fs(12), color = Ink, fontWeight = FontWeight.Bold),
        )
        val bottom = measurer.measure(
            chart.mingCenterBottom,
            TextStyle(fontSize = fs(12), color = AccentGreen, fontWeight = FontWeight.Bold),
        )
        drawText(top, topLeft = Offset(cx - top.size.width / 2f, cy - top.size.height - 2f))
        drawText(bottom, topLeft = Offset(cx - bottom.size.width / 2f, cy + 2f))
    }
}

private fun DrawScope.drawShenShaRing(
    measurer: androidx.compose.ui.text.TextMeasurer,
    byBranch: List<List<String>>,
    rOut: Float,
    rIn: Float,
    tickUnit: Float,
    ming: Int,
    angOfLon: (Double) -> Double,
    pt: (Double, Float) -> Offset,
    /** 宫 i 宫头经度（赤道制为赤经） */
    palaceStart: (Int) -> Double,
    fontScale: Float = 1f,
    textColor: Color,
) {
    // 每宫神煞过多时要截断，否则 15° 扇区内文字互相压叠
    val maxPerPalace = 1
    // 环的径向厚度决定竖排字号：厚度有限，字要小而清晰，且与相邻环留空隙
    val ringThickness = rOut - rIn
    for (i in 0 until 12) {
        val all = byBranch.getOrElse(i) { emptyList() }.filter { it.isNotBlank() }
        if (all.isEmpty()) continue
        val names = all.take(maxPerPalace)
        val extra = all.size - names.size
        val n = names.size + if (extra > 0) 1 else 0
        val aCenter = angOfLon(palaceStart(i) + 15.0)

        // 字号：竖排 2 字 + 上下留白，字高≈厚度的 1/3.4；上限收紧避免大屏过粗压环
        val baseSp = (ringThickness / 3.1f / density).coerceIn(5f, 9f) * fontScale
        val fontSize = baseSp.sp
        val step = fontSize.toPx() * 1.05f
        val rMid = (rOut + rIn) / 2f
        val half = (15.0 - 2.5) * PI / 180.0
        names.forEachIndexed { k, name ->
            val frac = (k + 0.5f) / n
            val a = aCenter - half + frac * (2.0 * half)
            drawRadialStacked(
                measurer, name, a, rMid,
                fontSize = fontSize, color = textColor, weight = FontWeight.SemiBold, pt,
                maxOuterR = rOut, minInnerR = rIn, stepPx = step,
            )
        }
        if (extra > 0) {
            val frac = (names.size + 0.5f) / n
            val a = aCenter - half + frac * (2.0 * half)
            val layout = measurer.measure("·", TextStyle(fontSize = fontSize, color = textColor))
            drawRadialText(layout, pt(a, rMid), a)
        }
    }
}

/**
 * 多字沿半径竖排：每个字始终正立，首字放在屏幕上方那一端，保证从上往下正序读。
 */
private fun DrawScope.drawRadialStacked(
    measurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    ang: Double,
    rMid: Float,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: Color,
    weight: FontWeight,
    pt: (Double, Float) -> Offset,
    /** 堆叠最外字允许到达的最大半径，防止长名溢出所在环 */
    maxOuterR: Float = Float.MAX_VALUE,
    /** 堆叠最内字允许到达的最小半径，防止压进相邻环 */
    minInnerR: Float = 0f,
    /** 竖排字间距；不传则按字号推导 */
    stepPx: Float = 0f,
) {
    if (text.isEmpty()) return
    val chars = text.toList()
    val step = if (stepPx > 0f) stepPx else fontSize.toPx() * 1.2f
    val halfText = fontSize.toPx() / 2f
    val spanHalf = (chars.size - 1) * step / 2f
    val centerR = rMid.coerceIn(minInnerR + halfText + spanHalf, maxOuterR - halfText - spanHalf)
    // 直接用两端点的屏幕坐标判断首字位置，避免角度符号约定出错：
    // 竖直方向时取更靠上的端点，水平方向时取更靠左的端点。
    val outerPt = pt(ang, centerR + spanHalf)
    val innerPt = pt(ang, centerR - spanHalf)
    val firstOuter = if (kotlin.math.abs(outerPt.y - innerPt.y) > kotlin.math.abs(outerPt.x - innerPt.x)) {
        outerPt.y < innerPt.y
    } else {
        outerPt.x < innerPt.x
    }
    val rFirst = centerR + if (firstOuter) spanHalf else -spanHalf
    val dir = if (firstOuter) -1f else 1f
    chars.forEachIndexed { i, ch ->
        val layout = measurer.measure(
            ch.toString(),
            TextStyle(fontSize = fontSize, color = color, fontWeight = weight),
        )
        val c = pt(ang, rFirst + i * step * dir)
        drawText(layout, topLeft = Offset(c.x - layout.size.width / 2f, c.y - layout.size.height / 2f))
    }
}

private fun DrawScope.drawRadialText(
    layout: TextLayoutResult,
    center: Offset,
    ang: Double,
) {
    // 横排词贴圆弧：字头朝外；下半圈翻转 180° 避免整词倒立
    var deg = (-ang * 180.0 / kotlin.math.PI).toFloat() + 90f
    val n = ((deg % 360f) + 360f) % 360f
    if (n > 90f && n < 270f) deg += 180f
    rotate(degrees = deg, pivot = center) {
        drawText(
            layout,
            topLeft = Offset(
                center.x - layout.size.width / 2f,
                center.y - layout.size.height / 2f,
            ),
        )
    }
}

/** 立命点（命宫宫头）在正下；返回宫中心角。 */
private fun branchScreenAngle(branchIndex: Int, mingIndex: Int): Double {
    val stepsClockwise = (branchIndex - mingIndex + 12) % 12
    return -PI / 2 - PI / 12 - stepsClockwise * (PI * 2 / 12)
}

/**
 * 黄经（或赤经）→屏幕角：宫界连续、整体单调（经度增 = 逆时针）。
 *
 * 旧实现宫内度数沿顺时针走（`- within`），与支序的顺时针排布方向相反，
 * 每跨 30° 宫界角度折返 60°，跨宫界的宿（如虚宿）被折叠画到邻格上，
 * 造成「牛危之间空格无字」等错位。现改为宫内度数同为逆时针，与宫序一致。
 *
 * 赤道制（[equatorial]=true）：宫界为恒星宫界黄经转赤经，宫宽不再均等，
 * 段内按赤经比例插值到该宫的 30° 屏幕弧段。
 */
private fun lonScreenAngle(
    lon: Double,
    mingIndex: Int,
    equatorial: Boolean = false,
    zodiacOffset: Double = 0.0,
): Double {
    val n = ((lon % 360.0) + 360.0) % 360.0
    if (!equatorial) {
        val sign = (n / 30.0).toInt() % 12
        val branchIdx = (10 - sign + 12) % 12
        val within = (n % 30.0) / 30.0
        return branchScreenAngle(branchIdx, mingIndex) + PI / 12 + within * (PI * 2 / 12)
    }
    // 赤道制：宫界 = 恒星宫界黄经转赤经，按黄经符号升序遍历（支序与黄经方向相反）
    for (s in 0 until 12) {
        val start = AstroMath.rightAscension(AstroMath.norm360(s * 30.0 + zodiacOffset))
        val nextSign = (s + 1) % 12
        val next = AstroMath.rightAscension(AstroMath.norm360(nextSign * 30.0 + zodiacOffset)) +
            if (nextSign == 0) 360.0 else 0.0
        val width = next - start
        val delta = ((n - start) % 360.0 + 360.0) % 360.0
        if (delta < width) {
            val frac = delta / width
            val branchIdx = (10 - s + 12) % 12
            return branchScreenAngle(branchIdx, mingIndex) + PI / 12 + frac * (PI * 2 / 12)
        }
    }
    // 兜底
    return branchScreenAngle(0, mingIndex) + PI / 12
}

/** 屏幕角从 a0 到 a1 的短弧增量，范围 (-π, π] */
private fun shortDelta(a0: Double, a1: Double): Double {
    var d = a1 - a0
    while (d > PI) d -= PI * 2
    while (d <= -PI) d += PI * 2
    return d
}

private data class PlanetDraw(val badge: Boolean, val fill: Color, val text: Color)

private fun planetStyle(key: String, paper: Color, neutralText: Color): PlanetDraw = when (key) {
    "水" -> PlanetDraw(true, MercuryMag, Color.White)
    "月" -> PlanetDraw(true, MoonTeal, Color.White)
    "日" -> PlanetDraw(true, SunGold, Color(0xFF3E2723))
    "土" -> PlanetDraw(true, Red, Color.White)
    "火" -> PlanetDraw(true, Color(0xFFE57373), Color.White)
    "木" -> PlanetDraw(false, paper, neutralText)
    "金" -> PlanetDraw(false, paper, neutralText)
    "罗", "计" -> PlanetDraw(true, Color(0xFF5D4037), Color.White)
    "孛", "炁" -> PlanetDraw(false, paper, neutralText)
    else -> PlanetDraw(false, paper, neutralText)
}
