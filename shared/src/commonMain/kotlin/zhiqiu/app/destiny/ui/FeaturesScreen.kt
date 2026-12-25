package zhiqiu.app.destiny.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.basic.TooltipBox
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.IconButton
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.profile.CaseType
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.components.DestinyTopBar
import zhiqiu.app.destiny.ui.theme.DestinyColorMode
import zhiqiu.app.destiny.ui.theme.DestinyColors
import zhiqiu.app.destiny.ui.theme.DestinyTheme

private val HeroCardCorner = RoundedCornerShape(18.dp)
private val CardShadowColor = Color(0x1A6B5E4B)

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
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp + bottomInset),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            item { CompactHero() }
            item {
                FeatureGroup(AppStrings.t("new_divination")) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.LIUYAO), Modifier.weight(1f), onOpenLiuyao)
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.XIAOLIUREN), Modifier.weight(1f), onOpenXiaoLiuRen)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.MEIHUA), Modifier.weight(1f), onOpenMeiHua)
                        FeatureTile(AppStrings.caseTypeLabel(CaseType.QIMEN), Modifier.weight(1f), onOpenQimen)
                    }
                }
            }
            item {
                FeatureGroup(AppStrings.t("quick_tools")) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FeatureTile(AppStrings.yangzhai, Modifier.weight(1f), onOpenYangZhai)
                        FeatureTile(AppStrings.bookshelf, Modifier.weight(1f), onOpenBooks)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactHero(modifier: Modifier = Modifier) {
    val theme = DestinyTheme
    DestinyCard(
        modifier = modifier.shadow(
            elevation = 10.dp,
            shape = HeroCardCorner,
            ambientColor = CardShadowColor,
            spotColor = CardShadowColor,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            contentAlignment = Alignment.Center,
        ) {
            HeroLineAnchor(modifier = Modifier.size(104.dp), theme = theme)
        }
    }
}

@Composable
private fun HeroLineAnchor(modifier: Modifier, theme: DestinyColors) {
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.minDimension / 2f - 4.dp.toPx()
        val innerR = outerR * 0.56f
        drawCircle(
            color = theme.accent.copy(alpha = 0.5f),
            radius = outerR,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = theme.accent.copy(alpha = 0.25f),
            radius = innerR,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )
        val barW = outerR * 0.62f
        val barGap = outerR * 0.4f
        for (i in -1..1) {
            val y = center.y + i * barGap
            drawLine(
                color = theme.accent.copy(alpha = 0.8f),
                start = Offset(center.x - barW / 2f, y),
                end = Offset(center.x + barW / 2f, y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun FeatureGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(title, color = DestinyTheme.ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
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
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = HeroCardCorner,
                ambientColor = CardShadowColor,
                spotColor = CardShadowColor,
            )
            .clickable(onClick = onClick, role = Role.Button),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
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
