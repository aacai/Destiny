package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.lazy.rememberLazyListState
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.app.destiny.ui.*
import zhiqiu.app.destiny.ui.theme.DestinyTheme

@Page("destiny_home")
internal class DestinyHomePager : ComposePage() {
    private var calendar by mutableStateOf("")

    private var archive by mutableStateOf(false)
    private val records by lazy { ArchiveState(acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)) }

    override fun pageDidAppear() {
        super.pageDidAppear()
        if (archive) records.reload()
        val info = acquireModule<KRTymeModule>(KRTymeModule.MODULE_NAME).calendarInfo(JSONObject()) ?: return
        calendar = listOf("solar", "lunar", "term", "sixtyCycle")
            .map { info.optString(it) }.filter { it.isNotBlank() }.joinToString(" · ")
    }

    @Composable
    override fun Screen() {
        val featureScroll = rememberLazyListState()
        val archiveScroll = rememberLazyListState()
        Header(if (archive) "存档" else "功能", back = false) {
            if (archive) {
                Action("新建") { openDestinyPage("destiny_bazi") }
            } else {
                Action(if (dark) "日间" else "夜间") { toggleTheme() }
                Action("设置") { openDestinyPage("destiny_settings") }
            }
        }
        Box(Modifier.fillMaxSize()) {
            if (archive) {
                records.Content(archiveScroll) { rec ->
                    val page = when (rec.optString("caseType")) {
                        "liuyao" -> "destiny_liuyao_view"
                        "meihua" -> "destiny_meihua_view"
                        "xiaoliuren" -> "destiny_xlr_view"
                        "qimen" -> "destiny_qimen_view"
                        else -> "destiny_bazi"
                    }
                    openDestinyPage(page, JSONObject().put("record", rec.toString()))
                }
            } else {
                FeatureContent(
                    sections = listOf(
                        FeatureSection("开始起卦", listOf(
                            FeatureAction("六爻") { openDestinyPage("destiny_liuyao") },
                            FeatureAction("小六壬") { openDestinyPage("destiny_xlr") },
                            FeatureAction("梅花易数") { openDestinyPage("destiny_meihua") },
                            FeatureAction("奇门遁甲") { openDestinyPage("destiny_qimen") },
                        )),
                        FeatureSection("命盘", listOf(
                            FeatureAction("紫微斗数") { openDestinyPage("destiny_bazi", JSONObject().put("kind", "ziwei")) },
                            FeatureAction("七政四余") { openDestinyPage("destiny_bazi", JSONObject().put("kind", "qizheng")) },
                        )),
                        FeatureSection("快捷入口", listOf(
                            FeatureAction("阳宅") { openDestinyPage("destiny_house") },
                            FeatureAction("古籍书架") { openDestinyPage("destiny_books") },
                            FeatureAction("周易六十四卦") { openDestinyPage("destiny_yijing") },
                            FeatureAction("八字排盘") { openDestinyPage("destiny_bazi") },
                        )),
                    ),
                    bottomInset = GlassDockContentInset,
                    state = featureScroll,
                ) { Text(calendar, color = DestinyTheme.muted, fontSize = 15.sp) }
            }
            BottomDock(archive) { selected ->
                if (selected && !archive) records.reload()
                archive = selected
            }
        }
    }
}
