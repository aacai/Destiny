package zhiqiu.meihua

import com.tyme.solar.SolarTime
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** 由阳历时刻起卦：年支取农历年（正月初一换年），非立春八字年。 */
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
    // 子=0…亥=11 → 梅花序 +1；夜子时仍归子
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
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    @Suppress("DEPRECATION")
    return castFromSolar(now.year, now.monthNumber, now.dayOfMonth, now.hour, now.minute, question)
}

private fun formatSolar(year: Int, month: Int, day: Int, hour: Int, minute: Int): String =
    "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-" +
        "${day.toString().padStart(2, '0')} ${hour.toString().padStart(2, '0')}:" +
        minute.toString().padStart(2, '0')
