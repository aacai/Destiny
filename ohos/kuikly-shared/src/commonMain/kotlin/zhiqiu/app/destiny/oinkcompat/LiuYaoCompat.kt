@file:OptIn(com.tencent.kuikly.compose.ui.ExperimentalComposeUiApi::class)
package zhiqiu.app.destiny.oinkcompat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.tencent.kuikly.compose.foundation.Canvas
import com.tencent.kuikly.compose.foundation.background
import com.tencent.kuikly.compose.foundation.clickable
import com.tencent.kuikly.compose.foundation.layout.Arrangement
import com.tencent.kuikly.compose.foundation.layout.Box
import com.tencent.kuikly.compose.foundation.layout.Column
import com.tencent.kuikly.compose.foundation.layout.ColumnScope
import com.tencent.kuikly.compose.foundation.layout.PaddingValues
import com.tencent.kuikly.compose.foundation.layout.Row
import com.tencent.kuikly.compose.foundation.layout.RowScope
import com.tencent.kuikly.compose.foundation.layout.fillMaxSize
import com.tencent.kuikly.compose.foundation.layout.fillMaxWidth
import com.tencent.kuikly.compose.foundation.layout.heightIn
import com.tencent.kuikly.compose.foundation.layout.padding
import com.tencent.kuikly.compose.foundation.layout.size
import com.tencent.kuikly.compose.foundation.lazy.LazyColumn
import com.tencent.kuikly.compose.foundation.layout.widthIn
import com.tencent.kuikly.compose.foundation.shape.RoundedCornerShape
import com.tencent.kuikly.compose.material3.LocalContentColor
import com.tencent.kuikly.compose.material3.TabPosition
import com.tencent.kuikly.compose.ui.Alignment
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.draw.clip
import com.tencent.kuikly.compose.ui.graphics.Color
import com.tencent.kuikly.compose.ui.graphics.Path
import com.tencent.kuikly.compose.ui.graphics.Shape
import com.tencent.kuikly.compose.ui.graphics.StrokeCap
import com.tencent.kuikly.compose.ui.graphics.drawscope.Stroke
import com.tencent.kuikly.compose.ui.text.AnnotatedString
import com.tencent.kuikly.compose.ui.text.SpanStyle
import com.tencent.kuikly.compose.ui.text.TextStyle
import com.tencent.kuikly.compose.ui.unit.Dp
import com.tencent.kuikly.compose.ui.unit.TextUnit
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.window.Popup
import com.tencent.kuikly.compose.ui.window.PopupProperties
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** Kuikly 等价实现：对齐主工程 oinkcompat 的 MD3 兼容签名，让六爻 UI 源码原样复用。 */

data class CompatButtonColors(
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
    val disabledContainerColor: Color = Color.Unspecified,
    val disabledContentColor: Color = Color.Unspecified,
)

object ButtonDefaults {
    @Composable
    fun buttonColors(
        containerColor: Color = Color.Unspecified,
        contentColor: Color = Color.Unspecified,
        disabledContainerColor: Color = Color.Unspecified,
        disabledContentColor: Color = Color.Unspecified,
    ): CompatButtonColors = CompatButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CompatButtonColors? = null,
    shape: Shape = RoundedCornerShape(10.dp),
    contentPadding: PaddingValues? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val bg = if (enabled) colors?.containerColor ?: DestinyTheme.accent
    else colors?.disabledContainerColor ?: DestinyTheme.muted.copy(alpha = 0.35f)
    val fg = if (enabled) colors?.contentColor ?: Color.White
    else colors?.disabledContentColor ?: DestinyTheme.muted
    CompositionLocalProvider(LocalContentColor provides fg) {
        Row(
            modifier = modifier
                .clip(shape)
                .background(bg)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(contentPadding ?: PaddingValues(horizontal = 16.dp, vertical = 10.dp)),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues? = null,
    colors: Any? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(contentPadding ?: PaddingValues(horizontal = 8.dp, vertical = 4.dp)),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    Popup(
        onDismissRequest = onDismissRequest,
        alignment = Alignment.TopCenter,
        properties = PopupProperties(focusable = true),
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Color(0x01000000))
                .clickable(onClick = onDismissRequest),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = modifier
                    .padding(top = 56.dp, bottom = 32.dp)
                    .widthIn(min = 200.dp, max = 340.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DestinyTheme.card)
                    .clickable(enabled = false, onClick = {})
                    .padding(vertical = 4.dp),
                content = content,
            )
        }
    }
}

@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { text() }
}

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable () -> Unit = {},
    title: @Composable () -> Unit = {},
    text: @Composable () -> Unit = {},
    shape: Shape = RoundedCornerShape(18.dp),
    containerColor: Color = Color.Unspecified,
    tonalElevation: Dp = 0.dp,
    titleContentColor: Color = Color.Unspecified,
    textContentColor: Color = Color.Unspecified,
) {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Color(0x99000000))
            .clickable(onClick = onDismissRequest),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = modifier
                .widthIn(min = 280.dp, max = 400.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clickable(enabled = false, onClick = {})
                .clip(shape)
                .background(if (containerColor == Color.Unspecified) DestinyTheme.card else containerColor)
                .padding(20.dp),
        ) {
            title()
            Box(Modifier.padding(top = 8.dp)) {
                LazyColumn(Modifier.heightIn(max = 420.dp)) { item { text() } }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                dismissButton()
                confirmButton()
            }
        }
    }
}

