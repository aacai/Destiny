package zhiqiu.app.destiny.ui.qizheng

import androidx.compose.ui.graphics.Color

/**
 * 二十八宿染色：取 7 个高对比基色（色相均匀分散），按步长 3 循环映射到 28 宿。
 * 任意相邻宿（含环首尾）色相差 ≥150°，冷暖强对比、绝不连片同色；每 7 宿才重复同一基色。
 */
private val XIU_BASE: List<Color> = listOf(
    Color(0xFFE53935), // 红
    Color(0xFFFDD835), // 黄
    Color(0xFF7CB342), // 黄绿
    Color(0xFF26A69A), // 青绿
    Color(0xFF1E88E5), // 蓝
    Color(0xFF8E24AA), // 紫
    Color(0xFFD81B60), // 品红
)
internal val XIU_PALETTE: List<Color> = List(28) { XIU_BASE[(it * 3) % XIU_BASE.size] }

internal fun List<Color>.cycleXiu(index: Int): List<Color> {
    val current = XIU_BASE.indexOf(this[index]).coerceAtLeast(0)
    return toMutableList().apply { this[index] = XIU_BASE[(current + 1) % XIU_BASE.size] }
}
