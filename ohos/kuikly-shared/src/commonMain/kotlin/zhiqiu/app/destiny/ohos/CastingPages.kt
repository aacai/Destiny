package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.clickable
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.foundation.lazy.LazyColumn
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.text.font.FontWeight
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import kotlin.math.abs
import kotlin.random.Random
import zhiqiu.app.destiny.ui.components.*
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.liuyao.*
import zhiqiu.yangzhai.*

internal abstract class CastingPage(private val title: String) : ComposePage() {
    protected var result by mutableStateOf("")
    protected fun now(): JSONObject {
        val time = acquireModule<KRTymeModule>(KRTymeModule.MODULE_NAME).calendarInfo(JSONObject())
        return requireNotNull(time?.takeIf { it.optString("solar").isNotBlank() }) { "无法读取当前历法" }
    }

    protected fun compute(block: () -> String) {
        result = try { block() } catch (e: Exception) { e.message ?: "请检查输入" }
    }

    @Composable
    override fun Screen() {
        Header(title)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Panel { Inputs() } }
            if (result.isNotEmpty()) item {
                Panel {
                    result.split("\n\n").forEachIndexed { index, section ->
                        Text(section, color = if (index == 0) DestinyTheme.accent else DestinyTheme.ink,
                            fontSize = if (index == 0) 18.sp else 15.sp, lineHeight = 24.sp)
                    }
                }
            }
        }
    }

    @Composable
    protected abstract fun Inputs()
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    DestinyCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun Submit(label: String, run: () -> Unit) {
    DestinyChip(label, true, Modifier.fillMaxWidth().height(44.dp), onClick = run)
}

internal abstract class NumberPage<T : Any>(title: String, private val labels: List<String>) : CastingPage(title) {
    protected abstract fun cast(numbers: List<Int>, time: JSONObject?): T
    @Composable protected abstract fun Board(chart: T)

    @Composable
    override fun Inputs() {
        var pan by remember { mutableStateOf<T?>(null) }
        var values by remember { mutableStateOf(labels.map { "" }) }
        pan?.let {
            Action("重新起卦") { pan = null }
            Board(it)
            return
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.forEachIndexed { i, label ->
                Column(Modifier.weight(1f)) {
                    Text(label, color = DestinyTheme.muted, fontSize = 13.sp)
                    DestinyInputField(values[i], { next ->
                        if (next.length <= 4 && next.all { it.isDigit() }) {
                            values = values.mapIndexed { j, old -> if (i == j) next else old }
                            result = ""
                        }
                    })
                }
            }
        }
        Submit("报数起卦") {
            compute { pan = cast(values.map { it.toIntOrNull() ?: error("请填齐数字") }, null); "" }
        }
        DestinyChip("按当前时间起卦", false, Modifier.fillMaxWidth().height(44.dp)) {
            compute { pan = cast(emptyList(), now()); "" }
        }
    }
}

@Page("destiny_xlr")
internal class MinorRenPage : NumberPage<zhiqiu.xiaoliuren.XiaoLiuRenChart>("小六壬", listOf("第一数", "第二数", "第三数")) {
    override fun cast(numbers: List<Int>, time: JSONObject?): zhiqiu.xiaoliuren.XiaoLiuRenChart {
        return if (time == null) zhiqiu.xiaoliuren.castCounts(numbers[0], numbers[1], numbers[2])
        else with(time) {
            val month = optInt("lunarMonth")
            zhiqiu.xiaoliuren.cast(abs(month), optInt("lunarDay"), optInt("hourBranch"), month < 0, optString("solar"))
        }
    }

    @Composable
    override fun Board(chart: zhiqiu.xiaoliuren.XiaoLiuRenChart) {
        zhiqiu.xiaoliuren.ui.XlrThemeProvider(dark) {
            zhiqiu.xiaoliuren.ui.VerdictCard(chart)
            zhiqiu.xiaoliuren.ui.HandBoard(chart)
            Text(chart.castText, color = DestinyTheme.ink)
            Text(chart.steps.joinToString("\n") { "${it.title}    ${it.start.label} 起 ${it.count} → ${it.land.label}" }, color = DestinyTheme.muted)
            Text(chart.palace.poem.joinToString("\n"), color = DestinyTheme.ink)
        }
    }
}

