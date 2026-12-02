package zhiqiu.app.destiny.profile

/**
 * 天 / 人 / 地 三才分组。
 *
 * 只做归档导航分组，不改变 CaseType 在 Room 中的持久化值。
 */
object SanCai {
    const val TIAN = "tian"
    const val REN = "ren"
    const val DI = "di"

    val ALL = listOf(TIAN, REN, DI)

    fun of(caseType: String): String = when (caseType) {
        CaseType.QIMEN -> TIAN
        CaseType.BAZI,
        CaseType.LIUYAO,
        CaseType.XIAOLIUREN,
        CaseType.MEIHUA -> REN

        else -> REN
    }

    fun typesOf(group: String): List<String> = when (group) {
        TIAN -> listOf(CaseType.QIMEN)
        REN -> listOf(CaseType.BAZI, CaseType.LIUYAO, CaseType.XIAOLIUREN, CaseType.MEIHUA)
        else -> emptyList()
    }
}
