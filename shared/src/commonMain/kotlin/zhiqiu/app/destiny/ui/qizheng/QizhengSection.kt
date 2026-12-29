package zhiqiu.app.destiny.ui.qizheng

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import zhiqiu.app.destiny.oinkcompat.Card
import zhiqiu.app.destiny.oinkcompat.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import zhiqiu.app.destiny.profile.Profile
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.app.destiny.ui.theme.LocalDestinyAppThemes
import zhiqiu.app.destiny.ui.theme.LocalDestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.qizheng.ClockMode
import zhiqiu.qizheng.HuaYaoSchool
import zhiqiu.qizheng.MingGongMethod
import zhiqiu.qizheng.ShenGongMethod
import zhiqiu.qizheng.NodeConvention
import zhiqiu.qizheng.PanZhiPresets
import zhiqiu.app.destiny.qizheng.buildFromProfile
import zhiqiu.qizheng.PatternView
import zhiqiu.qizheng.QizhengChart
import zhiqiu.qizheng.ZiQiMode
import zhiqiu.qizheng.ZodiacMode
import zhiqiu.qizheng.ui.QizhengSettingsPage
import zhiqiu.qizheng.ui.QizhengWheel
import zhiqiu.iztro.bazi.ui.BaziColorMode
import zhiqiu.iztro.bazi.ui.BaziColors


/** 由命盘容器持有，切换到其他命盘后仍能恢复本次选择。 */
class QizhengOptions internal constructor(
    internal val fixedMing: androidx.compose.runtime.MutableState<Int>,
    internal val huaYaoSchoolIdx: androidx.compose.runtime.MutableState<Int>,
    internal val trueSolar: androidx.compose.runtime.MutableState<Boolean>,
    internal val mingModeIdx: androidx.compose.runtime.MutableState<Int>,
    internal val ziQiEquatorial: androidx.compose.runtime.MutableState<Boolean>,
    internal val luoJiIdx: androidx.compose.runtime.MutableState<Int>,
    internal val shenGongIdx: androidx.compose.runtime.MutableState<Int>,
    internal val tianPan: androidx.compose.runtime.MutableState<Boolean>,
    internal val coordIdx: androidx.compose.runtime.MutableState<Int>,
    internal val xiuIdx: androidx.compose.runtime.MutableState<Int>,
)

@Composable
fun rememberQizhengOptions(profile: Profile) = QizhengOptions(
    // 固定命宫：-1 = 自动（时加太阳数至卯），0..11 = 子..亥（MOIRA 式手动安命）
    fixedMing = rememberSaveable(profile.id) { mutableIntStateOf(-1) },
    // 化曜流派：0 = 果老化曜，1 = 天官化曜
    huaYaoSchoolIdx = rememberSaveable(profile.id) { mutableIntStateOf(0) },
    // 真太阳时（对齐星命排盘可选项）
    trueSolar = rememberSaveable(profile.id) { mutableStateOf(false) },
    // 立命时辰：0 生时果老 1 日出 2 日落
    mingModeIdx = rememberSaveable(profile.id) { mutableIntStateOf(0) },
    // 紫气赤道匀速
    ziQiEquatorial = rememberSaveable(profile.id) { mutableStateOf(false) },
    // 罗计：0 传统 1 印度
    luoJiIdx = rememberSaveable(profile.id) { mutableIntStateOf(0) },
    // 安身：0 果老 1 琴堂 2 日出 3 日落
    shenGongIdx = rememberSaveable(profile.id) { mutableIntStateOf(0) },
    // 天盘时分
    tianPan = rememberSaveable(profile.id) { mutableStateOf(false) },

    // 盘制：坐标 × 宿制（0果老…4大成 5玄枵 6自定义 7郑案）
    coordIdx = rememberSaveable(profile.id) { mutableIntStateOf(initialPanZhiIdxs(profile.qizhengPanZhi).first) },
    xiuIdx = rememberSaveable(profile.id) { mutableIntStateOf(initialPanZhiIdxs(profile.qizhengPanZhi).second) },
)

