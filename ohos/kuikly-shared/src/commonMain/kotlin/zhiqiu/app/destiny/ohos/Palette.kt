package zhiqiu.app.destiny.ui.theme

import androidx.compose.runtime.Composable
import zhiqiu.applewidgets.kmp.oink.theme.LocalOinkColors
import zhiqiu.applewidgets.kmp.oink.theme.OinkColors

class DestinyColors(colors: OinkColors) {
    val ink = colors.text
    val muted = colors.text2
    val page = colors.bg
    val panel = colors.well
    val card = colors.card
    val line = colors.line2
    val accent = colors.accent
}

val DestinyTheme: DestinyColors @Composable get() = DestinyColors(LocalOinkColors.current)
