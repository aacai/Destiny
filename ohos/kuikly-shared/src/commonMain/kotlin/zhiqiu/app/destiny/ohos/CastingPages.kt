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
