package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import zhiqiu.iztro.ui.Iztrolabe
import zhiqiu.iztro.ui.IztroColorMode
import zhiqiu.app.destiny.oinkcompat.ChartWindow
import zhiqiu.app.destiny.oinkcompat.LocalWindowInfo
import com.tyme.solar.SolarTime
import zhiqiu.iztro.bazi.original.*
import zhiqiu.iztro.bazi.flow.*
import zhiqiu.iztro.bazi.ui.*
import zhiqiu.qizheng.*
import zhiqiu.app.destiny.ui.components.DestinyInputField
import zhiqiu.app.destiny.ui.components.DestinyChip
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.foundation.lazy.LazyColumn
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject

/** 八字排盘页：输入出生信息，调用 tyme4oh 排盘，并可存入本地档案库。 */
@Page("destiny_bazi")
internal class BaziPager : ComposePage() {

    private var name by mutableStateOf("")
    private var gender by mutableStateOf("男")
    private var year by mutableStateOf("1990")
    private var month by mutableStateOf("6")
    private var day by mutableStateOf("15")
    private var hour by mutableStateOf("10")
    private var minute by mutableStateOf("30")
    private var birth by mutableStateOf<SolarTime?>(null)
    private var kind by mutableStateOf(ChartKind.Bazi)
    private var ziwei by mutableStateOf(false)
    private var planets by mutableStateOf<QizhengChart?>(null)
    private var lon by mutableStateOf(QizhengDefaults.LonBeijing.toString())
    private var lat by mutableStateOf(QizhengDefaults.LatBeijing.toString())
    private var preset by mutableStateOf(PanZhiPresets.defaultName)
    private var group by mutableStateOf("默认")
    private var note by mutableStateOf("")
    private var profileId = ""
    private var saving by mutableStateOf(false)
    private var initialized = false
    private var saveHint by mutableStateOf("")



    override fun pageDidAppear() {
        super.pageDidAppear()
        if (initialized) return
        initialized = true
        val params = pagerData.params
        val raw = params?.optString("record").orEmpty()
        val record = if (raw.isBlank()) null else JSONObject(raw)
        val code = record?.optString("caseType") ?: params?.optString("kind")
        kind = ChartKind.entries.firstOrNull { it.code == code } ?: ChartKind.Bazi
        if (record == null) return
        profileId = record.optString("id")
        name = record.optString("name")
        gender = record.optString("gender")
        note = record.optString("note")
        group = record.optString("groupName")
        preset = record.optString("qizhengPanZhi").ifBlank { PanZhiPresets.defaultName }
        record.optString("longitude").toDoubleOrNull()?.let { lon = it.toString() }
        record.optString("latitude").toDoubleOrNull()?.let { lat = it.toString() }
        val date = record.optString("birthday").split("-")
        val clock = record.optString("solarDateDisplay").substringAfterLast(' ').split(":")
        year = date.getOrNull(0).orEmpty()
        month = date.getOrNull(1).orEmpty()
        day = date.getOrNull(2).orEmpty()
        hour = clock.getOrNull(0).orEmpty()
        minute = clock.getOrNull(1).orEmpty()
        calculate()
    }

    private fun invalidateChart() {
        birth = null
        ziwei = false
        planets = null
        saveHint = ""
    }

    private fun calculate(): Boolean {
        invalidateChart()
        return try {
            val time = SolarTime(year.toInt(), month.toInt(), day.toInt(), hour.toInt(), minute.toInt(), 0)
            require(time.year in 1900..2100) { "年份范围为 1900–2100" }
            require(lon.toDouble() in -180.0..180.0 && lat.toDouble() in -90.0..90.0) { "请检查经纬度" }
            when (kind) {
                ChartKind.Ziwei -> ziwei = true
                ChartKind.Planets -> planets = QizhengBuilder.build(time.year, time.month, time.day,
                    time.hour, time.minute, gender, lon.toDouble(), lat.toDouble(), note,
                    config = PanZhiPresets.byNameOrDefault(preset))
                ChartKind.Bazi -> birth = time
            }
            true
        } catch (e: Exception) {
            saveHint = "排盘失败，请检查公历日期、时间和经纬度 · ${e.message.orEmpty()}"
            false
        }
    }

