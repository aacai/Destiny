package zhiqiu.app.destiny.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.theme.DestinyColors
import zhiqiu.app.destiny.ui.theme.DestinyTheme

private val HeroCardCorner = RoundedCornerShape(18.dp)
private val CardShadowColor = Color(0x1A6B5E4B)

internal data class FeatureAction(val label: String, val open: () -> Unit)
internal data class FeatureSection(val title: String, val actions: List<FeatureAction>)

@Composable
internal fun FeatureContent(
    sections: List<FeatureSection>,
    bottomInset: Dp,
    state: LazyListState = rememberLazyListState(),
    afterHero: (@Composable () -> Unit)? = null,
) {
    LazyColumn(
        state = state,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        item { CompactHero() }
        if (afterHero != null) item { afterHero() }
        sections.forEach { section ->
            item {
                FeatureGroup(section.title) {
                    section.actions.chunked(2).forEachIndexed { index, pair ->
                        if (index > 0) Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            pair.forEach { action ->
                                FeatureTile(action.label, Modifier.weight(1f), action.open)
                            }
                        }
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