@Composable
fun TabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    indicator: @Composable (List<Any>) -> Unit = {},
    tabs: @Composable () -> Unit,
) {
    com.tencent.kuikly.compose.material3.TabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = modifier,
        containerColor = if (containerColor == Color.Unspecified) Color.Transparent else containerColor,
        contentColor = if (contentColor == Color.Unspecified) DestinyTheme.accent else contentColor,
        indicator = { positions -> indicator(positions) },
        tabs = tabs,
    )
}

object TabRowDefaults {
    @Composable
    fun SecondaryIndicator(modifier: Modifier = Modifier, color: Color = Color.Unspecified, height: Dp = 2.dp) {
        com.tencent.kuikly.compose.material3.TabRowDefaults.SecondaryIndicator(
            modifier = modifier,
            color = if (color == Color.Unspecified) DestinyTheme.accent else color,
            height = height,
        )
    }

    fun Modifier.tabIndicatorOffset(currentTabPosition: Any): Modifier =
        com.tencent.kuikly.compose.material3.TabRowDefaults.run {
            this@tabIndicatorOffset.tabIndicatorOffset(currentTabPosition as TabPosition)
        }
}

fun Modifier.tabIndicatorOffset(currentTabPosition: Any): Modifier =
    com.tencent.kuikly.compose.material3.TabRowDefaults.run {
        this@tabIndicatorOffset.tabIndicatorOffset(currentTabPosition as TabPosition)
    }

@Composable
fun Tab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: @Composable () -> Unit = {},
    icon: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) icon()
        CompositionLocalProvider(
            LocalContentColor provides if (selected) DestinyTheme.accent else DestinyTheme.muted,
        ) { text() }
    }
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    com.tencent.kuikly.compose.material3.Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
    )
}

/** 拼音上标小字样式：Kuikly SpanStyle 构造 internal，用 TextStyle.toSpanStyle 等价。 */
fun pinyinSpanStyle(color: Color, fontSize: TextUnit): SpanStyle =
    TextStyle(color = color, fontSize = fontSize).toSpanStyle()

/** Kuikly 无剪贴板与 SelectionContainer：提供同签名等价实现。 */
class CompatClipboardManager {
    fun setText(text: AnnotatedString) {}
    fun setText(text: String) {}
}

val LocalClipboardManager: ProvidableCompositionLocal<CompatClipboardManager> =
    staticCompositionLocalOf { CompatClipboardManager() }

@Composable
fun SelectionContainer(content: @Composable () -> Unit) = content()

/** 自绘 Feather ChevronLeft：Kuikly 无 compose-icons 与 ImageVector，保持返回按钮视觉。 */
@Composable
fun Icon(
    imageVector: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val stroke = tint.takeIf { it != Color.Unspecified } ?: DestinyTheme.accent
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            when (imageVector) {
                "User" -> {
                    drawCircle(stroke, w * .17f, com.tencent.kuikly.compose.ui.geometry.Offset(w * .5f, h * .30f),
                        style = Stroke(width = w * .085f))
                    moveTo(w * .17f, h * .89f)
                    cubicTo(w * .17f, h * .48f, w * .83f, h * .48f, w * .83f, h * .89f)
                }
                "Calendar" -> {
                    moveTo(w * .14f, h * .22f)
                    lineTo(w * .86f, h * .22f)
                    lineTo(w * .86f, h * .87f)
                    lineTo(w * .14f, h * .87f)
                    close()
                    moveTo(w * .14f, h * .43f)
                    lineTo(w * .86f, h * .43f)
                    for (x in listOf(.32f, .68f)) {
                        moveTo(w * x, h * .12f)
                        lineTo(w * x, h * .30f)
                    }
                }
                "ChevronDown" -> {
                    moveTo(w * .22f, h * .35f)
                    lineTo(w * .50f, h * .65f)
                    lineTo(w * .78f, h * .35f)
                }
                "RefreshCw" -> {
                    moveTo(w * .85f, h * .36f)
                    cubicTo(w * .50f, -h * .20f, -w * .05f, h * .36f, w * .23f, h * .72f)
                    cubicTo(w * .40f, h * .97f, w * .76f, h * .88f, w * .85f, h * .62f)
                    moveTo(w * .85f, h * .15f)
                    lineTo(w * .85f, h * .36f)
                    lineTo(w * .64f, h * .36f)
                }
                "AlignLeft", "feather_list" -> {
                    for (row in listOf(0.28f, 0.50f, 0.72f)) {
                        moveTo(w * 0.20f, h * row)
                        lineTo(w * 0.80f, h * row)
                    }
                }
                "feather_type" -> {
                    moveTo(w * 0.18f, h * 0.78f)
                    lineTo(w * 0.50f, h * 0.22f)
                    lineTo(w * 0.82f, h * 0.78f)
                    moveTo(w * 0.30f, h * 0.60f)
                    lineTo(w * 0.70f, h * 0.60f)
                }
                else -> {
                    moveTo(w * 0.62f, h * 0.22f)
                    lineTo(w * 0.30f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.78f)
                }
            }
        }
        drawPath(path, stroke, style = Stroke(width = size.minDimension * 0.10f, cap = StrokeCap.Round))
    }
}

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.size(40.dp).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
