package zhiqiu.app.destiny.ui.theme

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import kotlin.math.sqrt

/**
 * Telegram 风格主题揭示层。
 *
 * - 切夜间：旧主题底色从按钮处被圆孔挖开，露出下面已切换的新主题。
 * - 切日间：旧主题底色收缩到按钮处，露出下面已切换的新主题。
 *
 * 当前 Compose 版本没有稳定的画面截图 API，因此用旧主题底色代替截图；
 * 动画节奏和圆形揭示方向与 Telegram 一致。
 */
@Composable
fun ThemeRevealOverlay(
    oldColor: Color,
    origin: Offset,
    toDark: Boolean,
    progress: Float,
) {
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    if (oldColor == Color.Unspecified) return@onDrawWithContent

                    val dx = maxOf(origin.x, size.width - origin.x)
                    val dy = maxOf(origin.y, size.height - origin.y)
                    val maxRadius = sqrt(dx * dx + dy * dy)
                    val radius = if (toDark) maxRadius * progress else maxRadius * (1f - progress)
                    val fill = oldColor.copy(alpha = 0.96f)

                    if (toDark) {
                        val path = Path().apply {
                            addRect(Rect(0f, 0f, size.width, size.height))
                            addOval(
                                Rect(
                                    left = origin.x - radius,
                                    top = origin.y - radius,
                                    right = origin.x + radius,
                                    bottom = origin.y + radius,
                                ),
                            )
                            fillType = PathFillType.EvenOdd
                        }
                        drawPath(path, fill)
                    } else {
                        drawCircle(
                            color = fill,
                            radius = radius,
                            center = origin,
                        )
                    }
                }
            },
    )
}
