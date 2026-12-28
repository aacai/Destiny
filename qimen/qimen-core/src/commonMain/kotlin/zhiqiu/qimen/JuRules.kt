package zhiqiu.qimen

/** 上中下元对应局数表的下标。 */
fun yuanOf(branch: Branch): Yuan = when (branch) {
    Branch.Zi, Branch.Wu, Branch.Mao, Branch.You -> Yuan.Shang
    Branch.Yin, Branch.Shen, Branch.Si, Branch.Hai -> Yuan.Zhong
    Branch.Chen, Branch.Xu, Branch.Chou, Branch.Wei -> Yuan.Xia
}

/**
 * 拆补局数。数组顺序是上元、中元、下元。
 * 阳遁冬至到芒种，阴遁夏至到大雪。
 */
fun juOf(termName: String, yuan: Yuan): Int {
    val row = JU_TABLE[termName] ?: error("没有这个节气的局：$termName")
    return row[yuan.ordinal]
}

data class JuInfo(
    val termName: String,
    val dun: Dun,
    val yuan: Yuan,
    val ju: Int,
    val futouLabel: String,
)

/** 阳顺阴逆，局数宫起戊，布戊己庚辛壬癸丁丙乙。下标是宫 ordinal。 */
fun earthStems(ju: Int, yang: Boolean): List<Stem> {
    require(ju in 1..9) { "局数须在 1..9，实际为 $ju" }
    val placed = arrayOfNulls<Stem>(9)
    var number = ju
    for (stem in EARTH_ORDER) {
        placed[number - 1] = stem
        number = stepLuo(number, yang)
    }
    return placed.map { requireNotNull(it) }
}

private fun stepLuo(number: Int, yang: Boolean): Int = when {
    yang -> if (number == 9) 1 else number + 1
    else -> if (number == 1) 9 else number - 1
}

private val EARTH_ORDER = listOf(
    Stem.Wu, Stem.Ji, Stem.Geng, Stem.Xin, Stem.Ren, Stem.Gui, Stem.Ding, Stem.Bing, Stem.Yi,
)

private val JU_TABLE: Map<String, IntArray> = mapOf(
    "冬至" to intArrayOf(1, 7, 4),
    "惊蛰" to intArrayOf(1, 7, 4),
    "小寒" to intArrayOf(2, 8, 5),
    "大寒" to intArrayOf(3, 9, 6),
    "春分" to intArrayOf(3, 9, 6),
    "雨水" to intArrayOf(9, 6, 3),
    "清明" to intArrayOf(4, 1, 7),
    "立夏" to intArrayOf(4, 1, 7),
    "立春" to intArrayOf(8, 5, 2),
    "谷雨" to intArrayOf(5, 2, 8),
    "小满" to intArrayOf(5, 2, 8),
    "芒种" to intArrayOf(6, 3, 9),
    "夏至" to intArrayOf(9, 3, 6),
    "白露" to intArrayOf(9, 3, 6),
    "小暑" to intArrayOf(8, 2, 5),
    "大暑" to intArrayOf(7, 1, 4),
    "秋分" to intArrayOf(7, 1, 4),
    "立秋" to intArrayOf(2, 5, 8),
    "寒露" to intArrayOf(6, 9, 3),
    "立冬" to intArrayOf(6, 9, 3),
    "处暑" to intArrayOf(1, 4, 7),
    "霜降" to intArrayOf(5, 8, 2),
    "小雪" to intArrayOf(5, 8, 2),
    "大雪" to intArrayOf(4, 1, 7),
)
