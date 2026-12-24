package zhiqiu.app.destiny.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Plus
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.Icon
import zhiqiu.app.destiny.oinkcompat.PlainTooltip
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import kotlin.math.roundToInt

private val FabSize = 56.dp
private val FabEdgeMargin = 16.dp
private const val DragThresholdPx = 10f

/** 悬浮可拖拽的新建命例按钮：轻点新建，拖动调整位置，松手后由 [onOffsetChange] 持久化。 */
@Composable
fun DraggableAddFab(
    savedOffset: Offset?,
    onOffsetChange: (Offset) -> Unit,
    onClick: () -> Unit,
    bottomInset: Dp = 0.dp,
) {
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val fabPx = with(density) { FabSize.toPx() }
    val edgePx = with(density) { FabEdgeMargin.toPx() }
    val bottomGapPx = with(density) { (bottomInset + FabEdgeMargin).toPx() }

    fun clamp(o: Offset): Offset = Offset(
        x = o.x.coerceIn(edgePx, (windowSize.width - fabPx - edgePx).coerceAtLeast(edgePx)),
        y = o.y.coerceIn(edgePx, (windowSize.height - fabPx - bottomGapPx).coerceAtLeast(edgePx)),
    )

    val defaultOffset = clamp(Offset(windowSize.width - fabPx - edgePx, windowSize.height - fabPx - bottomGapPx))
    val pos = remember { mutableStateOf(savedOffset?.let(::clamp) ?: defaultOffset) }
    var hovered by remember { mutableStateOf(false) }

    LaunchedEffect(savedOffset, windowSize) {
        pos.value = savedOffset?.let(::clamp) ?: defaultOffset
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(pos.value.x.roundToInt(), pos.value.y.roundToInt()) }
            .size(FabSize),
    ) {
        if (hovered) {
            val showBelow = pos.value.y < with(density) { 52.dp.toPx() }
            Box(
                modifier = Modifier
                    .align(if (showBelow) Alignment.BottomCenter else Alignment.TopCenter)
                    .offset(y = if (showBelow) 36.dp else (-36).dp)
                    .clip(RoundedCornerShape(6.dp)),
            ) {
                PlainTooltip { Text(AppStrings.newLifeCase, fontSize = 12.sp) }
            }
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(DestinyTheme.accent)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            when (awaitPointerEvent().type) {
                                PointerEventType.Enter -> hovered = true
                                PointerEventType.Exit -> hovered = false
                            }
                        }
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val origin = pos.value
                            var dragged = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (!change.pressed) break
                                val next = clamp(origin + (change.position - down.position))
                                pos.value = next
                                if ((next - origin).getDistance() > DragThresholdPx) dragged = true
                                change.consume()
                            }
                            if (dragged) onOffsetChange(pos.value) else onClick()
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = FeatherIcons.Plus,
                contentDescription = AppStrings.newLifeCase,
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