@Composable
fun QizhengSection(
    profile: Profile,
    options: QizhengOptions = rememberQizhengOptions(profile),
    /** 切换盘制时回调（盘制名），用于持久化到档案 */
    onSavePanZhi: ((String) -> Unit)? = null,
) {
    val theme = DestinyTheme
    val dark = LocalDestinyColorMode.current == DestinyColorMode.Dark
    val qizhengThemeConfig = LocalDestinyAppThemes.current.qizheng
    val Page = theme.page
    val Ink = theme.ink
    val Muted = theme.muted
    val Line = theme.line
    val ChipBg = if (dark) theme.panel else Color(0xFFF5F5F5)
    val Accent = if (dark) Color(0xFF81C784) else Color(0xFF1B5E20)
    // 四柱沿用八字页面同款五行配色与卡底
    val baziColors = BaziColors.forMode(if (dark) BaziColorMode.Dark else BaziColorMode.Light)
    var subTab by remember { mutableIntStateOf(0) }

    var xiuTintEnabled by remember { mutableStateOf(false) }
    var xiuColors by remember { mutableStateOf(XIU_PALETTE) }
    // 独立设置页开关
    var showSettings by remember { mutableStateOf(false) }

    var fixedMing by options.fixedMing
    var huaYaoSchoolIdx by options.huaYaoSchoolIdx
    var trueSolar by options.trueSolar
    var mingModeIdx by options.mingModeIdx
    var ziQiEquatorial by options.ziQiEquatorial
    var luoJiIdx by options.luoJiIdx
    var shenGongIdx by options.shenGongIdx
    var tianPan by options.tianPan
    var coordIdx by options.coordIdx
    var xiuIdx by options.xiuIdx

    val chart = remember(
        profile,
        coordIdx, xiuIdx, fixedMing, huaYaoSchoolIdx, trueSolar, mingModeIdx, ziQiEquatorial,
        luoJiIdx, shenGongIdx, tianPan,
    ) {
        runCatching {
            val base = when (xiuIdx) {
                1 -> PanZhiPresets.ModernReading
                2 -> PanZhiPresets.Ancient
                3 -> PanZhiPresets.AncientJ2000
                4 -> PanZhiPresets.DaCheng
                5 -> PanZhiPresets.XuanXiao
                6 -> PanZhiPresets.CustomXiu
                7 -> PanZhiPresets.ZhengAn
                else -> PanZhiPresets.GuoLao
            }
            val cfg = base.copy(
                zodiac = if (coordIdx == 0) ZodiacMode.TROPICAL else ZodiacMode.SIDEREAL,
                equatorial = coordIdx == 2,
                fixedMingBranch = fixedMing.takeIf { it >= 0 },
                huaYaoSchool = if (huaYaoSchoolIdx == 1) HuaYaoSchool.TIANGUAN else HuaYaoSchool.GUOLAO,
                clockMode = if (trueSolar) ClockMode.TRUE_SOLAR else ClockMode.CIVIL,
                mingGongMethod = when (mingModeIdx) {
                    1 -> MingGongMethod.SUNRISE
                    2 -> MingGongMethod.SUNSET
                    else -> MingGongMethod.GUOLAO
                },
                ziQiMode = if (ziQiEquatorial) ZiQiMode.YEARS_28_EQ else ZiQiMode.YEARS_28,
                nodeConvention = if (luoJiIdx == 1) NodeConvention.INDIAN else NodeConvention.TRADITIONAL,
                shenGongMethod = when (shenGongIdx) {
                    1 -> ShenGongMethod.QINTANG_YOU
                    2 -> ShenGongMethod.SUNRISE
                    3 -> ShenGongMethod.SUNSET
                    else -> ShenGongMethod.GUOLAO_MOON
                },
                tianPan = tianPan,
            )
            buildFromProfile(profile, config = cfg)
        }.getOrNull()
    }

    if (chart == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("七政排盘失败", color = Ink)
        }
        return
    }

    // 独立设置页：整页替换排盘内容，返回后按新设置重排
    if (showSettings) {
        QizhengSettingsPage(
            darkTheme = dark,
            themeConfig = qizhengThemeConfig,
            coordIdx = coordIdx,
            xiuIdx = xiuIdx,
            fixedMing = fixedMing,
            huaYaoIdx = huaYaoSchoolIdx,
            xiuTint = xiuTintEnabled,
            trueSolar = trueSolar,
            mingModeIdx = mingModeIdx,
            ziQiEquatorial = ziQiEquatorial,
            luoJiIdx = luoJiIdx,
            shenGongIdx = shenGongIdx,
            tianPan = tianPan,
            onCoordChange = {
                coordIdx = it
                onSavePanZhi?.invoke(persistPanZhiName(coordIdx, xiuIdx))
            },
            onXiuChange = {
                xiuIdx = it
                onSavePanZhi?.invoke(persistPanZhiName(coordIdx, xiuIdx))
            },
            onFixedMingChange = { fixedMing = it },
            onHuaYaoChange = { huaYaoSchoolIdx = it },
            onXiuTintChange = { xiuTintEnabled = it },
            onTrueSolarChange = { trueSolar = it },
            onMingModeChange = { mingModeIdx = it },
            onZiQiEquatorialChange = { ziQiEquatorial = it },
            onLuoJiChange = { luoJiIdx = it },
            onShenGongChange = { shenGongIdx = it },
            onTianPanChange = { tianPan = it },
            onBack = { showSettings = false },
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        // 盘面置顶；盘制 / 干支 / 限运挪到下方多行展示
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val baseSize = min(maxWidth, 640.dp)
            val wheelSize = (baseSize - 16.dp).coerceAtLeast(1.dp)
            var scale by remember { mutableFloatStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            val transformState = rememberTransformableState { zoom, pan, _ ->
                scale = (scale * zoom).coerceIn(1f, 3.2f)
                if (scale > 1.01f) offset += pan else offset = Offset.Zero
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(baseSize)
                    .clip(RoundedCornerShape(24.dp))
                    .background(theme.card)
                    .border(1.dp, theme.line, RoundedCornerShape(24.dp))
                    .padding(8.dp)
                    .transformable(state = transformState)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.15f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 1.85f
                                }
                            },
                        )
                    },
            ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            },
                    ) {
                        QizhengWheel(
                    darkTheme = dark,
                            themeConfig = qizhengThemeConfig,
                            chart = chart,
                            size = wheelSize,
                            xiuColors = if (xiuTintEnabled) xiuColors else null,
                            onXiuClick = { idx -> xiuColors = xiuColors.cycleXiu(idx) },
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (xiuTintEnabled) Color(0xFFE8F5E9) else ChipBg,
                                    RoundedCornerShape(4.dp),
                                )
                                .border(
                                    1.dp,
                                    if (xiuTintEnabled) Accent else Line,
                                    RoundedCornerShape(4.dp),
                                )
                                .clickable { xiuTintEnabled = !xiuTintEnabled }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Text(
                                "染二十八宿",
                                color = if (xiuTintEnabled) Accent else Ink,
                                fontSize = 10.sp,
                            )
                        }
                        ZoomBtn("−") {
                            scale = (scale - 0.25f).coerceAtLeast(1f)
                            if (scale <= 1.01f) offset = Offset.Zero
                        }
                        ZoomBtn("+") { scale = (scale + 0.25f).coerceAtMost(3.2f) }
                    }
                    Text(
                        "双指缩放 · 双击放大 · 点宿染色",
                        color = Muted,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                    )
                }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 四柱 + 身宫：沿用八字页五行配色与米黄卡底
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(baziColors.panel)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (chart.gender == "女") "坤造" else "乾造",
                    color = baziColors.muted,
                    fontSize = 12.sp,
                    modifier = Modifier.width(38.dp),
                )
                val stems = chart.stemLine.map { it.toString() }
                val branches = chart.branchLine.map { it.toString() }
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val labels = listOf("年柱", "月柱", "日柱", "时柱")
                    for (i in stems.indices) {
                        val stem = stems.getOrNull(i).orEmpty()
                        val branch = branches.getOrNull(i).orEmpty()
                        val label = labels.getOrNull(i).orEmpty()
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, color = baziColors.label, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(stem, color = baziColors.ofStem(stem), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            Text(branch, color = baziColors.ofBranch(branch), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (chart.shenBranch != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("身宫", color = baziColors.label, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            chart.shenBranch!!,
                            color = baziColors.ofBranch(chart.shenBranch!!),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 限运：一行紧凑标签
        Card(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
            val l = chart.limits
            val limits = listOf(
                "大限" to l.daXian, "太岁" to l.taiSui, "小限" to l.xiaoXian,
                "月限" to l.yueXian, "缠木" to l.shanMu, "顶星" to l.dingXing,
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                limits.forEach { (label, value) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(label, color = Muted, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(value, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 盘制 / 设置：收成一行轻提示
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("盘制 ${chart.panZhi}", color = Muted, fontSize = 11.sp)
            Text(
                "设置",
                color = Accent,
                fontSize = 12.sp,
                modifier = Modifier.clickable { showSettings = true },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 子 Tab
        Card {
            Row(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf("四柱", "化曜", "相位", "星格")
                tabs.forEachIndexed { i, title ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { subTab = i }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            title,
                            color = if (subTab == i) Accent else Ink,
                            fontSize = 13.sp,
                            fontWeight = if (subTab == i) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(2.dp)
                                .background(if (subTab == i) Accent else Color.Transparent),
                        )
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Line))

            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                when (subTab) {
                    0 -> PillarsPane(chart)
                    1 -> HuaYaoPane(
                        chart = chart,
                        school = if (huaYaoSchoolIdx == 1) HuaYaoSchool.TIANGUAN else HuaYaoSchool.GUOLAO,
                        onSchoolChange = { huaYaoSchoolIdx = if (it == HuaYaoSchool.TIANGUAN) 1 else 0 },
                    )
                    2 -> AspectsPane(chart)
                    else -> PatternsPane(chart)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun MingChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val theme = DestinyTheme
    val dark = LocalDestinyColorMode.current == DestinyColorMode.Dark
    val Page = theme.page
    val Ink = theme.ink
    val Muted = theme.muted
    val Line = theme.line
    val ChipBg = if (dark) theme.panel else Color(0xFFF5F5F5)
    val Accent = if (dark) Color(0xFF81C784) else Color(0xFF1B5E20)
    Box(
        modifier = Modifier
            .background(if (selected) (if (dark) Color(0xFF1E3A2F) else Color(0xFFE8F5E9)) else ChipBg, RoundedCornerShape(4.dp))
            .border(1.dp, if (selected) Accent else Line, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(text, color = if (selected) Accent else Ink, fontSize = 11.sp)
    }
}

@Composable
private fun ZoomBtn(label: String, onClick: () -> Unit) {
    val theme = DestinyTheme
    val dark = LocalDestinyColorMode.current == DestinyColorMode.Dark
    val Page = theme.page
    val Ink = theme.ink
    val Muted = theme.muted
    val Line = theme.line
    val ChipBg = if (dark) theme.panel else Color(0xFFF5F5F5)
    val Accent = if (dark) Color(0xFF81C784) else Color(0xFF1B5E20)
    Box(
        modifier = Modifier
            .size(32.dp)
            .background(ChipBg, CircleShape)
            .border(1.dp, Line, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 16.sp, color = Ink, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PillarsPane(chart: QizhengChart) {
    val theme = DestinyTheme
    val dark = LocalDestinyColorMode.current == DestinyColorMode.Dark
    val Page = theme.page
    val Ink = theme.ink
    val Muted = theme.muted
    val Line = theme.line
    val ChipBg = if (dark) theme.panel else Color(0xFFF5F5F5)
    val Accent = if (dark) Color(0xFF81C784) else Color(0xFF1B5E20)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(chart.termLabel, fontSize = 12.sp, color = Ink)
        Text("阳历：${chart.solarLabel}", fontSize = 13.sp, color = Ink)
        Text("农历：${chart.lunarLabel}", fontSize = 13.sp, color = Ink)
        Text(
            "${if (chart.gender == "女") "坤造" else "乾造"}：${chart.baziLabel} ${chart.nayin}",
            fontSize = 13.sp,
            color = Ink,
            fontWeight = FontWeight.Medium,
        )
        Text("实宫：${chart.solidBranches}  虚宫：${chart.emptyBranches}", fontSize = 12.sp, color = Ink)
    }
}

@Composable
private fun HuaYaoPane(chart: QizhengChart, school: HuaYaoSchool, onSchoolChange: (HuaYaoSchool) -> Unit) {
    val theme = DestinyTheme
    val dark = LocalDestinyColorMode.current == DestinyColorMode.Dark
    val Page = theme.page
    val Ink = theme.ink
    val Muted = theme.muted
    val Line = theme.line
    val ChipBg = if (dark) theme.panel else Color(0xFFF5F5F5)
    val Accent = if (dark) Color(0xFF81C784) else Color(0xFF1B5E20)
    Column(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
        // 流派切换：果老化曜 / 天官化曜
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MingChip("果老化曜", school == HuaYaoSchool.GUOLAO) { onSchoolChange(HuaYaoSchool.GUOLAO) }
            MingChip("天官化曜", school == HuaYaoSchool.TIANGUAN) { onSchoolChange(HuaYaoSchool.TIANGUAN) }
        }
        Spacer(modifier = Modifier.height(6.dp))
        val cols = chart.huaYao
        if (cols.isEmpty()) {
            Text("无化曜标注", color = Muted)
        } else {
            // 仿参考盘「天星化曜」：每星一列，列头星名，列内该星所化的诸名
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                cols.forEach { col ->
                    Column(
                        modifier = Modifier
                            .background(ChipBg, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 4.dp)
                            .width(44.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            col.star,
                            color = Accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        col.labels.forEach { label ->
                            Text(label, color = Ink, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 相位页：立命 / 安身 + 星曜位置表（宿度、宫度、逆速、庙旺利陷），版式仿参考盘。
 */
@Composable
private fun AspectsPane(chart: QizhengChart) {
    val theme = DestinyTheme
    val dark = LocalDestinyColorMode.current == DestinyColorMode.Dark
    val Page = theme.page
    val Ink = theme.ink
    val Muted = theme.muted
    val Line = theme.line
    val ChipBg = if (dark) theme.panel else Color(0xFFF5F5F5)
    val Accent = if (dark) Color(0xFF81C784) else Color(0xFF1B5E20)
    val fmt2 = { v: Double ->
        val t = kotlin.math.round(v * 100).toLong()
        val i = t / 100
        val f = kotlin.math.abs(t % 100)
        if (f == 0L) "$i.00" else if (f < 10) "$i.0$f" else "$i.$f"
    }
    val moon = chart.stars.firstOrNull { it.key == "月" }
    val mingLoc = runCatching {
        zhiqiu.qizheng.XiuTable.locate(
            chart.mingDuLon,
            chart.xiuZeroDeg,
            chart.config.xiuSystem,
            chart.config.xiuFrame,
            chart.config.equatorial,
            chart.config.customXiuWidths,
        )
    }.getOrNull()
    val mingInPalace = ((chart.mingDuLon % 30.0) + 30.0) % 30.0

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        // 立命 / 安身：带色小卡
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Accent.copy(alpha = if (dark) 0.18f else 0.08f))
                    .border(1.dp, Accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Column {
                    Text("立命", fontSize = 11.sp, color = Muted)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        "${chart.mingBranch}${fmt2(mingInPalace)} ${mingLoc?.name ?: "？"}${mingLoc?.degreeInXiu?.let { fmt2(it) } ?: "？"}",
                        fontSize = 14.sp, color = Accent, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            moon?.let { m ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (dark) theme.panel else Color(0xFFF5F5F5))
                        .border(1.dp, Line, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Column {
                        Text("安身", fontSize = 11.sp, color = Muted)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            "${m.branch}${fmt2(((m.longitude % 30.0) + 30.0) % 30.0)} ${m.xiu}${fmt2(m.xiuDegree)}",
                            fontSize = 14.sp, color = Ink, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 星曜位置：两列网格，每颗星一行看全（星名+状态 / 宿度 / 宫度）
        val starCells = chart.stars.map { s ->
            val motion = when {
                s.retro -> "逆"
                kotlin.math.abs(s.speed) >= 1.0 -> "速"
                else -> ""
            }
            Triple(s, motion, chart.dignity[s.key])
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (dark) theme.panel else Color(0xFFF5F5F5))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            starCells.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { (s, motion, level) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (dark) Color(0xFF33312E) else Color(0xFFFFFFFF))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(s.key, fontSize = 15.sp, color = Accent, fontWeight = FontWeight.Bold)
                                if (motion.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(motion, fontSize = 10.sp, color = Muted)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                if (level != null) {
                                    Text(
                                        level,
                                        fontSize = 10.sp, color = Accent,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Accent.copy(alpha = 0.12f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Row {
                                Text("宿 ", fontSize = 10.sp, color = Muted)
                                Text("${s.xiu}${fmt2(s.xiuDegree)}°", fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
                            }
                            Row {
                                Text("宫 ", fontSize = 10.sp, color = Muted)
                                Text(
                                    "${s.branch}${fmt2(((s.longitude % 30.0) + 30.0) % 30.0)}°",
                                    fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * 星格页：政余喜格 / 政余忌格 两列；点击条目弹出释义对话框。
 */
@Composable
private fun PatternsPane(chart: QizhengChart) {
    val theme = DestinyTheme
    val dark = LocalDestinyColorMode.current == DestinyColorMode.Dark
    val Page = theme.page
    val Ink = theme.ink
    val Muted = theme.muted
    val Accent = if (dark) Color(0xFF81C784) else Color(0xFF1B5E20)
    val Danger = Color(0xFFC62828)
    val xi = chart.patterns.filter { it.auspicious && it.hit }
    val ji = chart.patterns.filter { !it.auspicious && it.hit }
    var selected by remember { mutableStateOf<PatternView?>(null) }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PatternColumn(xi, Modifier.weight(1f), title = "喜格", nameColor = Accent, onPick = { selected = it })
            PatternColumn(ji, Modifier.weight(1f), title = "忌格", nameColor = Danger, onPick = { selected = it })
        }
    }

    selected?.let { p ->
        Dialog(onDismissRequest = { selected = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Page, RoundedCornerShape(12.dp))
                    .padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p.name, fontSize = 18.sp, color = Ink, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (p.auspicious) "喜格" else "忌格",
                        fontSize = 12.sp,
                        color = if (p.auspicious) Accent else Danger,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (p.detail.isNotBlank() && p.detail != p.name) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("判定：${p.detail}", fontSize = 13.sp, color = Muted)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    p.desc.ifBlank { if (p.auspicious) "政余喜格" else "政余忌格" },
                    fontSize = 15.sp,
                    color = Ink,
                    lineHeight = 22.sp,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "知道了",
                    color = Accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable { selected = null }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatternColumn(
    items: List<PatternView>,
    modifier: Modifier,
    title: String,
    nameColor: Color,
    onPick: (PatternView) -> Unit,
) {
    val softBg = if (LocalDestinyColorMode.current == DestinyColorMode.Dark) {
        nameColor.copy(alpha = 0.12f)
    } else {
        nameColor.copy(alpha = 0.06f)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(softBg)
            .border(1.dp, nameColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(nameColor))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, fontSize = 13.sp, color = nameColor, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.weight(1f))
            Text("${items.size}", fontSize = 11.sp, color = nameColor.copy(alpha = 0.75f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (items.isEmpty()) {
            Text("无", fontSize = 12.sp, color = DestinyTheme.muted)
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items.forEach { p ->
                    Text(
                        p.name,
                        fontSize = 12.sp,
                        color = nameColor,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(nameColor.copy(alpha = 0.12f))
                            .clickable { onPick(p) }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

private fun fmt1(v: Double): String {
    val t = kotlin.math.round(v * 10).toInt()
    return "${t / 10}.${kotlin.math.abs(t % 10)}"
}

/** 档案持久化的盘制名 →（坐标 idx, 宿制 idx）；未知名按果老默认 */
private fun initialPanZhiIdxs(name: String): Pair<Int, Int> = when (name) {
    "回归今宿" -> 0 to 1
    "回归古宿" -> 0 to 2
    "古宿岁差" -> 0 to 3
    "星学大成" -> 0 to 4
    "玄枵虚中" -> 0 to 5
    "自定义宿度" -> 0 to 6
    "郑案今宿" -> 1 to 7
    "赤道恒星" -> 2 to 1
    else -> 0 to 0
}

/** （坐标 idx, 宿制 idx）→ 持久化盘制名 */
private fun persistPanZhiName(coordIdx: Int, xiuIdx: Int): String =
    if (coordIdx == 2) "赤道恒星"
    else listOf(
        "果老星宗", "回归今宿", "回归古宿", "古宿岁差",
        "星学大成", "玄枵虚中", "自定义宿度", "郑案今宿",
    )[xiuIdx.coerceIn(0, 7)]
