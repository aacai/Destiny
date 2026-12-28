package zhiqiu.app.destiny.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import zhiqiu.app.destiny.ui.theme.DestinyTheme

val DestinyCardCorner = RoundedCornerShape(18.dp)

/** 统一卡片表面：圆角、背景和描边全部取 Destiny token。 */
@Composable
fun DestinyCard(
    modifier: Modifier = Modifier,
    shape: Shape = DestinyCardCorner,
    content: @Composable BoxScope.() -> Unit,
) {
    val theme = DestinyTheme
    Box(
        modifier
            .clip(shape)
            .background(theme.card)
            .border(1.dp, theme.line, shape),
        content = content,
    )
}
