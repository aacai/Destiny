package zhiqiu.qimen

import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

fun castNow(
    plate: PlateKind = PlateKind.Zhuan,
    boundary: DayBoundary = DayBoundary.Hour23,
): QimenChart {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return cast(now.year, now.month.number, now.day, now.hour, now.minute, plate, boundary)
}
