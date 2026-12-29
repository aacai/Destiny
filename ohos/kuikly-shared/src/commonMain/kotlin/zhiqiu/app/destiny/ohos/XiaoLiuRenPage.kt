package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.background
import com.tencent.kuikly.compose.foundation.layout.Box
import com.tencent.kuikly.compose.foundation.layout.Column
import com.tencent.kuikly.compose.foundation.layout.Spacer
import com.tencent.kuikly.compose.foundation.layout.fillMaxSize
import com.tencent.kuikly.compose.foundation.layout.height
import com.tencent.kuikly.compose.foundation.layout.padding
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Alignment
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.draw.clip
import com.tencent.kuikly.compose.ui.graphics.Color
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.app.destiny.oinkcompat.Button
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.xiaoliuren.ui.XiaoLiuRenCaseViewer
import zhiqiu.xiaoliuren.ui.XiaoLiuRenSave
import zhiqiu.xiaoliuren.ui.XiaoLiuRenScreen
import zhiqiu.xiaoliuren.ui.XlrThemeConfig

/** 与桌面/移动主工程共用同一套小六壬 UI 源码；仅本机外壳（存档、路由）在鸿蒙实现。 */
internal abstract class XiaoLiuRenHostPage : LiuYaoHostPage()

@Composable
private fun xlrHintBox(hint: String) {
    if (hint.isBlank()) return
    Box(Modifier.fillMaxSize()) {
        Text(
            hint,
            color = Color.White,
            fontSize = 13.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .clip(com.tencent.kuikly.compose.foundation.shape.RoundedCornerShape(20.dp))
                .background(DestinyTheme.ink)
                .padding(horizontal = 18.dp, vertical = 8.dp),
        )
    }
}

@Page("destiny_xlr")
internal class XiaoLiuRenPager : XiaoLiuRenHostPage() {
    private var saveHint by mutableStateOf("")

    private fun persist(save: XiaoLiuRenSave) {
        val database = acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
        val record = save.toProfileRecord()
        database.insert(record) { data ->
            saveHint = if (data?.optBoolean("ok") == true) "已保存到存档"
            else "保存失败 · ${data?.optString("error").orEmpty()}"
        }
    }

    @Composable
    override fun Screen() {
        Box(Modifier.fillMaxSize()) {
            XiaoLiuRenScreen(
                onBack = { close() },
                darkTheme = dark,
                themeConfig = XlrThemeConfig.Default,
                onSave = ::persist,
            )
            xlrHintBox(saveHint)
        }
    }
}

/** 从存档只读回读小六壬课式；payload 为主工程 XiaoLiuRenPayload 的同构 JSON。 */
@Page("destiny_xlr_view")
internal class XiaoLiuRenViewerPager : XiaoLiuRenHostPage() {
    private var record by mutableStateOf<JSONObject?>(null)
    private var saveHint by mutableStateOf("")

    override fun pageDidAppear() {
        super.pageDidAppear()
        if (record != null) return
        val raw = pagerData.params?.optString("record").orEmpty()
        record = if (raw.isBlank()) null else runCatching { JSONObject(raw) }.getOrNull()
    }

    @Composable
    override fun Screen() {
        val rec = record
        if (rec == null) {
            Text("未找到该小六壬命例", color = DestinyTheme.muted, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
            return
        }
        val parsed = XiaoLiuRenArchivePayload.decode(rec.optString("payload"))
        if (parsed == null) {
            Text("命例数据损坏，无法回读", color = DestinyTheme.muted, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
            return
        }
        val database = acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
        fun updateFields(changes: JSONObject) {
            val updated = JSONObject(rec.toString()).apply {
                changes.keys().forEach { put(it, changes.opt(it)) }
                put("id", rec.optString("id"))
            }
            database.update(updated) { data ->
                saveHint = if (data?.optBoolean("ok") == true) "已保存" else "保存失败"
            }
            record = updated
        }
        val noteSection: @Composable () -> Unit = {
            zhiqiu.app.destiny.ui.CaseNoteSection(
                question = parsed.question.ifBlank { rec.optString("name") },
                note = rec.optString("note"),
                onSaveNote = { newNote -> updateFields(JSONObject().put("note", newNote)) },
            )
        }
        XiaoLiuRenCaseViewer(
            mode = parsed.mode,
            question = parsed.question.ifBlank { rec.optString("name") },
            solarYear = parsed.solarYear,
            solarMonth = parsed.solarMonth,
            solarDay = parsed.solarDay,
            solarHour = parsed.solarHour,
            solarMinute = parsed.solarMinute,
            lunarMonth = parsed.lunarMonth,
            lunarDay = parsed.lunarDay,
            hourBranchIndex = parsed.hourBranchIndex,
            isLeapMonth = parsed.isLeapMonth,
            countMonth = parsed.countMonth,
            countDay = parsed.countDay,
            countHour = parsed.countHour,
            onBack = { close() },
            onEdit = { openDestinyPage("destiny_xlr_edit", JSONObject().put("record", rec.toString())) },
            noteSection = noteSection,
            darkTheme = dark,
            themeConfig = XlrThemeConfig.Default,
        )
        if (saveHint.isNotBlank()) {
            Text(saveHint, color = DestinyTheme.accent, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

/** 小六壬存档编辑：改名称/占问/备注，复用原 ID 更新（对齐主工程 CaseEditScreen）。 */
@Page("destiny_xlr_edit")
internal class XiaoLiuRenEditPager : XiaoLiuRenHostPage() {
    private var record by mutableStateOf<JSONObject?>(null)
    private var hint by mutableStateOf("")

    override fun pageDidAppear() {
        super.pageDidAppear()
        if (record != null) return
        val raw = pagerData.params?.optString("record").orEmpty()
        record = if (raw.isBlank()) null else runCatching { JSONObject(raw) }.getOrNull()
    }

    @Composable
    override fun Screen() {
        val rec = record
        if (rec == null) {
            Text("未找到该小六壬命例", color = DestinyTheme.muted, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
            return
        }
        val parsed = XiaoLiuRenArchivePayload.decode(rec.optString("payload")) ?: XiaoLiuRenArchivePayload()
        var name by remember(rec) { mutableStateOf(rec.optString("name")) }
        var question by remember(rec) { mutableStateOf(parsed.question) }
        var note by remember(rec) { mutableStateOf(rec.optString("note")) }
        val database = acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)

        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("编辑 · 小六壬", color = DestinyTheme.ink, fontSize = 17.sp)
            Spacer(Modifier.height(12.dp))
            Text("名称", color = DestinyTheme.muted, fontSize = 12.sp)
            com.tencent.kuikly.compose.material3.TextField(name, onValueChange = { name = it }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            Text("占问", color = DestinyTheme.muted, fontSize = 12.sp)
            com.tencent.kuikly.compose.material3.TextField(question, onValueChange = { question = it }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            Text("备注", color = DestinyTheme.muted, fontSize = 12.sp)
            com.tencent.kuikly.compose.material3.TextField(note, onValueChange = { note = it }, minLines = 4)
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                val updatedPayload = parsed.copy(question = question).encode()
                val updated = JSONObject(rec.toString()).apply {
                    put("name", name)
                    put("note", note)
                    put("payload", updatedPayload)
                    put("id", rec.optString("id"))
                }
                database.update(updated) { data ->
                    hint = if (data?.optBoolean("ok") == true) "已保存" else "保存失败"
                    if (data?.optBoolean("ok") == true) close()
                }
            }) { Text("保存", color = Color.White) }
            if (hint.isNotBlank()) Text(hint, color = DestinyTheme.accent, fontSize = 12.sp)
        }
    }
}
