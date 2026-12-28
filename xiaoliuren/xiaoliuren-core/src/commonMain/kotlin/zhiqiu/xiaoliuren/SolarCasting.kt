package zhiqiu.xiaoliuren

import com.tyme.solar.SolarTime
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** 由阳历时刻起课：取该时刻所在农历月日与时辰地支。 */
fun castFromSolar(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): XiaoLiuRenChart {
    val lunarHour = SolarTime(year, month, day, hour, minute, 0).getLunarHour()
    val lunarDay = lunarHour.getLunarDay()
    return cast(
        lunarMonth = kotlin.math.abs(lunarDay.month),
        lunarDay = lunarDay.day,
        // 23 点后为夜子时，仍属当日子时序，取模后归 0
        hourBranchIndex = lunarHour.getIndexInDay() % 12,
        isLeapMonth = lunarDay.month < 0,
        solarText = formatSolar(year, month, day, hour, minute),
    )
}

/** 以设备当前时间起课。 */
fun castNow(): XiaoLiuRenChart {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return castFromSolar(now.year, now.monthNumber, now.dayOfMonth, now.hour, now.minute)
}

private fun formatSolar(year: Int, month: Int, day: Int, hour: Int, minute: Int): String =
    "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-" +
        "${day.toString().padStart(2, '0')} ${hour.toString().padStart(2, '0')}:" +
        minute.toString().padStart(2, '0')
