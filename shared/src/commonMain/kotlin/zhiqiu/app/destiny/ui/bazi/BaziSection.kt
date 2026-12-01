package zhiqiu.app.destiny.ui.bazi

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import zhiqiu.app.destiny.oinkcompat.HorizontalDivider
import zhiqiu.app.destiny.oinkcompat.SecondaryTabRow
import zhiqiu.app.destiny.oinkcompat.Tab
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.oinkcompat.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import zhiqiu.app.destiny.bazi.original.toFlowChart
import zhiqiu.app.destiny.bazi.original.toOriginalChart
import zhiqiu.app.destiny.i18n.AppStrings
import kotlin.concurrent.Volatile
import zhiqiu.app.destiny.profile.Profile
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import zhiqiu.app.destiny.ui.theme.LocalDestinyAppThemes
import zhiqiu.app.destiny.ui.theme.LocalDestinyColorMode
import zhiqiu.iztro.bazi.flow.FlowChart
import zhiqiu.iztro.bazi.flow.FlowSelection
import zhiqiu.iztro.bazi.original.OriginalChart
import zhiqiu.iztro.bazi.ui.BaziColorMode
import zhiqiu.iztro.bazi.ui.BaziElementType
import zhiqiu.iztro.bazi.ui.BaziFlowPage
import zhiqiu.iztro.bazi.ui.BaziOriginalPage
import zhiqiu.iztro.bazi.ui.BaziThemeProvider

/**
 * 模块级排盘缓存：Tab 切走后 BaziSection 会退出组合，切回时用缓存直接出盘，
 * 避免重新排盘造成的一次长帧。key 用档案身份 + 出生参数 + 流盘选择。
 */
private object BaziChartCache {
    @Volatile var originalKey: List<Any?>? = null
    @Volatile var original: OriginalChart? = null
    @Volatile var flowKey: List<Any?>? = null
    @Volatile var flow: FlowChart? = null
}

