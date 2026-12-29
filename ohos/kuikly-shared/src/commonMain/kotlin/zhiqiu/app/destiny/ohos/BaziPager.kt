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
import zhiqiu.app.destiny.ui.bazi.*
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.DialogOverlay
import zhiqiu.qizheng.*
import zhiqiu.app.destiny.ui.components.DestinyInputField
import zhiqiu.app.destiny.ui.components.DestinyChip
import com.tencent.kuikly.compose.foundation.layout.*
import zhiqiu.app.destiny.profile.Profile
import zhiqiu.app.destiny.chart.resolvedSolarDate
import zhiqiu.app.destiny.ui.AddProfileScreen
import zhiqiu.app.destiny.ui.qizheng.QizhengSection
import zhiqiu.app.destiny.ui.theme.LocalDestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject


@Page("destiny_bazi")
internal class BaziPager : ComposePage() {
    private var draft by mutableStateOf<Profile?>(null)
    private var birth by mutableStateOf<SolarTime?>(null)
    private var previousKind = ChartKind.Bazi
    private var previousBirth: SolarTime? = null
    private var kind by mutableStateOf(ChartKind.Bazi)
    private var lon by mutableStateOf(QizhengDefaults.LonBeijing.toString())
    private var lat by mutableStateOf(QizhengDefaults.LatBeijing.toString())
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

