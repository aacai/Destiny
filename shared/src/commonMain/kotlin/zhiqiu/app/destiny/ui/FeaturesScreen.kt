package zhiqiu.app.destiny.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Moon
import compose.icons.feathericons.Settings
import compose.icons.feathericons.Sun
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.ExperimentalMaterial3Api
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.IconButton
import zhiqiu.app.destiny.oinkcompat.PlainTooltip
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.oinkcompat.TooltipAnchorPosition
import zhiqiu.app.destiny.oinkcompat.TooltipBox
import zhiqiu.app.destiny.oinkcompat.TooltipDefaults
import zhiqiu.app.destiny.oinkcompat.rememberTooltipState
import zhiqiu.app.destiny.profile.CaseType
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.components.DestinyTopBar
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** 功能页：起卦、排盘、阳宅与书架等入口集中在此，存档页只保留记录。 */
@Composable
fun FeaturesScreen(
    onOpenLiuyao: () -> Unit,
    onOpenXiaoLiuRen: () -> Unit,
    onOpenMeiHua: () -> Unit,
    onOpenQimen: () -> Unit,
    onOpenYangZhai: () -> Unit,
    onOpenBooks: () -> Unit,
    onOpenSettings: () -> Unit,
    colorMode: DestinyColorMode = DestinyColorMode.Light,
    onToggleColorMode: (Offset) -> Unit = {},
    bottomInset: Dp = 0.dp,
) {
    var themeButtonCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Column(modifier = Modifier.fillMaxSize().background(DestinyTheme.page)) {
        DestinyTopBar(
            title = AppStrings.t("dock_features"),
            actions = {
                Box(modifier = Modifier.onGloballyPositioned { themeButtonCoords = it }) {
                    FeatureTipIconButton(
                        icon = if (colorMode == DestinyColorMode.Dark) FeatherIcons.Sun else FeatherIcons.Moon,
                        contentDescription = if (colorMode == DestinyColorMode.Dark) AppStrings.dayMode else AppStrings.nightMode,
                        onClick = {
                            val coords = themeButtonCoords
                            val origin = if (coords != null) {
                                val p = coords.positionInRoot()
                                Offset(p.x + coords.size.width / 2f, p.y + coords.size.height / 2f)
                            } else Offset.Zero
                            onToggleColorMode(origin)
                        },
                    )
                }
                FeatureTipIconButton(
                    icon = FeatherIcons.Settings,
                    contentDescription = AppStrings.settings,
                    onClick = onOpenSettings,
                )
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 28.dp + bottomInset),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                FeatureGroup(AppStrings.t("new_divination")) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.LIUYAO), Modifier.weight(1f), onOpenLiuyao)
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.XIAOLIUREN), Modifier.weight(1f), onOpenXiaoLiuRen)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.MEIHUA), Modifier.weight(1f), onOpenMeiHua)
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.QIMEN), Modifier.weight(1f), onOpenQimen)
                    }
                }
            }
            item {
                FeatureGroup(AppStrings.t("quick_tools")) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FeatureTile(AppStrings.yangzhai, Modifier.weight(1f), onOpenYangZhai)
                        FeatureTile(AppStrings.bookshelf, Modifier.weight(1f), onOpenBooks)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = DestinyTheme.ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun FeatureTile(
    label: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    DestinyCard(
        modifier = modifier.clickable(onClick = onClick, role = Role.Button),
        shape = RoundedCornerShape(12.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 18.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                label,
                color = DestinyTheme.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeatureTipIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = { PlainTooltip { Text(contentDescription) } },
        state = rememberTooltipState(),
    ) {
        IconButton(onClick = onClick) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = DestinyTheme.accent)
        }
    }
}
