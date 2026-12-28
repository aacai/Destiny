package zhiqiu.qimen

import com.tyme.sixtycycle.SixtyCycle
import com.tyme.solar.SolarDay
import com.tyme.solar.SolarTime

/**
 * 拆补：符头是日柱当日或向前最近的甲、己日。
 * 元看符头地支，局看符头日界起点所在的节气，不看排盘时刻已经交节没有。
 */
fun resolveJu(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    boundary: DayBoundary,
    method: JuMethod = JuMethod.ChaiBu,
): JuInfo {
    require(method == JuMethod.ChaiBu) { "第一期只排拆补" }
    val time = SolarTime(year, month, day, hour, minute, 0)
    val chartDay = chartSolarDay(time, boundary)
    val futou = futouDay(chartDay)
    val term = futouStart(futou, boundary).getTerm()
    val futouCycle = futou.getSixtyCycleDay().getSixtyCycle()
    val yuan = yuanOf(branchOf(futouCycle))
    val name = term.getName()
    return JuInfo(
        termName = name,
        dun = if (term.getIndex() < 12) Dun.Yang else Dun.Yin,
        yuan = yuan,
        ju = juOf(name, yuan),
        futouLabel = futouCycle.getName(),
    )
}

/** 年柱立春换、月柱交节换，取自 tyme 的节气四柱；日柱、时柱按日界另算。 */
fun pillarsOf(time: SolarTime, boundary: DayBoundary): List<Pillar> {
    val cycleHour = time.getSixtyCycleHour()
    val civil = time.getSolarDay().getSixtyCycleDay().getSixtyCycle()
    val dayCycle = if (boundary == DayBoundary.Hour23 && time.hour >= 23) civil.next(1) else civil
    val day = pillarOf(dayCycle)
    val branchIndex = if (time.hour == 23) 0 else (time.hour + 1) / 2
    val branch = Branch.entries[branchIndex]
    // 五鼠遁：甲己→甲子、乙庚→丙子、丙辛→戊子、丁壬→庚子、戊癸→壬子，再按时支顺推，干序取模 10。
    val stem = Stem.entries[((day.stem.ordinal % 5) * 2 + branchIndex) % 10]
    return listOf(
        pillarOf(cycleHour.getYear()),
        pillarOf(cycleHour.getMonth()),
        day,
        Pillar(stem, branch),
    )
}

private fun chartSolarDay(time: SolarTime, boundary: DayBoundary): SolarDay {
    val day = time.getSolarDay()
    return if (boundary == DayBoundary.Hour23 && time.hour >= 23) day.next(1) else day
}

private fun futouDay(day: SolarDay): SolarDay {
    var cursor = day
    while (cursor.getSixtyCycleDay().getSixtyCycle().getHeavenStem().getIndex() !in FU_TOU_STEMS) {
        cursor = cursor.next(-1)
    }
    return cursor
}

/** 符头日的日界起点。交节若落在这一天的后半段，符头仍属上一节气。 */
private fun futouStart(futou: SolarDay, boundary: DayBoundary): SolarTime {
    return if (boundary == DayBoundary.Hour23) {
        val prev = futou.next(-1)
        SolarTime(prev.year, prev.month, prev.day, 23, 0, 0)
    } else {
        SolarTime(futou.year, futou.month, futou.day, 0, 0, 0)
    }
}

private fun pillarOf(cycle: SixtyCycle): Pillar = Pillar(stemOf(cycle), branchOf(cycle))

private fun stemOf(cycle: SixtyCycle): Stem = Stem.entries[cycle.getHeavenStem().getIndex()]

private fun branchOf(cycle: SixtyCycle): Branch = Branch.entries[cycle.getEarthBranch().getIndex()]

private val FU_TOU_STEMS = intArrayOf(0, 5)
