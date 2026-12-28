package zhiqiu.meihua.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import zhiqiu.app.destiny.oinkcompat.HorizontalDivider
import zhiqiu.app.destiny.oinkcompat.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zhiqiu.meihua.MeiHuaChart

/** 结果页五卦：本 / 变 / 互 / 错 / 综 */
private enum class GuaKind(val label: String) {
    BEN("本"),
    BIAN("变"),
    HU("互"),
    CUO("错"),
    ZONG("综"),
}

@Composable
internal fun ResultBoard(chart: MeiHuaChart, expandTrace: Boolean, onToggleTrace: () -> Unit) {
    var selected by remember(chart) { mutableStateOf(GuaKind.BEN) }

    SectionCard("取数算式") {
        Text(
            if (expandTrace) "收起明细 ▴" else "展开明细 ▾",
            color = MhTheme.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onToggleTrace),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(chart.trace.summary, color = MhTheme.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        if (expandTrace) {
            Spacer(modifier = Modifier.height(8.dp))
            chart.trace.lines.forEach { line ->
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    Text(line.title, color = MhTheme.muted, fontSize = 12.sp, modifier = Modifier.width(64.dp))
                    Text(line.detail, color = MhTheme.ink, fontSize = 12.sp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))

    // 一区五卦：点选下方出详情
    SectionCard("卦象") {
        Text(
            "${chart.movingYaoName}动　上${chart.upper.label}下${chart.lower.label}",
            color = MhTheme.muted,
            fontSize = 12.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GuaKind.entries.forEach { kind ->
                GuaPickCell(
                    kind = kind,
                    chart = chart,
                    selected = selected == kind,
                    onClick = { selected = kind },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MhTheme.line)
        Spacer(modifier = Modifier.height(12.dp))
        GuaDetailPane(kind = selected, chart = chart)
    }

    val cheng = chart.chengGuaShu
    val yingQi = chart.yingQiDays
    if (cheng != null && yingQi != null) {
        Spacer(modifier = Modifier.height(12.dp))
        SectionCard("端法应期") {
            Text(
                "成卦之数 $cheng　${chart.posture?.label.orEmpty()} → ${formatDays(yingQi)} 日",
                color = MhTheme.ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun GuaPickCell(
    kind: GuaKind,
    chart: MeiHuaChart,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val entry = chart.entryOf(kind)
    val stroke = if (selected) MhTheme.accent else MhTheme.line
    val bg = if (selected) MhTheme.panel else MhTheme.card
    Column(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.5.dp, stroke, RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            kind.label,
            color = if (selected) MhTheme.accent else MhTheme.muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CompactYaoColumn(
            bits = entry.bitsBottomUp,
            moving = if (kind == GuaKind.BEN || kind == GuaKind.BIAN) chart.movingYao else -1,
            markChanged = kind == GuaKind.BIAN,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            entry.fullName,
            color = MhTheme.ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun GuaDetailPane(kind: GuaKind, chart: MeiHuaChart) {
    val entry = chart.entryOf(kind)
    val text = chart.textOf(kind)
    val tone = MhTheme.tone(chart.relation.auspicious)

    Text(
        "${kind.label}卦 · ${entry.fullName}",
        color = MhTheme.ink,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        "上${entry.upper.label}　下${entry.lower.label}",
        color = MhTheme.muted,
        fontSize = 12.sp,
    )
    Spacer(modifier = Modifier.height(10.dp))
    YaoColumn(
        bits = entry.bitsBottomUp,
        moving = if (kind == GuaKind.BEN || kind == GuaKind.BIAN) chart.movingYao else -1,
        markChanged = kind == GuaKind.BIAN,
    )

    when (kind) {
        GuaKind.BEN -> {
            Spacer(modifier = Modifier.height(12.dp))
            Text("体用", color = MhTheme.muted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Meta("体", "${chart.ti.label}·${chart.ti.element.label}（${chart.tiWang.label}）")
                Meta("用", "${chart.yong.label}·${chart.yong.element.label}（${chart.yongWang.label}）")
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(chart.relation.label, color = tone, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(chart.relation.verdict, color = tone, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            XiangBlock("体·${chart.ti.label}", chart.tiXiang.nature, chart.tiXiang.images)
            Spacer(modifier = Modifier.height(8.dp))
            XiangBlock("用·${chart.yong.label}", chart.yongXiang.nature, chart.yongXiang.images)
        }
        GuaKind.BIAN -> {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "变后用=${chart.bianYong.label}（${chart.bianRelation.label}）· ${chart.changeSummary}",
                color = MhTheme.ink,
                fontSize = 13.sp,
            )
        }
        GuaKind.HU -> {
            Spacer(modifier = Modifier.height(12.dp))
            if (chart.huFromBian) {
                Text("乾坤无互，已取变卦之互", color = MhTheme.moving, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                "上互${chart.hu.upper.label}　下互${chart.hu.lower.label}　体互${chart.tiHu.label}　用互${chart.yongHu.label}",
                color = MhTheme.ink,
                fontSize = 13.sp,
            )
        }
        GuaKind.CUO -> {
            Spacer(modifier = Modifier.height(12.dp))
            Text("错卦：本卦六爻阴阳皆反", color = MhTheme.muted, fontSize = 12.sp)
        }
        GuaKind.ZONG -> {
            Spacer(modifier = Modifier.height(12.dp))
            Text("综卦：本卦上下颠倒", color = MhTheme.muted, fontSize = 12.sp)
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text("卦辞", color = MhTheme.muted, fontSize = 11.sp)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text.guaCi, color = MhTheme.ink, fontSize = 13.sp)
    if (kind == GuaKind.BEN || kind == GuaKind.BIAN) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(if (kind == GuaKind.BEN) "动爻爻辞" else "对应爻辞", color = MhTheme.muted, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text.yaoCi.getOrNull(chart.movingYao - 1).orEmpty(),
            color = if (kind == GuaKind.BEN) MhTheme.moving else MhTheme.ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun MeiHuaChart.entryOf(kind: GuaKind) = when (kind) {
    GuaKind.BEN -> ben
    GuaKind.BIAN -> bian
    GuaKind.HU -> hu
    GuaKind.CUO -> cuo
    GuaKind.ZONG -> zong
}

private fun MeiHuaChart.textOf(kind: GuaKind) = when (kind) {
    GuaKind.BEN -> benText
    GuaKind.BIAN -> bianText
    GuaKind.HU -> huText
    GuaKind.CUO -> cuoText
    GuaKind.ZONG -> zongText
}

/** 爻画总宽；阴爻中间留缝，两段等宽。 */
private val YaoBarWidth = 120.dp
private val YaoBarHeight = 9.dp
private val YaoGap = 12.dp
private val CompactYaoBarWidth = 36.dp
private val CompactYaoBarHeight = 4.dp
private val CompactYaoGap = 4.dp

/** 五卦选择格用的迷你六爻（无序号）。 */
@Composable
private fun CompactYaoColumn(
    bits: List<Int>,
    moving: Int,
    markChanged: Boolean = false,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (pos in 6 downTo 1) {
            val yang = bits[pos - 1] == 1
            val isMoving = pos == moving
            val stroke = when {
                isMoving && markChanged -> MhTheme.moving
                isMoving -> MhTheme.moving
                else -> MhTheme.ink
            }
            MeiHuaYaoGlyph(
                yang = yang,
                color = stroke,
                barWidth = CompactYaoBarWidth,
                barHeight = CompactYaoBarHeight,
                gap = CompactYaoGap,
            )
        }
    }
}

/**
 * 六爻列：上→初。
 * 阳爻一横实线；阴爻两段中空（不再用「整条挖白块」）。
 * 动爻用 ○（阳）/ ×（阴），变卦同位标「变」。
 */
@Composable
private fun YaoColumn(
    bits: List<Int>,
    moving: Int,
    markChanged: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        for (pos in 6 downTo 1) {
            val yang = bits[pos - 1] == 1
            val isMoving = pos == moving
            val stroke = if (isMoving) MhTheme.moving else MhTheme.ink
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    when (pos) {
                        1 -> "初"
                        6 -> "上"
                        else -> "$pos"
                    },
                    color = MhTheme.muted,
                    fontSize = 12.sp,
                    modifier = Modifier.width(28.dp),
                )
                MeiHuaYaoGlyph(yang = yang, color = stroke)
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier.width(28.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    when {
                        isMoving && markChanged -> Text(
                            "变",
                            color = MhTheme.moving,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        isMoving && yang -> Box(
                            Modifier
                                .size(12.dp)
                                .border(1.6.dp, MhTheme.moving, CircleShape),
                        )
                        isMoving && !yang -> Text(
                            "×",
                            color = MhTheme.moving,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

/** 单爻：阳一横，阴两截。 */
@Composable
private fun MeiHuaYaoGlyph(
    yang: Boolean,
    color: Color,
    barWidth: Dp = YaoBarWidth,
    barHeight: Dp = YaoBarHeight,
    gap: Dp = YaoGap,
) {
    if (yang) {
        Box(
            modifier = Modifier
                .width(barWidth)
                .height(barHeight)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    } else {
        val seg = (barWidth - gap) / 2
        Row(
            modifier = Modifier.width(barWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(seg)
                    .height(barHeight)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
            Box(
                modifier = Modifier
                    .width(seg)
                    .height(barHeight)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}

@Composable
private fun XiangBlock(title: String, nature: String, images: List<String>) {
    Text("$title（$nature）", color = MhTheme.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(4.dp))
    Text(images.joinToString("、"), color = MhTheme.muted, fontSize = 12.sp)
}

@Composable
internal fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MhTheme.card)
            .border(1.dp, MhTheme.line, RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Text(title, color = MhTheme.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun Meta(label: String, value: String) {
    Column {
        Text(label, color = MhTheme.muted, fontSize = 11.sp)
        Text(value, color = MhTheme.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatDays(days: Double): String =
    if (days == days.toLong().toDouble()) days.toLong().toString() else days.toString()
