package zhiqiu.app.destiny.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import zhiqiu.applewidgets.kmp.liquid.LiquidGlassPill
import zhiqiu.applewidgets.kmp.liquid.LiquidGlassTone
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.Text

/** 悬浮底栏条目。 */
data class DockItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * iOS 26/27 风格悬浮玻璃底栏。
 * 玻璃本体复用 okui 的 [LiquidGlassPill]（基于 Kyant backdrop：vibrancy + blur + lens），
 * 采样整页背景；条目用 Tabler 矢量图标，选中态高亮。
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
    if (!visible || items.isEmpty()) return
    val accent = Color(0xFF0A84FF)
    val selectedTint = Color(0xFF8A8A8E)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.add(WindowInsets.displayCutout))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        LiquidGlassPill(
            modifier = Modifier.fillMaxWidth(),
            tone = LiquidGlassTone.Regular,
            backdrop = backdrop,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    DockTab(
                        icon = item.icon,
                        label = item.label,
                        selected = item.key == current,
                        accent = accent,
                        muted = selectedTint,
                        onClick = { onSelect(item.key) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.DockTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    muted: Color,
    onClick: () -> Unit,
) {
    val tint by animateColorAsState(if (selected) accent else muted)
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier.size(if (selected) 28.dp else 26.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        }
        Text(text = label, color = tint, fontSize = 10.sp)
    }
}
