package zhiqiu.app.destiny.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ChevronLeft
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** 宿主页统一返回按钮：纯 chevron、accent 色、44dp 触控区。 */
@Composable
fun IosBackButton(
    onClick: () -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = DestinyTheme.accent,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = FeatherIcons.ChevronLeft,
            contentDescription = label ?: "返回",
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}
