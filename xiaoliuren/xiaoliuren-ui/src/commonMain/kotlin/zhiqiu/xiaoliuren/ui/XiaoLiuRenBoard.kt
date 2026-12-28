package zhiqiu.xiaoliuren.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import zhiqiu.app.destiny.oinkcompat.HorizontalDivider
import zhiqiu.app.destiny.oinkcompat.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zhiqiu.xiaoliuren.Palace
import zhiqiu.xiaoliuren.XiaoLiuRenChart

@Composable
internal fun VerdictCard(chart: XiaoLiuRenChart) {
    val p = chart.palace
    val tone = XlrTheme.palaceColor(p.luck.auspicious)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(XlrTheme.card)
            .border(1.dp, tone.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("落宫", color = XlrTheme.muted, fontSize = 12.sp, modifier = Modifier.width(40.dp))
            Text(p.label, color = tone, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(10.dp))
            Tag(p.luck.label, tone)
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = XlrTheme.line, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Meta("五行", p.wuxing)
            Meta("六神", p.beast)
            Meta("方位", p.direction)
            Meta("谋事", p.matterNumbers)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("状态", color = XlrTheme.muted, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(p.state, color = XlrTheme.ink, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Text("倪师断", color = XlrTheme.muted, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(p.niMaster, color = tone, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(12.dp))
        Text("断曰", color = XlrTheme.muted, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        p.poem.forEach { line ->
            Text(line, color = XlrTheme.ink, fontSize = 13.sp, modifier = Modifier.padding(bottom = 2.dp))
        }
    }
}

/** 三指六宫：食指、中指、无名指各两节，指尖在上、指根在下，食指根起大安顺时针一周。 */
@Composable
internal fun HandBoard(chart: XiaoLiuRenChart) {
    val fingers = listOf(
        Finger("食指", tip = Palace.LIU_LIAN, root = Palace.DA_AN),
        Finger("中指", tip = Palace.SU_XI, root = Palace.KONG_WANG),
        Finger("无名指", tip = Palace.CHI_KOU, root = Palace.XIAO_JI),
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            fingers.forEach { finger ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Slot(finger.tip, chart, TIP_SHAPE)
                    Spacer(modifier = Modifier.height(3.dp))
                    Slot(finger.root, chart, ROOT_SHAPE)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(XlrTheme.line.copy(alpha = 0.6f)),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            fingers.forEach { finger ->
                Text(
                    finger.name,
                    color = XlrTheme.muted,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private class Finger(val name: String, val tip: Palace, val root: Palace)

private val TIP_SHAPE = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
private val ROOT_SHAPE = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
internal val ORDER_MARKS = listOf("①", "②", "③", "④", "⑤", "⑥")

@Composable
private fun Slot(palace: Palace, chart: XiaoLiuRenChart, shape: RoundedCornerShape) {
    val tone = XlrTheme.palaceColor(palace.luck.auspicious)
    val landed = palace == chart.hourPalace
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (landed) tone.copy(alpha = 0.22f) else XlrTheme.panel)
            .border(
                width = if (landed) 2.dp else 1.dp,
                color = if (landed) tone else XlrTheme.line,
                shape = shape,
            )
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "${ORDER_MARKS[palace.ordinal]} ${palace.label}",
            color = if (landed) tone else XlrTheme.ink,
            fontSize = 15.sp,
            fontWeight = if (landed) FontWeight.Bold else FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text("${palace.wuxing}·${palace.beast}", color = XlrTheme.muted, fontSize = 10.sp)
    }
}

@Composable
internal fun Tag(text: String, tone: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(tone.copy(alpha = 0.12f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(text, color = tone, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun Meta(label: String, value: String) {
    Column {
        Text(label, color = XlrTheme.muted, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = XlrTheme.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
