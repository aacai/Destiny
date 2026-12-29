package zhiqiu.app.destiny.oinkcompat

import com.tencent.kuikly.compose.foundation.clickable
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
fun Card(contentPadding: PaddingValues = PaddingValues(12.dp), content: @Composable () -> Unit) {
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

@Composable
fun Calendar(year: Int, month: Int, selectedDay: Int, onSelectDay: (Int) -> Unit, onMonthChange: (Int, Int) -> Unit) {
    val m = month.coerceIn(1, 12)
    val y = year.coerceIn(1, 9999)
    val days = when (m) {
        2 -> if (y % 400 == 0 || (y % 4 == 0 && y % 100 != 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
    val base = if (m < 3) y - 1 else y
    val offset = (base + base / 4 - base / 100 + base / 400 + listOf(0,3,2,5,0,3,5,1,4,6,2,4)[m-1] + 1) % 7
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(-12, -1, 0, 1, 12).forEach { step ->
                val index = y * 12 + m - 1 + step
                val label = when(step) { -12 -> "«"; -1 -> "‹"; 1 -> "›"; 12 -> "»"; else -> "${y}年${m}月" }
                Text(label, color = DestinyTheme.accent, modifier = Modifier.clickable(enabled = step != 0 && index / 12 in 1..9999) {
                    onMonthChange(index / 12, index % 12 + 1)
                }.padding(8.dp))
            }
        }
        for (row in -1 until (days + offset + 6) / 7) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0..6) {
                    val day = row * 7 + col - offset + 1
                    Box(Modifier.weight(1f).height(32.dp).clickable(enabled = day in 1..days) { onSelectDay(day) },
                        contentAlignment = com.tencent.kuikly.compose.ui.Alignment.Center) {
                        if (row < 0) Text("日一二三四五六"[col].toString(), color = DestinyTheme.muted)
                        else if (day in 1..days) Text(day.toString(), color = if (day == selectedDay) DestinyTheme.accent else DestinyTheme.ink)
                    }
                }
            }
        }
    }
}
