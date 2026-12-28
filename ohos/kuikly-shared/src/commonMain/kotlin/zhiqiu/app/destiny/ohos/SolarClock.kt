package zhiqiu.iztro.ui

import kotlinx.cinterop.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun localSolarTime(): com.tyme.solar.SolarTime = memScoped {
    val seconds = alloc<time_tVar>()
    time(seconds.ptr)
    val local = alloc<tm>()
    localtime_r(seconds.ptr, local.ptr)
    com.tyme.solar.SolarTime(local.tm_year + 1900, local.tm_mon + 1, local.tm_mday,
        local.tm_hour, local.tm_min, local.tm_sec)
}

fun currentSolarDate(): String = localSolarTime().run { "$year-$month-$day" }
