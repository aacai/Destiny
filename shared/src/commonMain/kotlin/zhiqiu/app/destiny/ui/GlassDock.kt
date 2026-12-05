package zhiqiu.app.destiny.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kyant.backdrop.Backdrop
import zhiqiu.applewidgets.kmp.liquid.LiquidGlassNavigationBar
import zhiqiu.applewidgets.kmp.layout.TabItem

/** 悬浮底栏条目。 */
data class DockItem(
    val key: String,
    val label: String,
    val icon: String,
)

/**
 * iOS 26/27 风格悬浮玻璃底栏，直接复用 okui 的 [LiquidGlassNavigationBar]
 * （内部是 Kyant0/AndroidLiquidGlass kmp 官方 LiquidBottomTabs 实现）。
 */
@Composable
fun GlassDock(
    modifier: Modifier = Modifier,
    backdrop: Backdrop?,
    items: List<DockItem>,
    current: String,
    onSelect: (String) -> Unit,
    visible: Boolean = true,
    isLightTheme: Boolean = true,
) {
    if (!visible || items.isEmpty() || backdrop == null) return
    val selectedIndex = items.indexOfFirst { it.key == current }.coerceAtLeast(0)
    LiquidGlassNavigationBar(
        tabs = items.map { TabItem(title = it.label, icon = it.icon) },
        selectedIndex = selectedIndex,
        onSelect = { index -> items.getOrNull(index)?.let { onSelect(it.key) } },
        modifier = modifier,
        backdrop = backdrop,
        isLightTheme = isLightTheme,
    )
}