        val display = record.optString("solarDateDisplay")
        val clock = display.substringAfterLast(' ', "").split(":")
        val index = record.optString("timeIndex").toIntOrNull() ?: 0
        val hour = record.optString("clockHour").toIntOrNull() ?: clock.first().toIntOrNull() ?: (index * 2).coerceIn(0, 23)
        lon = record.optString("longitude").toDoubleOrNull()?.toString() ?: lon
        lat = record.optString("latitude").toDoubleOrNull()?.toString() ?: lat
        val saved = Profile(
            id = record.optString("id"), name = record.optString("name"), gender = record.optString("gender"),
            birthdayType = record.optString("birthdayType").ifBlank { "solar" }, birthday = record.optString("birthday"),
            timeIndex = (hour + 1) / 2, clockHour = hour,
            clockMinute = record.optString("clockMinute").toIntOrNull() ?: clock.getOrNull(1)?.toIntOrNull() ?: 0,
            isLeapMonth = record.optString("isLeapMonth") in listOf("1", "true"),
            fixLeap = record.optString("fixLeap") !in listOf("0", "false"),
            note = record.optString("note"), groupName = record.optString("groupName"),
            qizhengPanZhi = record.optString("qizhengPanZhi"), baziSummary = record.optString("baziSummary"),
            createdAt = record.optString("createdAt").toLongOrNull() ?: 0L, updatedAt = 0L
        )
        draft = saved
        calculate(saved)
    }

    private fun calculate(input: Profile) {
        try {
            val longitude = lon.toDoubleOrNull()
            val latitude = lat.toDoubleOrNull()
            require(longitude != null && longitude in -180.0..180.0 && latitude != null && latitude in -90.0..90.0) { "请检查经纬度" }
            val solar = input.resolvedSolarDate()
            val (year, month, day) = solar.split("-").map { it.toInt() }
            require(year in 1900..2100) { "年份范围为 1900–2100" }
            val hour = input.clockHour ?: 0
            val minute = input.clockMinute ?: 0
            val time = SolarTime(year, month, day, hour, minute, 0)
            draft = input.copy(longitude = longitude, latitude = latitude, timeIndex = (hour + 1) / 2,
                solarDateDisplay = "$solar $hour:${minute.toString().padStart(2, '0')}")
            saveHint = ""
            birth = time
        } catch (e: Exception) {
            saveHint = "排盘失败，请检查出生信息 · ${e.message.orEmpty()}"
        }
    }

    @Composable
    private fun BaziBoard(time: SolarTime, gender: String) {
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
                var info by remember(chart) { mutableStateOf<GlossaryItem?>(null) }
                val shenShaTag = AppStrings.shenSha
                val tenGodTag = AppStrings.tenGod
                val reference = AppStrings.reference
                BaziOriginalPage(chart, onBaziElementClick = { type, name ->
                    info = if (type == BaziElementType.ShenSha) {
                        SHEN_SHA_GLOSSARY[name] ?: GlossaryItem(name, shenShaTag,
                            listOf(reference to AppStrings.shenShaPending()))
                    } else {
                        val full = tenGodFull(name)
                        TEN_GOD_GLOSSARY[full] ?: GlossaryItem(full, tenGodTag,
                            listOf(reference to AppStrings.tenGodPending()))
                    }
                })
                info?.let { item ->
                    DialogOverlay(onDismissRequest = { info = null }) {
                        BaziInfoDialog(item) { info = null }
                    }
                }
            }
        }
    }


    private fun saveProfile() {
        if (saving) return
        val value = draft ?: return
        val profileId = value.id
        val profile = JSONObject().put("id", profileId)
            .put("name", value.name).put("gender", value.gender)
            .put("birthday", value.birthday).put("birthdayType", value.birthdayType)
            .put("timeIndex", value.timeIndex).put("clockHour", value.clockHour ?: 0).put("clockMinute", value.clockMinute ?: 0)
            .put("isLeapMonth", if (value.isLeapMonth) 1 else 0).put("fixLeap", if (value.fixLeap) 1 else 0)
            .put("solarDateDisplay", value.solarDateDisplay).put("baziSummary", value.baziSummary).put("caseType", kind.code)
            .put("longitude", value.longitude!!).put("latitude", value.latitude!!).put("qizhengPanZhi", value.qizhengPanZhi)
            .put("groupName", value.groupName).put("note", value.note)
        val database = acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
        saving = true
        val done: com.tencent.kuikly.core.module.CallbackFn = { data ->
            saving = false
            if (data?.optBoolean("ok") == true) {
                draft = draft?.copy(id = data.optString("id").ifBlank { profileId })
                saveHint = "已保存到存档"
            } else saveHint = "保存失败 · ${data?.optString("error").orEmpty()}"
        }
        if (profileId.isEmpty()) database.insert(profile, done) else database.update(profile, done)
    }

    @Composable
    private fun RowScope.Field(title: String, value: String, change: (String) -> Unit) {
        Column(Modifier.weight(1f)) {
            Text(title, color = DestinyTheme.muted, fontSize = 13.sp)
            DestinyInputField(value = value, onValueChange = { change(it); saveHint = "" })
        }
    }


    @Composable
    private fun Tabs() {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ChartKind.entries.forEach { tab ->
                DestinyChip(tab.title, kind == tab, Modifier.weight(1f)) { kind = tab; saveHint = "" }
            }
        }
    }

    @Composable
    override fun Screen() {
        val value = draft
        val time = birth
        if (value == null || time == null) {
            Box(Modifier.fillMaxSize()) {
                AddProfileScreen(initial = value, onSave = ::calculate,
                    onCancel = {
                        if (value == null || previousBirth == null) close() else {
                            kind = previousKind
                            lon = value.longitude.toString()
                            lat = value.latitude.toString()
                            birth = previousBirth
                            saveHint = ""
                        }
                    },
                    formTitle = if (value == null) "出生信息" else "编辑命例", submitLabel = "开始排盘",
                    extraFields = {
                        Tabs()
                        if (kind == ChartKind.Planets) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Field("经度（东正西负）", lon) { lon = it }
                                Field("纬度（北正南负）", lat) { lat = it }
                            }
                        }
                        if (saveHint.isNotBlank()) Text(saveHint, color = DestinyTheme.accent)
                    })
            }
            return
        }
        val options = zhiqiu.app.destiny.ui.qizheng.rememberQizhengOptions(value)
        Header(kind.title + "排盘") {
            Action("编辑") {
                previousBirth = time
                previousKind = kind
                saveHint = ""
                birth = null
            }
            Action(if (saving) "保存中" else "保存") { saveProfile() }
        }
        Tabs()
        if (saveHint.isNotBlank()) Text(saveHint, color = DestinyTheme.accent)
        when (kind) {
            ChartKind.Bazi -> BaziBoard(time, value.gender)
            ChartKind.Planets -> CompositionLocalProvider(LocalDestinyColorMode provides
                if (dark) DestinyColorMode.Dark else DestinyColorMode.Light) {
                QizhengSection(value, options = options, onSavePanZhi = { draft = value.copy(qizhengPanZhi = it); saveHint = "" })
            }
            ChartKind.Ziwei -> {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val window = ChartWindow(com.tencent.kuikly.compose.ui.unit.IntSize(constraints.maxWidth, constraints.maxHeight))
                    CompositionLocalProvider(LocalWindowInfo provides window) {
                        var loading by remember { mutableStateOf(true) }
                        if (loading) Text("正在排盘…", modifier = Modifier.align(com.tencent.kuikly.compose.ui.Alignment.Center), color = DestinyTheme.muted)
                        Iztrolabe(onLoadingChange = { loading = it }, birthday = value.birthday, birthTime = value.timeIndex,
                            gender = value.gender, name = value.name, birthdayType = value.birthdayType,
                            isLeapMonth = value.isLeapMonth, fixLeap = value.fixLeap,
                            colorMode = if (dark) IztroColorMode.Dark else IztroColorMode.Light,
                            onColorModeChange = { if ((it == IztroColorMode.Dark) != dark) toggleTheme() })
                    }
                }
            }
        }
    }
}
