package zhiqiu.iztro.bazi.flow

import com.tyme.solar.SolarTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
internal fun currentSolarTime(): SolarTime {
    val local = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return SolarTime(
        local.year,
        local.month.number,
        local.day,
        local.hour,
        local.minute,
        local.second,
    )
}
