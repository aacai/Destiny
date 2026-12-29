package zhiqiu.liuyao

import com.tyme.solar.SolarTime
import zhiqiu.iztro.ui.localSolarTime

/**
 * 鸿蒙端历法换算：与主工程 SolarCasting.kt 的 dayInfoFromSolar 完全同源（tyme4kt）。
 * 主工程版本因 kotlinx.datetime 无 ohosArm64 产物被 exclude，此处仅替换当前时间来源。
 */
fun dayInfoFromSolar(year: Int, month: Int, day: Int, hour: Int, minute: Int): DayInfo {
    val solar = SolarTime(year, month, day, hour, minute, 0)
    val eight = solar.getLunarHour().getEightChar()
    val yearPillar = eight.getYear()
    val monthPillar = eight.getMonth()
    val dayPillar = eight.getDay()
    val hourPillar = eight.getHour()
    val dStem = stemOf(dayPillar.getHeavenStem().getName())
    val dBranch = branchOf(dayPillar.getEarthBranch().getName())
    val lunarDay = solar.getSolarDay().getLunarDay()
    val lunarMonthName = lunarDay.getLunarMonth().getName()
    return DayInfo(
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
        yearStem = stemOf(yearPillar.getHeavenStem().getName()),
        yearBranch = branchOf(yearPillar.getEarthBranch().getName()),
        monthStem = stemOf(monthPillar.getHeavenStem().getName()),
        monthBranch = branchOf(monthPillar.getEarthBranch().getName()),
        dayStem = dStem,
        dayBranch = dBranch,
        hourStem = stemOf(hourPillar.getHeavenStem().getName()),
        hourBranch = branchOf(hourPillar.getEarthBranch().getName()),
        yearLabel = yearPillar.getName(),
        monthLabel = monthPillar.getName(),
        dayLabel = dayPillar.getName(),
        hourLabel = hourPillar.getName(),
        xunKong = xunKongOf(dStem, dBranch),
        lunarLabel = (if (lunarMonthName.endsWith("月")) lunarMonthName else lunarMonthName + "月") +
            lunarDay.getName(),
        weekLabel = solar.getSolarDay().getWeek().getName(),
    )
}

fun currentDayInfo(): DayInfo = localSolarTime().run { dayInfoFromSolar(year, month, day, hour, minute) }
