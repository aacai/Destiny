package zhiqiu.liuyao.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import zhiqiu.app.destiny.oinkcompat.HorizontalDivider
import zhiqiu.app.destiny.oinkcompat.Switch
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.oinkcompat.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import zhiqiu.liuyao.HexagramEntry
import zhiqiu.liuyao.HEXAGRAM_CATALOG
import zhiqiu.liuyao.PINYIN
import zhiqiu.liuyao.RARE_CHARS
import zhiqiu.liuyao.Trigram
import zhiqiu.liuyao.daXiangOf
import zhiqiu.liuyao.tuanOf
import zhiqiu.liuyao.wenyanOf
import zhiqiu.liuyao.xiaoXiangOf
import zhiqiu.liuyao.yongXiangOf
import zhiqiu.liuyao.yongYiOf
import zhiqiu.liuyao.wenyanYiOf
import zhiqiu.liuyao.zhouyiOf
import zhiqiu.liuyao.zhouyiTranslationOf

/**
 * 注音文本：正文正常排版，仅对 [RARE_CHARS] 中的难认字在其后加小号上标拼音。
 * 经文区、爻行与易经浏览页共用。
 */
@Composable
internal fun PinyinText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    modifier: Modifier = Modifier,
) {
    val pySize = (fontSize.value * 0.55f).sp
    Text(
        buildAnnotatedString {
            text.forEach { ch ->
                val s = ch.toString()
                if (s[0] in '一'..'鿿' && s in RARE_CHARS) {
                    append(s)
                    PINYIN[s]?.let { py ->
                        withStyle(
                            SpanStyle(
                                color = PanAccent,
                                fontSize = pySize,
                                baselineShift = BaselineShift.Superscript,
                            ),
                        ) { append(py) }
                    }
                } else {
                    append(s)
                }
            }
        },
        color = color,
        fontSize = fontSize,
        lineHeight = lineHeight,
        modifier = modifier,
    )
}

private fun withPinyinIfNeeded(s: String, showPinyin: Boolean): String {
    if (!showPinyin) return s
    return buildString {
        s.forEach { ch ->
            val key = ch.toString()
            append(ch)
            if (key[0] in '一'..'鿿' && key in RARE_CHARS) {
                PINYIN[key]?.let { append("（$it）") }
            }
        }
    }
}

/** 整卦纯文本，供「复制全文」用；开启注音时把拼音一并按字插入。 */
private fun buildZhouyiCopyText(entry: HexagramEntry, showPinyin: Boolean): String {
    val text = zhouyiOf(entry)
    val yi = zhouyiTranslationOf(entry)
    val daXiang = daXiangOf(entry)
    val xiaoXiang = xiaoXiangOf(entry)
    val tuan = tuanOf(entry)
    val wenyan = wenyanOf(entry)
    return buildString {
        appendLine("${entry.fullName}（${entry.palace.label}宫）")
        appendLine()
        appendLine("【卦辞】${withPinyinIfNeeded(text.guaCi, showPinyin)}")
        appendLine("译：${yi.guaYi.removePrefix("${text.name}卦：")}")
        if (daXiang.isNotEmpty()) appendLine("【大象传】${withPinyinIfNeeded(daXiang, showPinyin)}")
        if (tuan.isNotEmpty()) appendLine("【彖传】${withPinyinIfNeeded(tuan, showPinyin)}")
        appendLine("【爻辞（六爻）】")
        entry.bitsBottomUp.forEachIndexed { i, bit ->
            val pos = i + 1
            val yang = bit == 1
            val yaoName = when (pos) {
                1 -> if (yang) "初九" else "初六"
                6 -> if (yang) "上九" else "上六"
                else -> (if (yang) "九" else "六") + "二三四五"[pos - 2]
            }
            val yaoYi = yi.yaoYi[i]
                .removePrefix("$yaoName：")
                .removePrefix("$yaoName:")
            appendLine("$yaoName：${withPinyinIfNeeded(text.yaoCi[i], showPinyin)}")
            appendLine("译：$yaoYi")
            xiaoXiang.getOrNull(i)?.let { appendLine("象：${withPinyinIfNeeded(it, showPinyin)}") }
        }
        text.yongCi?.let { yong ->
            val tag = if (entry.upper == Trigram.QIAN) "用九" else "用六"
            appendLine("【$tag】${withPinyinIfNeeded(yong, showPinyin)}")
            yongYiOf(entry)?.let { appendLine("译：$it") }
            yongXiangOf(entry)?.let { appendLine("象：${withPinyinIfNeeded(it, showPinyin)}") }
        }
        if (wenyan != null) {
            val parts = wenyan.split("\n").filter { it.isNotBlank() }
            val yiParts = wenyanYiOf(entry)?.split("‖")?.filter { it.isNotBlank() }.orEmpty()
            parts.forEachIndexed { i, part ->
                appendLine("【文言·${i + 1}】${withPinyinIfNeeded(part, showPinyin)}")
                yiParts.getOrNull(i)?.let { appendLine("译：$it") }
            }
        }
    }
}

/** 易经浏览：64 卦目录 → 单卦全文（卦辞/大象/彖/爻辞/文言）。 */
@Composable
fun ZhouyiBrowserScreen(
    onBack: () -> Unit,
    darkTheme: Boolean = false,
    themeConfig: PanThemeConfig = PanThemeConfig.Default,
) {
    PanThemeProvider(darkTheme = darkTheme, config = themeConfig) {
        ZhouyiBrowserContent(onBack = onBack)
    }
}