@Page("destiny_meihua")
internal class PlumPage : NumberPage<zhiqiu.meihua.MeiHuaChart>("梅花易数", listOf("上数", "下数")) {
    override fun cast(numbers: List<Int>, time: JSONObject?): zhiqiu.meihua.MeiHuaChart {
        return if (time == null) zhiqiu.meihua.castFromNumbers(numbers[0], numbers[1])
        else with(time) {
            val month = optInt("lunarMonth")
            zhiqiu.meihua.castFromLunar(optInt("yearBranch") + 1, abs(month), optInt("lunarDay"),
                optInt("hourBranch") + 1, month < 0, solarText = optString("solar"))
        }
    }

    @Composable
    override fun Board(chart: zhiqiu.meihua.MeiHuaChart) {
        var expanded by remember(chart) { mutableStateOf(false) }
        zhiqiu.meihua.ui.MhThemeProvider(dark) {
            zhiqiu.meihua.ui.ResultBoard(chart, expanded) { expanded = !expanded }
        }
    }
}

@Page("destiny_house")
internal class HousePage : CastingPage("阳宅 · 八宅命卦") {
    @Composable
    override fun Inputs() {
        var year by remember { mutableStateOf("") }
        var sex by remember { mutableStateOf(Gender.男) }
        DestinyInputField(year, { year = it; result = "" }, placeholder = "出生年份（1900–2099）")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Gender.entries.forEach { g ->
                DestinyChip(g.name, sex == g, Modifier.weight(1f)) { sex = g; result = "" }
            }
        }
        Submit("推算命卦") {
            compute {
                val y = year.toIntOrNull()?.takeIf { it in 1900..2099 } ?: error("请输入 1900–2099 年")
                val gua = calculateMingGua(y, sex)
                val map = FORTUNE_MAP.getValue(gua.trigram.key)
                "${gua.trigram.symbol} ${gua.trigram.key}命 · ${gua.group.label}\n\n" +
                    TRIGRAMS.joinToString("\n") { "${it.direction}    ${it.key}    ${map.getValue(it.key).label}" }
            }
        }
    }
}

@Page("destiny_liuyao")
internal class SixLinesPage : CastingPage("六爻") {
    @Composable
    override fun Inputs() {
        var lines by remember { mutableStateOf(List(6) { YaoKind.SHAO_YANG }) }
        var pan by remember { mutableStateOf<LiuYaoChart?>(null) }
        pan?.let { chart ->
            Action("重新选爻") { pan = null }
            Text(chart.dayInfo.dateTimeLabel + "  " + chart.dayInfo.dayLabel + "日", color = DestinyTheme.muted)
            zhiqiu.liuyao.ui.PanThemeProvider(dark) { zhiqiu.liuyao.ui.ChartCard(chart) }
            Text(zhouyiOf(chart.original.entry).guaCi, color = DestinyTheme.ink)
            return
        }
        Text("从初爻至上爻依次选择", color = DestinyTheme.muted)
        lines.forEachIndexed { index, kind ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(yaoPlaceName(index + 1), color = DestinyTheme.ink, modifier = Modifier.padding(top = 5.dp))
                YaoKind.entries.forEach { option ->
                    DestinyChip(option.label, option == kind, Modifier.weight(1f)) {
                        lines = lines.mapIndexed { i, old -> if (i == index) option else old }
                        result = ""
                    }
                }
            }
        }
        Action("三枚铜钱模拟摇卦") {
            lines = List(6) {
                when (List(3) { Random.nextInt(2) }.sum()) {
                    0 -> YaoKind.LAO_YIN
                    1 -> YaoKind.SHAO_YANG
                    2 -> YaoKind.SHAO_YIN
                    else -> YaoKind.LAO_YANG
                }
            }
            result = ""
        }
        Submit("装卦") {
            compute {
                pan = requireNotNull(buildChart(lines, now().dayInfo()))
                ""
            }
        }
    }
}

