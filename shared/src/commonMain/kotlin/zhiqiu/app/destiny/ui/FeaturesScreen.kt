package zhiqiu.app.destiny.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Moon
import compose.icons.feathericons.Settings
import compose.icons.feathericons.Sun
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.basic.TooltipBox
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.IconButton
import zhiqiu.app.destiny.profile.CaseType
import zhiqiu.app.destiny.ui.components.DestinyTopBar
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** 功能页：紧凑 Hero 定调，起卦与快捷入口集中在此，存档页只保留记录。 */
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
        FeatureContent(
            sections = listOf(
                FeatureSection(AppStrings.t("new_divination"), listOf(
                    FeatureAction(AppStrings.caseTypeLabel(CaseType.LIUYAO), onOpenLiuyao),
                    FeatureAction(AppStrings.caseTypeLabel(CaseType.XIAOLIUREN), onOpenXiaoLiuRen),
                    FeatureAction(AppStrings.caseTypeLabel(CaseType.MEIHUA), onOpenMeiHua),
                    FeatureAction(AppStrings.caseTypeLabel(CaseType.QIMEN), onOpenQimen),
                )),
                FeatureSection(AppStrings.t("quick_tools"), listOf(
                    FeatureAction(AppStrings.yangzhai, onOpenYangZhai),
                    FeatureAction(AppStrings.bookshelf, onOpenBooks),
                )),
            ),
            bottomInset = bottomInset,
        )
    }
}

@Composable
private fun FeatureTipIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    TooltipBox(
        text = contentDescription,
        positioning = TooltipAnchorPosition.Below,
        containerColor = DestinyTheme.ink,
        contentColor = DestinyTheme.page,
    ) {
        IconButton(onClick = onClick) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = DestinyTheme.accent)
        }
    }
}
