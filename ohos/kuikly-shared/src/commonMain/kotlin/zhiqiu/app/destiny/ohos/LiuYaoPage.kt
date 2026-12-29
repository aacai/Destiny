package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.ComposeContainer
import com.tencent.kuikly.compose.setContent
import com.tencent.kuikly.compose.foundation.background
import com.tencent.kuikly.compose.foundation.layout.BoxWithConstraints
import com.tencent.kuikly.compose.foundation.layout.Column
import com.tencent.kuikly.compose.foundation.layout.Spacer
import com.tencent.kuikly.compose.foundation.layout.height
import com.tencent.kuikly.compose.foundation.layout.fillMaxSize
import com.tencent.kuikly.compose.foundation.layout.padding
import com.tencent.kuikly.compose.foundation.background
import com.tencent.kuikly.compose.ui.draw.clip
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.graphics.Color
import zhiqiu.app.destiny.oinkcompat.Button
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.module.SharedPreferencesModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.app.destiny.oinkcompat.ChartWindow
import zhiqiu.app.destiny.oinkcompat.LocalWindowInfo
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.applewidgets.kmp.oink.theme.*
import zhiqiu.liuyao.ui.LiuYaoCaseViewer
import zhiqiu.liuyao.ui.LiuYaoSave
import zhiqiu.liuyao.ui.LiuYaoScreen
import zhiqiu.liuyao.ui.PanThemeConfig

/** 与桌面/移动主工程共用同一套六爻 UI 源码；仅本机外壳（主题令牌、存档、路由）在鸿蒙实现。 */
internal abstract class LiuYaoHostPage : ComposeContainer() {
    protected var dark by mutableStateOf(false)
        private set

    override fun createExternalModules() = super.createExternalModules().orEmpty() + ohosExternalModules()

    override fun willInit() {
        super.willInit()
        setContent {
            val palette = remember(dark) { if (dark) oinkDarkColors() else oinkLightColors() }
            CompositionLocalProvider(LocalOinkColors provides palette) {
                Column(
                    Modifier.fillMaxSize().background(palette.bg).padding(
                        top = pagerData.safeAreaInsets.top.dp,
                        bottom = pagerData.safeAreaInsets.bottom.dp,
                    ),
                ) {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val window = ChartWindow(
                            com.tencent.kuikly.compose.ui.unit.IntSize(constraints.maxWidth, constraints.maxHeight),
                        )
                        CompositionLocalProvider(LocalWindowInfo provides window) { Screen() }
                    }
                }
            }
        }
    }

    override fun pageDidAppear() {
        super.pageDidAppear()
        dark = acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
            .getString("dark_mode") == "1"
    }

    protected fun close() = acquireModule<RouterModule>(RouterModule.MODULE_NAME).closePage()

    protected fun panConfig(): PanThemeConfig = PanThemeConfig.Default

    @Composable
    protected abstract fun Screen()
}

@Page("destiny_liuyao")
internal class LiuYaoPager : LiuYaoHostPage() {
    private var saveHint by mutableStateOf("")

    private fun persist(save: LiuYaoSave) {
        val database = acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
        val record = save.toProfileRecord()
        val done: com.tencent.kuikly.core.module.CallbackFn = { data ->
            saveHint = if (data?.optBoolean("ok") == true) "已保存到存档"
            else "保存失败 · ${data?.optString("error").orEmpty()}"
        }
        database.insert(record, done)
    }

    @Composable
    override fun Screen() {
        com.tencent.kuikly.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
            LiuYaoScreen(
                onBack = { close() },
                onOpenYijing = { openDestinyPage("destiny_yijing") },
                darkTheme = dark,
                themeConfig = panConfig(),
                onSave = ::persist,
            )
            if (saveHint.isNotBlank()) {
                Text(
                    saveHint,
                    color = com.tencent.kuikly.compose.ui.graphics.Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(com.tencent.kuikly.compose.ui.Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                        .clip(com.tencent.kuikly.compose.foundation.shape.RoundedCornerShape(20.dp))
                        .background(DestinyTheme.ink)
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/** 从存档只读回读六爻盘面；payload 为主工程 LiuYaoPayload 的同构 JSON。 */
@Page("destiny_liuyao_view")
internal class LiuYaoViewerPager : LiuYaoHostPage() {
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
            Text("未找到该六爻命例", color = DestinyTheme.muted, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
            return
        }
        val payload = rec.optString("payload")
        val parsed = LiuYaoArchivePayload.decode(payload)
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
        LiuYaoCaseViewer(
            yaoKinds = parsed.yaoKinds,
            year = parsed.year,
            month = parsed.month,
            day = parsed.day,
            hour = parsed.hour,
            minute = parsed.minute,
            topic = parsed.topic,
            sub = parsed.sub,
            guaZhu = parsed.guaZhu,
            gender = parsed.gender,
            question = parsed.question.ifBlank { rec.optString("name") },
            note = rec.optString("note"),
            onBack = { close() },
            onEdit = { openDestinyPage("destiny_liuyao_edit", JSONObject().put("record", rec.toString())) },
            noteSection = noteSection,
            darkTheme = dark,
            themeConfig = panConfig(),
        )
        if (saveHint.isNotBlank()) {
            Text(saveHint, color = DestinyTheme.accent, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

/** 六爻存档编辑：改名称/占问/备注，复用原 ID 更新（对齐主工程 CaseEditScreen）。 */
@Page("destiny_liuyao_edit")
internal class LiuYaoEditPager : LiuYaoHostPage() {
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
            Text("未找到该六爻命例", color = DestinyTheme.muted, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
            return
        }
        val parsed = LiuYaoArchivePayload.decode(rec.optString("payload")) ?: LiuYaoArchivePayload()
        var name by remember(rec) { mutableStateOf(rec.optString("name")) }
        var question by remember(rec) { mutableStateOf(parsed.question) }
        var note by remember(rec) { mutableStateOf(rec.optString("note")) }
        val database = acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)

        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("编辑 · 六爻", color = DestinyTheme.ink, fontSize = 17.sp)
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
