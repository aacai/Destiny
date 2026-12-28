package zhiqiu.app.destiny.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.applewidgets.kmp.liquid.LiquidGlassPill

internal data class DockItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
internal fun GlassDock(
    backdrop: Backdrop?,
    items: List<DockItem>,
    current: String?,
    onSelect: (String) -> Unit,
    wideLayout: Boolean = false,
    applyWindowInsets: Boolean = true,
    modifier: Modifier = Modifier,
) {
    LiquidGlassPill(
        modifier = modifier
            .then(
                if (applyWindowInsets) {
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                } else Modifier,
            )
            .padding(start = 12.dp, end = 12.dp, bottom = DockBottomMargin)
            .widthIn(max = if (wideLayout) 640.dp else 328.dp)
            .fillMaxWidth(),
        backdrop = backdrop,
    ) {
        DockContent(items.map { DockTab(it.route, it.label) }, current, onSelect, wideLayout) { route, tint ->
            Icon(items.first { it.route == route }.icon, contentDescription = null, tint = tint,
                modifier = Modifier.size(if (wideLayout) 17.dp else 15.dp))
        }
    }
}
