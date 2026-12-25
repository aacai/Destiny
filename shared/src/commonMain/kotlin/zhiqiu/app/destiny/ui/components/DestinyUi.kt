package zhiqiu.app.destiny.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** 全站圆角基线：表面 18dp、控件 16dp、胶囊 50dp。 */
val DestinyCardCorner = RoundedCornerShape(18.dp)
val DestinyControlCorner = RoundedCornerShape(16.dp)
val DestinyPillCorner = RoundedCornerShape(50)

/** 统一页面顶栏：标题、副标题、返回位和右侧操作区都从这里出。 */
@Composable
fun DestinyTopBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val theme = DestinyTheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigationIcon != null) {
            navigationIcon()
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = theme.ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = theme.muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.End, content = actions)
    }
}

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

/** 统一筛选 chip。 */
@Composable
fun DestinyChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = DestinyControlCorner
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) theme.accent else theme.panel)
            .border(1.dp, if (selected) theme.accent else theme.line, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else theme.ink,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

/** 统一输入框，保留 leading/trailing 图标位和键盘动作。 */
@Composable
fun DestinyInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val theme = DestinyTheme
    val shape = DestinyControlCorner
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.panel)
            .border(1.dp, theme.line, shape)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        singleLine = singleLine,
        textStyle = TextStyle(color = theme.ink, fontSize = 13.sp),
        cursorBrush = SolidColor(theme.accent),
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(10.dp))
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, color = theme.muted, fontSize = 13.sp)
                    }
                    innerTextField()
                }
                if (trailingIcon != null) {
                    Spacer(Modifier.width(8.dp))
                    trailingIcon()
                }
            }
        },
    )
}

@Composable
fun DestinyPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    Box(
        modifier = modifier
            .clip(DestinyControlCorner)
            .background(if (enabled) theme.accent else theme.panel)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = if (enabled) Color.White else theme.muted,
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color.White else theme.muted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun DestinyGhostButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = DestinyControlCorner
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, theme.line, shape)
            .background(theme.panel)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = theme.muted,
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(text, color = theme.ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/** 统一对话框按钮外观：加大点击区与字号，圆角对齐控件档 16dp。 */
@Composable
fun DestinyDialogButtonSurface(
    text: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val theme = DestinyTheme
    val shape = DestinyControlCorner
    val fill = if (primary) (if (danger) theme.danger else theme.accent) else theme.panel
    val stroke = if (primary) fill else theme.line
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(1.dp, stroke, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (primary) Color.White else theme.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** 等分排布的对话框按钮（用于自定义 Row 布局）。 */
@Composable
fun RowScope.DestinyDialogButton(
    text: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) = DestinyDialogButtonSurface(
    text = text,
    primary = primary,
    modifier = modifier.weight(1f),
    enabled = enabled,
    onClick = onClick,
)
