package zhiqiu.app.destiny.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import zhiqiu.app.destiny.ui.theme.DestinyColorMode

/**
 * 将 macOS 原生标题栏融入应用主题（白色条消失）。
 * 非 JVM 平台或桌面无 JFrame 时 no-op。
 */
@Composable
expect fun NativeTitleBarSync(mode: DestinyColorMode)

/**
 * Windows 无边框窗口的自绘标题栏：与页面同色，可拖动、双击最大化，右侧窗口按钮。
 * 其余平台 no-op（macOS 用原生透明标题栏，移动端/Web 无桌面标题栏）。
 */
@Composable
expect fun NativeTitleBar(mode: DestinyColorMode)

/**
 * 桌面标题栏占用的顶部色带高度：macOS 红绿灯 28.dp、Windows 自绘栏 36.dp，
 * 由宿主统一留出，各页面顶栏因此不必再逐个避让；其他平台 0.dp。
 */
expect val TitleBarBandHeight: Dp