@Composable
private fun ZhouyiBrowserContent(onBack: () -> Unit) {
    var selected by remember { mutableStateOf<HexagramEntry?>(null) }
    var showPinyin by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }
    Column(Modifier.fillMaxSize().background(PanCardBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackChevronButton(
                onClick = { if (selected != null) selected = null else onBack() },
                tint = PanAccent,
                contentDescription = if (selected != null) "目录" else "返回",
            )
            Text(
                selected?.fullName ?: "易经六十四卦",
                color = PanInk,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (selected != null) {
                Text("拼音", color = PanMuted, fontSize = 12.sp)
                Spacer(Modifier.width(4.dp))
                Switch(checked = showPinyin, onCheckedChange = { showPinyin = it })
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = {
                    val entry = selected ?: return@TextButton
                    clipboard.setText(AnnotatedString(buildZhouyiCopyText(entry, showPinyin)))
                    copied = true
                }) {
                    Text(
                        if (copied) LiuYaoStrings.copied else LiuYaoStrings.copyAll,
                        color = PanAccent,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = PanLine)
        val sel = selected
        if (sel == null) {
            LazyColumn(Modifier.fillMaxSize()) {
                items(HEXAGRAM_CATALOG) { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { selected = entry }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            entry.bitsBottomUp.asReversed().forEach { bit ->
                                YaoGlyph(
                                    isYang = bit == 1,
                                    mark = null,
                                    width = 28.dp,
                                    reserveMark = false,
                                    height = 3.dp,
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    entry.fullName,
                                    color = PanInk,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                Text("${entry.palace.label}宫", color = PanMuted, fontSize = 12.sp)
                            }
                            Text(
                                "卦辞：${zhouyiOf(entry).guaCi}",
                                color = PanMuted,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = PanLine.copy(alpha = 0.5f))
                }
            }
        } else {
            SelectionContainer {
                ZhouyiDetail(entry = sel, showPinyin = showPinyin)
            }
        }
    }
}

/** 分节标题：两侧细线＋居中标题，用于区分卦辞/大象/彖/爻辞等板块。 */
@Composable
private fun SectionLabel(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(Modifier.weight(1f), thickness = 0.5.dp, color = PanLine)
        Text(
            " $text ",
            color = PanAccent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        HorizontalDivider(Modifier.weight(1f), thickness = 0.5.dp, color = PanLine)
    }
}

/** 原文块，译文紧跟其后；无译文时只显示原文（象传、彖传等）。 */
@Composable
private fun VerseBlock(
    original: String,
    translation: String?,
    showPinyin: Boolean,
    originalColor: Color = PanInk,
    originalSize: TextUnit = 14.sp,
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(PanCardBg, RoundedCornerShape(8.dp))
            .border(1.dp, PanLine, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        val lh = (originalSize.value + 5).sp
        if (showPinyin) PinyinText(original, originalColor, originalSize, lh)
        else Text(original, color = originalColor, fontSize = originalSize, lineHeight = lh)
        if (!translation.isNullOrBlank()) {
            HorizontalDivider(thickness = 0.5.dp, color = PanLine.copy(alpha = 0.6f))
            Text("译：$translation", color = PanMuted, fontSize = 12.5.sp, lineHeight = 18.sp)
        }
    }
}

/** 单卦全文详情：原文与译文逐段相邻，避免长原文后堆一长串译文。 */
@Composable
private fun ZhouyiDetail(entry: HexagramEntry, showPinyin: Boolean) {
    val text = zhouyiOf(entry)
    val yi = zhouyiTranslationOf(entry)
    val daXiang = daXiangOf(entry)
    val xiaoXiang = xiaoXiangOf(entry)
    val tuan = tuanOf(entry)
    val wenyan = wenyanOf(entry)
    val guaYi = yi.guaYi.removePrefix("${text.name}卦：")
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionLabel("卦辞")
        VerseBlock(text.guaCi, guaYi, showPinyin, originalSize = 15.sp)

        if (daXiang.isNotEmpty()) {
            SectionLabel("大象传")
            VerseBlock(daXiang, null, showPinyin, PanAccent, 13.sp)
        }
        if (tuan.isNotEmpty()) {
            SectionLabel("彖传")
            VerseBlock(tuan, null, showPinyin, PanAccent, 13.sp)
        }

        SectionLabel("爻辞（六爻）")
        entry.bitsBottomUp.forEachIndexed { i, bit ->
            val pos = i + 1
            val yang = bit == 1
            val yaoName = when (pos) {
                1 -> if (yang) "初九" else "初六"
                6 -> if (yang) "上九" else "上六"
                else -> (if (yang) "九" else "六") + "二三四五"[pos - 2]
            }
            val yaoYi = yi.yaoYi[i]
                .removePrefix("$yaoName：")
                .removePrefix("$yaoName:")
            VerseBlock("$yaoName：${text.yaoCi[i]}", yaoYi, showPinyin)
            xiaoXiang.getOrNull(i)?.let { xiao ->
                VerseBlock("象：$xiao", null, showPinyin, PanAccent, 12.5.sp)
            }
        }

        text.yongCi?.let { yong ->
            val tag = if (entry.upper == Trigram.QIAN) "用九" else "用六"
            SectionLabel(tag)
            VerseBlock(yong, yongYiOf(entry), showPinyin)
            yongXiangOf(entry)?.let { yx -> VerseBlock("象：$yx", null, showPinyin, PanAccent, 13.sp) }
        }

        if (wenyan != null) {
            SectionLabel("文言")
            val parts = wenyan.split("\n").filter { it.isNotBlank() }
            val yiParts = wenyanYiOf(entry)?.split("‖")?.filter { it.isNotBlank() }.orEmpty()
            parts.forEachIndexed { i, part ->
                VerseBlock(part, yiParts.getOrNull(i), showPinyin, originalSize = 13.sp)
            }
        }
        Spacer(Modifier.padding(bottom = 16.dp))
    }
}
