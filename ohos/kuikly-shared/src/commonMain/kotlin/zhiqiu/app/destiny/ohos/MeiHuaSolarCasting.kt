package zhiqiu.meihua

import com.tyme.solar.SolarTime

/** 鸿蒙端公历起卦：与主工程 meihua-core/SolarCasting.kt 同构，当前时刻来自 localSolarTime()。 */
fun castFromSolar(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int = 0,
    question: String = "",
): MeiHuaChart {
    val solar = SolarTime(year, month, day, hour, minute, 0)
    val lunarHour = solar.getLunarHour()
    val lunarDay = lunarHour.getLunarDay()
    val lunarMonthObj = lunarDay.getLunarMonth()
    val lunarYearCycle = lunarMonthObj.getLunarYear().getSixtyCycle()
    val yearBranchName = lunarYearCycle.getEarthBranch().getName()
    val yearBranchNum = branchNumOfLabel(yearBranchName)
    val hourIdx0 = lunarHour.getIndexInDay() % 12
    val hourBranchNum = hourIdx0 + 1
    val lunarMonth = kotlin.math.abs(lunarMonthObj.month)
    return castFromLunar(
        yearBranchNum = yearBranchNum,
        lunarMonth = lunarMonth,
        lunarDay = lunarDay.day,
        hourBranchNum = hourBranchNum,
        isLeapMonth = lunarMonthObj.month < 0,
        yearBranchLabel = yearBranchName,
        hourBranchLabel = BRANCH_LABELS[hourIdx0],
        solarText = formatSolar(year, month, day, hour, minute),
        question = question,
    )
}

fun castNow(question: String = ""): MeiHuaChart {
    val now = zhiqiu.iztro.ui.localSolarTime()
    return castFromSolar(now.year, now.month, now.day, now.hour, now.minute, question)
}

private fun formatSolar(year: Int, month: Int, day: Int, hour: Int, minute: Int): String =
    "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-" +
        "${day.toString().padStart(2, '0')} ${hour.toString().padStart(2, '0')}:" +
        minute.toString().padStart(2, '0')
