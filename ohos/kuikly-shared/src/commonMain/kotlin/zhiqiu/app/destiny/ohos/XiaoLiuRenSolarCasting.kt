package zhiqiu.xiaoliuren

import com.tyme.solar.SolarTime

/** 鸿蒙端公历起课：与主工程 xiaoliuren-core/SolarCasting.kt 同构，当前时刻来自 localSolarTime()。 */
fun castFromSolar(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): XiaoLiuRenChart {
    val lunarHour = SolarTime(year, month, day, hour, minute, 0).getLunarHour()
    val lunarDay = lunarHour.getLunarDay()
    return cast(
        lunarMonth = kotlin.math.abs(lunarDay.month),
        lunarDay = lunarDay.day,
        hourBranchIndex = lunarHour.getIndexInDay() % 12,
        isLeapMonth = lunarDay.month < 0,
        solarText = formatSolar(year, month, day, hour, minute),
    )
}

fun castNow(): XiaoLiuRenChart {
    val now = zhiqiu.iztro.ui.localSolarTime()
    return castFromSolar(now.year, now.month, now.day, now.hour, now.minute)
}

private fun formatSolar(year: Int, month: Int, day: Int, hour: Int, minute: Int): String =
    "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-" +
        "${day.toString().padStart(2, '0')} ${hour.toString().padStart(2, '0')}:" +
        minute.toString().padStart(2, '0')