    @Composable
    private fun BaziBoard(time: SolarTime) {
        var flow by remember(time) { mutableStateOf(false) }
        var selection by remember(time) { mutableStateOf<FlowSelection?>(null) }
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DestinyChip("原局", !flow, Modifier.weight(1f)) { flow = false }
            DestinyChip("行运", flow, Modifier.weight(1f)) { flow = true }
        }
        BaziThemeProvider(if (dark) BaziColorMode.Dark else BaziColorMode.Light) {
            if (flow) {
                val chart = remember(time, selection) { FlowBuilder.build(time, gender, selection) }
                BaziFlowPage(chart, onSelectionChange = { selection = it })
            } else {
                val chart = remember(time) {
                    OriginalBuilder.build(eightChar = time.getLunarHour().getEightChar(), gender = gender,
                        solarLabel = formatSolarTimeLabel(time), termLabel = formatBirthTermLabel(time))
                }
                BaziOriginalPage(chart)
            }
        }
    }

    private fun saveProfile() {
        if (saving || !calculate()) return
        val summary = planets?.baziLabel ?: "$year-$month-$day $hour:$minute"
        val profile = JSONObject().put("id", profileId)
            .put("name", name.trim().ifEmpty { "未命名命例" }).put("gender", gender)
            .put("birthdayType", "solar").put("birthday", "$year-$month-$day")
            .put("timeIndex", (hour.toInt() + 1) / 2).put("clockHour", hour.toInt()).put("clockMinute", minute.toInt())
            .put("isLeapMonth", 0).put("fixLeap", 1)
            .put("solarDateDisplay", "$year-$month-$day $hour:$minute")
            .put("baziSummary", "${kind.title} · $summary").put("caseType", kind.code)
            .put("longitude", lon.toDouble()).put("latitude", lat.toDouble()).put("qizhengPanZhi", preset)
            .put("groupName", group.trim().ifEmpty { "默认" }).put("note", note)
        val database = acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
        saving = true
        val done: com.tencent.kuikly.core.module.CallbackFn = { data ->
            saving = false
            if (data?.optBoolean("ok") == true) {
                profileId = data.optString("id")
                saveHint = "已保存到存档"
            } else saveHint = "保存失败 · ${data?.optString("error").orEmpty()}"
        }
        if (profileId.isEmpty()) database.insert(profile, done) else database.update(profile, done)
    }

    @Composable
    private fun RowScope.Field(title: String, value: String, change: (String) -> Unit) {
        Column(Modifier.weight(1f)) {
            Text(title, color = DestinyTheme.muted, fontSize = 13.sp)
            DestinyInputField(value = value, onValueChange = { change(it); invalidateChart() })
        }
    }

    @Composable
    override fun Screen() {
        val showing = ziwei || planets != null || birth != null
        Header(kind.title + "排盘") {
            if (showing) {
                Action("编辑") { invalidateChart() }
                Action("保存") { saveProfile() }
            }
        }
        if (showing) {
            if (saveHint.isNotBlank()) Text(saveHint, color = DestinyTheme.accent)
            if (ziwei) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val window = ChartWindow(com.tencent.kuikly.compose.ui.unit.IntSize(constraints.maxWidth, constraints.maxHeight))
                    CompositionLocalProvider(LocalWindowInfo provides window) {
                        var loading by remember { mutableStateOf(true) }
                        if (loading) Text("正在排盘…", modifier = Modifier.align(com.tencent.kuikly.compose.ui.Alignment.Center), color = DestinyTheme.muted)
                        Iztrolabe(onLoadingChange = { loading = it }, birthday = "$year-$month-$day", birthTime = (hour.toInt() + 1) / 2,
                            gender = gender, name = name,
                            colorMode = if (dark) IztroColorMode.Dark else IztroColorMode.Light,
                            onColorModeChange = { if ((it == IztroColorMode.Dark) != dark) toggleTheme() })
                    }
                }
            } else if (birth != null) {
                BaziBoard(requireNotNull(birth))
            } else {
                LazyColumn(contentPadding = PaddingValues(8.dp)) {
                    planets?.let { chart -> item { PlanetsChart(chart, dark) } }
                }
            }
            return
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                DestinyCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChartKind.entries.forEach { tab ->
                                DestinyChip(tab.title, kind == tab, Modifier.weight(1f)) { kind = tab; invalidateChart() }
                            }
                        }
                        Row(verticalAlignment = com.tencent.kuikly.compose.ui.Alignment.CenterVertically) {
                            Field("姓名", name) { name = it }
                            Action("性别 · $gender") { gender = if (gender == "男") "女" else "男"; invalidateChart() }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Field("年", year) { year = it }
                            Field("月", month) { month = it }
                            Field("日", day) { day = it }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Field("时", hour) { hour = it }
                            Field("分", minute) { minute = it }
                        }
                        if (kind == ChartKind.Planets) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Field("东经（°）", lon) { lon = it }
                                Field("北纬（°）", lat) { lat = it }
                            }
                            Action("盘制 · $preset  ›") {
                                val all = PanZhiPresets.all
                                preset = all[(all.indexOfFirst { it.first == preset } + 1) % all.size].first
                                invalidateChart()
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Field("分组", group) { group = it }
                            Field("备注", note) { note = it }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            DestinyChip("开始排盘", true, Modifier.weight(1f).height(44.dp)) { calculate() }
                            DestinyChip(if (profileId.isBlank()) "保存到存档" else "更新命例", false, Modifier.weight(1f).height(44.dp)) { saveProfile() }
                        }
                        if (saveHint.isNotBlank()) Text(saveHint, color = DestinyTheme.accent)
                    }
                }
            }
        }
    }
}