/** 八字页：排盘走宿主适配层（Profile→chart），盘面来自 bazi-ui 模块 */
@Composable
fun BaziSection(
    profile: Profile,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    var subTab by remember { mutableIntStateOf(0) }
    var info by remember { mutableStateOf<GlossaryItem?>(null) }
    val destinyMode = LocalDestinyColorMode.current
    val baziMode = if (destinyMode == DestinyColorMode.Dark) BaziColorMode.Dark else BaziColorMode.Light
    val accent = DestinyTheme.accent
    val muted = DestinyTheme.muted
    val baziThemeConfig = LocalDestinyAppThemes.current.bazi

    val profileKey = listOf(
        profile.id, profile.birthday, profile.timeIndex, profile.gender,
        profile.birthdayType, profile.isLeapMonth,
    )

    // 原局后台排盘，避免切 Tab 时主线程卡顿；命中模块缓存则直接出盘
    var originalChart by remember(profile.id) {
        mutableStateOf(
            if (BaziChartCache.originalKey == profileKey) BaziChartCache.original else null,
        )
    }
    var originalFailed by remember(profile.id) { mutableStateOf(false) }
    LaunchedEffect(profileKey) {
        if (BaziChartCache.originalKey == profileKey && BaziChartCache.original != null) {
            originalChart = BaziChartCache.original
            return@LaunchedEffect
        }
        originalFailed = false
        val chart = withContext(Dispatchers.Default) {
            runCatching { profile.toOriginalChart() }.getOrNull()
        }
        originalChart = chart
        BaziChartCache.originalKey = profileKey
        BaziChartCache.original = chart
        originalFailed = chart == null
    }

    var selection by remember(profile.id) { mutableStateOf<FlowSelection?>(null) }
    var flowVisited by remember(profile.id) { mutableStateOf(false) }
    val flowKey: List<Any?> = listOf(profile.id, profile.birthday, profile.timeIndex, selection)
    var flowChart by remember(profile.id) {
        mutableStateOf(if (BaziChartCache.flowKey == flowKey) BaziChartCache.flow else null)
    }
    var flowFailed by remember(profile.id) { mutableStateOf(false) }
    LaunchedEffect(subTab) {
        if (subTab == 1) flowVisited = true
    }
    LaunchedEffect(profileKey, selection, flowVisited) {
        if (!flowVisited) return@LaunchedEffect
        if (BaziChartCache.flowKey == flowKey && BaziChartCache.flow != null) {
            flowChart = BaziChartCache.flow
            return@LaunchedEffect
        }
        flowFailed = false
        val chart = withContext(Dispatchers.Default) {
            runCatching { profile.toFlowChart(selection) }.getOrNull()
        }
        flowChart = chart
        BaziChartCache.flowKey = flowKey
        BaziChartCache.flow = chart
        flowFailed = chart == null
    }

    val tenGodTag = AppStrings.tenGod
    val shenShaTag = AppStrings.shenSha
    val reference = AppStrings.reference
    val onTenGodClick: (String) -> Unit = { name ->
        val full = tenGodFull(name)
        info = TEN_GOD_GLOSSARY[full]
            ?: GlossaryItem(full, tenGodTag, listOf(reference to AppStrings.tenGodPending()))
    }
    val onBaziElementClick: (BaziElementType, String) -> Unit = { type, name ->
        if (type == BaziElementType.ShenSha) {
            info = SHEN_SHA_GLOSSARY[name]
                ?: GlossaryItem(name, shenShaTag, listOf(reference to AppStrings.shenShaPending()))
        } else {
            onTenGodClick(name)
        }
    }

    val dayStem = originalChart?.pillars?.firstOrNull { it.title == "日柱" }?.stem.orEmpty()
    val monthBranch = originalChart?.pillars?.firstOrNull { it.title == "月柱" }?.branch.orEmpty()
    var bookIndex by remember { mutableIntStateOf(0) }
    var bookPassages by remember { mutableStateOf(emptyMap<String, BaziBookPassage>()) }
    LaunchedEffect(dayStem, monthBranch) {
        bookPassages = BaziBookPassages.load(dayStem, monthBranch)
    }

    BaziThemeProvider(mode = baziMode, config = baziThemeConfig) {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
            ) {
                SecondaryTabRow(
                    selectedTabIndex = subTab,
                    modifier = Modifier.height(40.dp),
                    containerColor = Color.Transparent,
                    contentColor = accent,
                ) {
                    Tab(
                        selected = subTab == 0,
                        onClick = { subTab = 0 },
                        text = {
                            Text(
                                "原局",
                                fontWeight = if (subTab == 0) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                    )
                    Tab(
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        text = {
                            Text(
                                "流盘",
                                fontWeight = if (subTab == 1) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                    )
                }
                when (subTab) {
                    0 -> when {
                        originalChart != null -> BaziOriginalPage(
                            chart = originalChart!!,
                            onBaziElementClick = onBaziElementClick,
                            onTenGodClick = onTenGodClick,
                            modifier = Modifier.fillMaxWidth(),
                            scrollable = false,
                        )
                        originalFailed -> Text("八字排盘失败，请检查出生信息", modifier = Modifier.fillMaxWidth())
                        else -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("排盘中…", color = muted)
                        }
                    }
                    else -> when {
                        flowChart != null -> BaziFlowPage(
                            chart = flowChart!!,
                            onSelectionChange = { selection = it },
                            modifier = Modifier.fillMaxWidth(),
                            scrollable = false,
                        )
                        flowFailed -> Text("流盘排盘失败，请检查出生信息", modifier = Modifier.fillMaxWidth())
                        else -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("排盘中…", color = muted)
                        }
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = muted)
                BaziBookPanel(
                    Modifier.fillMaxWidth(),
                    dayStem,
                    monthBranch,
                    bookIndex,
                    { bookIndex = it },
                    bookPassages,
                )
            }
            info?.let { item -> BaziInfoDialog(item) { info = null } }
        }
    }
}

/** 八字页下方的古籍对应文本：一本书一个 Tab，按当前案例的日主月令取条文。 */
@Composable
private fun BaziBookPanel(
    modifier: Modifier,
    dayStem: String,
    monthBranch: String,
    selected: Int,
    onSelect: (Int) -> Unit,
    passages: Map<String, BaziBookPassage>,
) {
    val theme = DestinyTheme
    val clipboard = LocalClipboardManager.current
    val books = BaziBookPassages.books
    val current = books[selected.coerceIn(books.indices)]
    val lines = passages[current.id].orEmpty().lines

    Column(modifier = modifier.background(theme.page)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "古籍对应" + if (dayStem.isNotBlank() && monthBranch.isNotBlank()) " · ${dayStem}生${monthBranch}月" else "",
                color = theme.muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { clipboard.setText(AnnotatedString(lines.joinToString("\n"))) }) {
                Text("复制", color = theme.accent, fontSize = 11.sp)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
        ) {
            books.forEachIndexed { index, book ->
                val on = index == selected
                Box(
                    modifier = Modifier
                        .background(if (on) theme.card else theme.panel, RoundedCornerShape(5.dp))
                        .clickable { onSelect(index) }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                ) {
                    Text(
                        book.title,
                        color = if (on) theme.accent else theme.muted,
                        fontSize = 11.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
                Spacer(Modifier.width(6.dp))
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = theme.line)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            if (lines.isEmpty()) {
                Text("正在检索《${current.title}》…", color = theme.muted, fontSize = 12.sp)
            } else {
                SelectionContainer {
                    Column {
                        lines.forEach { line ->
                            Text(
                                line,
                                color = if (line.startsWith("【")) theme.accent else theme.ink,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                fontWeight = if (line.startsWith("【")) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun BaziBookPassage?.orEmpty(): BaziBookPassage =
    this ?: BaziBookPassage(emptyList())
