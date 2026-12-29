package zhiqiu.app.destiny.oinkcompat

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.ScrollState
import com.tencent.kuikly.compose.foundation.gestures.*
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.draw.clipToBounds
import com.tencent.kuikly.compose.ui.input.pointer.pointerInput
import com.tencent.kuikly.compose.ui.layout.layout
import com.tencent.kuikly.compose.ui.unit.*
import kotlinx.coroutines.launch
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.theme.DestinyTheme

data class ChartWindow(val containerSize: IntSize)
val LocalWindowInfo = staticCompositionLocalOf<ChartWindow> { error("Missing chart size") }

private val chartOffsets = mutableStateMapOf<ScrollState, Float>()

/** Kuikly ScrollState.maxValue 为 internal，animateScrollTo 无效；由兼容层统一驱动程序化滚动。 */
fun requestChartScrollTo(state: ScrollState, value: Int) {
    chartOffsets[state] = value.coerceAtLeast(0).toFloat()
}

@Composable
fun Section(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, color = DestinyTheme.muted, modifier = Modifier.padding(6.dp))
        content()
    }
}

@Composable
fun Card(contentPadding: PaddingValues, content: @Composable () -> Unit) {
    DestinyCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(contentPadding)) { content() } }
}

@Composable
fun Modifier.verticalScroll(state: ScrollState) = chartScroll(state, true)
@Composable
fun Modifier.horizontalScroll(state: ScrollState) = chartScroll(state, false)

@Composable
private fun Modifier.chartScroll(state: ScrollState, vertical: Boolean): Modifier {
    DisposableEffect(state) { onDispose { chartOffsets.remove(state) } }
    var limit by remember(state) { mutableIntStateOf(0) }
    val drag = rememberDraggableState { delta ->
        chartOffsets[state] = ((chartOffsets[state] ?: 0f) - delta).coerceIn(0f, limit.toFloat())
    }
    return clipToBounds().draggable(drag, if (vertical) Orientation.Vertical else Orientation.Horizontal,
        enabled = limit > 0).layout { measurable, bounds ->
        val child = measurable.measure(if (vertical) bounds.copy(maxHeight = Constraints.Infinity)
            else bounds.copy(maxWidth = Constraints.Infinity))
        val w = minOf(bounds.maxWidth, child.width)
        val h = minOf(bounds.maxHeight, child.height)
        limit = if (vertical) child.height - h else child.width - w
        layout(w, h) {
            val shift = -(chartOffsets[state] ?: 0f).toInt().coerceAtMost(limit)
            child.place(if (vertical) 0 else shift, if (vertical) shift else 0)
        }
    }
}

@Composable
fun Modifier.transformable(state: TransformableState): Modifier {
    val scope = rememberCoroutineScope()
    return pointerInput(state) {
        detectTransformGestures { _, pan, zoom, rotation ->
            scope.launch { state.transform { transformBy(zoom, pan, rotation) } }
        }
    }
}