private fun JSONObject.dayInfo(): DayInfo {
    val date = optString("solar").split("-", " ", ":").map { it.toInt() }
    val pillars = requireNotNull(optJSONArray("pillars"))
    fun pillar(i: Int) = requireNotNull(pillars.optString(i)) { "四柱数据不完整" }
    fun stem(i: Int) = stemOf(pillar(i).take(1))
    fun branch(i: Int) = branchOf(pillar(i).takeLast(1))
    return DayInfo(date[0], date[1], date[2], date[3], date[4],
        stem(0), branch(0), stem(1), branch(1), stem(2), branch(2), stem(3), branch(3),
        pillar(0), pillar(1), pillar(2), pillar(3),
        xunKongOf(stem(2), branch(2)), optString("lunar"), optString("week"))
}

@Page("destiny_qimen")
internal class QimenPage : CastingPage("奇门遁甲") {
    private var chart by mutableStateOf<zhiqiu.qimen.QimenChart?>(null)

    @Composable
    override fun Inputs() {
        Text("当前时间 · 拆补法 · 子初换日", color = DestinyTheme.muted)
        zhiqiu.qimen.PlateKind.entries.forEach { plate ->
            Submit(if (plate == zhiqiu.qimen.PlateKind.Zhuan) "转盘起局" else "飞盘起局") {
                chart = null
                compute {
                    val t = now().optString("solar").split("-", " ", ":").map { it.toInt() }
                    chart = zhiqiu.qimen.cast(t[0], t[1], t[2], t[3], t[4], plate)
                    ""
                }
            }
        }
        chart?.let { pan ->
            var selected by remember(pan) { mutableStateOf<zhiqiu.qimen.Palace?>(null) }
            Text("${pan.solarText}  ${pan.termName} · ${if (pan.dun == zhiqiu.qimen.Dun.Yang) "阳遁" else "阴遁"}${pan.ju}局", color = DestinyTheme.accent)
            Text("值符  ${pan.zhiFu.label}    值使  ${pan.zhiShi.full}", color = DestinyTheme.ink)
            zhiqiu.qimen.ui.QimenThemeProvider(dark) {
                zhiqiu.qimen.ui.QimenBoard(pan, selected) { selected = if (selected == it) null else it }
            }
        }
    }
}

@Page("destiny_yijing")
internal class YijingPage : ComposePage() {
    @Composable
    override fun Screen() {
        var search by remember { mutableStateOf("") }
        var selected by remember { mutableStateOf<HexagramEntry?>(null) }
        Header("周易六十四卦")
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { DestinyInputField(search, { search = it; selected = null }, placeholder = "按卦名查找") }
            HEXAGRAM_CATALOG.filter { it.fullName.contains(search.trim()) }.forEach { entry ->
                item(key = entry.bitsKey) {
                    Panel {
                        val expanded = selected == entry
                        Text(entry.fullName + if (expanded) "    −" else "    ＋",
                            Modifier.fillMaxWidth().clickable { selected = if (expanded) null else entry }.padding(6.dp),
                            color = DestinyTheme.ink, fontWeight = FontWeight.SemiBold)
                        if (expanded) {
                            val text = zhouyiOf(entry)
                            val yi = zhouyiTranslationOf(entry)
                            Text(text.guaCi, color = DestinyTheme.ink)
                            Text(yi.guaYi, color = DestinyTheme.muted)
                            text.yaoCi.forEachIndexed { i, line ->
                                Text(yaoName(i + 1, entry.bitsBottomUp[i] == 1) + "  " + line, color = DestinyTheme.ink)
                                Text(yi.yaoYi[i], color = DestinyTheme.muted)
                            }
                            text.yongCi?.let { Text(it, color = DestinyTheme.ink) }
                        }
                    }
                }
            }
        }
    }
}
