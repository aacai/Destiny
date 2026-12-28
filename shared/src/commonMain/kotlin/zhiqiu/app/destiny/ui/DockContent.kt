package zhiqiu.app.destiny.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.theme.DestinyTheme

private val DockItemHeight = 44.dp
private val WideDockItemHeight = 48.dp
private val DockInnerPadding = 4.dp
internal val DockBottomMargin = 10.dp
internal val GlassDockContentInset = WideDockItemHeight + DockInnerPadding * 2 + DockBottomMargin + 8.dp

internal data class DockTab(val route: String, val label: String)

@Composable
internal fun DockContent(
    items: List<DockTab>,
    current: String?,
    onSelect: (String) -> Unit,
    wideLayout: Boolean,
    icon: @Composable (String, Color) -> Unit,
) {
    val colors = DestinyTheme
    val itemHeight = if (wideLayout) WideDockItemHeight else DockItemHeight
    Row(
        modifier = Modifier.fillMaxWidth().padding(DockInnerPadding).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEach { item ->
            val selected = item.route == current
            val tint = if (selected) colors.accent else colors.ink
            Row(
                modifier = Modifier.weight(1f)
                    .height(itemHeight)
                    .clip(CircleShape)
                    .background(if (selected) colors.accent.copy(alpha = 0.13f) else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(item.route) })
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(if (wideLayout) 8.dp else 5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon(item.route, tint)
                Text(
                    item.label,
                    color = tint,
                    fontSize = if (wideLayout) 13.sp else 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
