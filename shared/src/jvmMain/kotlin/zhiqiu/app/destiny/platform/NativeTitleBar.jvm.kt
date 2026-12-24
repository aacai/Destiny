package zhiqiu.app.destiny.platform

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.awt.Frame
import java.awt.MouseInfo
import java.awt.Point
import java.awt.event.WindowEvent
import javax.swing.JFrame
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme

private val isMacOs: Boolean = System.getProperty("os.name", "").contains("Mac", ignoreCase = true)
private val isWindows: Boolean = System.getProperty("os.name", "").contains("Win", ignoreCase = true)

private val WindowsTitleBarHeight = 36.dp
private val WindowButtonWidth = 44.dp

private enum class WindowGlyph { Minimize, Maximize, Close }

@Composable
actual fun NativeTitleBarSync(mode: DestinyColorMode) {
    if (!isMacOs) return
    LaunchedEffect(mode) {
        Frame.getFrames().filterIsInstance<JFrame>().forEach { frame ->
            val root = frame.rootPane
            root.putClientProperty("apple.awt.fullWindowContent", true)
            root.putClientProperty("apple.awt.transparentTitleBar", true)
            root.putClientProperty(
                "apple.awt.windowAppearance",
                when (mode) {
                    DestinyColorMode.Dark -> "darkAqua"
                    DestinyColorMode.Light -> "aqua"
                },
            )
            frame.title = ""
            frame.repaint()
        }
    }
}

@Composable
actual fun NativeTitleBar(mode: DestinyColorMode) {
    if (!isWindows) return
    val theme = DestinyTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(WindowsTitleBarHeight)
            .background(theme.page),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowDrag(::toggleMaximize),
        )
        WindowGlyphButton(WindowGlyph.Minimize, theme.panel, theme.ink, ::minimizeWindow)
        WindowGlyphButton(WindowGlyph.Maximize, theme.panel, theme.ink, ::toggleMaximize)
        WindowGlyphButton(WindowGlyph.Close, theme.danger, Color.White, ::closeWindow)
    }
}

/** 按住拖动无边框窗口，双击切换最大化。 */
private fun Modifier.windowDrag(onDoubleClick: () -> Unit): Modifier = pointerInput(Unit) {
    var lastClickTime = 0L
    awaitPointerEventScope {
        while (true) {
            awaitFirstDown()
            val frame = currentFrame() ?: continue
            val startMouse = MouseInfo.getPointerInfo().location
            val startLocation = frame.location
            var moved = false
            while (true) {
                val event = awaitPointerEvent()
                if (event.changes.all { !it.pressed }) break
                val current = MouseInfo.getPointerInfo().location
                val dx = current.x - startMouse.x
                val dy = current.y - startMouse.y
                if (dx != 0 || dy != 0) moved = true
                frame.location = Point(startLocation.x + dx, startLocation.y + dy)
            }
            if (!moved) {
                val now = System.currentTimeMillis()
                if (now - lastClickTime < 350L) {
                    onDoubleClick()
                    lastClickTime = 0L
                } else {
                    lastClickTime = now
                }
            }
        }
    }
}

@Composable
private fun WindowGlyphButton(
    glyph: WindowGlyph,
    hoverColor: Color,
    hoverTint: Color,
    onClick: () -> Unit,
) {
    var hovered by remember { mutableStateOf(false) }
    val tint = if (hovered) hoverTint else DestinyTheme.muted
    Box(
        modifier = Modifier
            .width(WindowButtonWidth)
            .fillMaxHeight()
            .background(if (hovered) hoverColor else Color.Transparent)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        when (awaitPointerEvent().type) {
                            PointerEventType.Enter -> hovered = true
                            PointerEventType.Exit -> hovered = false
                        }
                    }
                }
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val s = size
            val stroke = 1.4.dp.toPx()
            when (glyph) {
                WindowGlyph.Minimize -> drawLine(
                    color = tint,
                    start = Offset(s.width * 0.15f, s.height / 2f),
                    end = Offset(s.width * 0.85f, s.height / 2f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                WindowGlyph.Maximize -> {
                    val inset = s.minDimension * 0.18f
                    drawRect(
                        color = tint,
                        topLeft = Offset(inset, inset),
                        size = Size(s.width - inset * 2f, s.height - inset * 2f),
                        style = Stroke(width = stroke),
                    )
                }
                WindowGlyph.Close -> {
                    val inset = s.minDimension * 0.18f
                    drawLine(
                        color = tint,
                        start = Offset(inset, inset),
                        end = Offset(s.width - inset, s.height - inset),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = tint,
                        start = Offset(s.width - inset, inset),
                        end = Offset(inset, s.height - inset),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

private fun currentFrame(): JFrame? =
    Frame.getFrames().filterIsInstance<JFrame>().firstOrNull()

private fun minimizeWindow() {
    currentFrame()?.extendedState = Frame.ICONIFIED
}

private fun toggleMaximize() {
    currentFrame()?.let { frame ->
        frame.extendedState = if (frame.extendedState and Frame.MAXIMIZED_BOTH != 0) {
            Frame.NORMAL
        } else {
            Frame.MAXIMIZED_BOTH
        }
    }
}

private fun closeWindow() {
    currentFrame()?.let { frame ->
        frame.dispatchEvent(WindowEvent(frame, WindowEvent.WINDOW_CLOSING))
    }
}

actual val TitleBarBandHeight: Dp
    get() = when {
        isMacOs -> 28.dp
        isWindows -> WindowsTitleBarHeight
        else -> 0.dp
    }
