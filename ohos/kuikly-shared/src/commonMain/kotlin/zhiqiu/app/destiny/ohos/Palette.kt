package zhiqiu.app.destiny.ui.theme

import androidx.compose.runtime.Composable
import zhiqiu.applewidgets.kmp.oink.theme.LocalOinkColors
import zhiqiu.applewidgets.kmp.oink.theme.OinkColors

class DestinyColors(colors: OinkColors) {
    val male = com.tencent.kuikly.compose.ui.graphics.Color(if (colors.isDark) 0xFF64B5F6 else 0xFF4A90D9)
    val female = com.tencent.kuikly.compose.ui.graphics.Color(if (colors.isDark) 0xFFEF9A9A else 0xFFE57373)
    val ink = colors.text
    val muted = colors.text2
    val page = colors.bg
    val panel = colors.well
    val card = colors.card
    val line = colors.line2
    val accent = colors.accent
}

val DestinyTheme: DestinyColors @Composable get() = DestinyColors(LocalOinkColors.current)

val LocalDestinyColorMode = androidx.compose.runtime.staticCompositionLocalOf { DestinyColorMode.Light }
