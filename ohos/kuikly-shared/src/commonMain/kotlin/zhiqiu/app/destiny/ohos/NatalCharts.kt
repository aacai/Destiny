package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.qizheng.QizhengChart
import kotlin.math.round

internal enum class ChartKind(val title: String, val code: String) {
    Bazi("八字", "bazi"), Ziwei("紫微斗数", "ziwei"), Planets("七政四余", "qizheng")
}

private fun Double.degrees() = "${round(this * 100) / 100}°"

@Composable
internal fun ChartCard(title: String, text: String) {
    DestinyCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = DestinyTheme.accent, fontSize = 17.sp)
            Text(text, color = DestinyTheme.ink, fontSize = 15.sp, lineHeight = 24.sp)
        }
    }
}

@Composable
internal fun PlanetsChart(chart: QizhengChart, dark: Boolean) {
    with(chart) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                zhiqiu.qizheng.ui.QizhengWheel(chart, maxWidth, darkTheme = dark, enableZoom = true)
            }
            ChartCard("$panZhi · $mingLabel", "$solarLabel\n$lunarLabel\n$baziLabel\n$termLabel")
            ChartCard("七政四余 · 宿度", stars.joinToString("\n") {
                "${it.label}   ${it.branch}宫   ${it.xiu} ${it.xiuDegree.degrees()}   ${it.motion}   ${it.longitude.degrees()}"
            })
            ChartCard("十二宫", palaces.joinToString("\n") { palace ->
                "${palace.name}  ${palace.branch}    " + stars.filter { it.branch == palace.branch }.joinToString(" ") { it.label }
            })
            ChartCard("限运", "大限  ${limits.daXian}\n太岁  ${limits.taiSui}\n小限  ${limits.xiaoXian}\n月限  ${limits.yueXian}")
            if (aspects.isNotEmpty()) ChartCard("相位", aspects.joinToString("\n") { "${it.a} · ${it.b}   ${it.kind}  ${it.orb.degrees()}" })
            val hits = patterns.filter { it.hit }
            if (hits.isNotEmpty()) ChartCard("星格", hits.joinToString("\n") { "${it.name}  ${it.detail}" })
        }
    }
}
