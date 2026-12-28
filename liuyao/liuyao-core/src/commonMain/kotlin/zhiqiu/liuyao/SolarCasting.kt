package zhiqiu.liuyao

import com.tyme.solar.SolarTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun dayInfoFromSolar(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
): DayInfo {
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

/** 当前跨平台时间（kotlin.time.Clock + kotlinx-datetime 时区），默认占时。 */
fun currentDayInfo(): DayInfo {
    val now = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return dayInfoFromSolar(now.year, now.monthNumber, now.dayOfMonth, now.hour, now.minute)
}
