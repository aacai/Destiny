package kotlinx.datetime

/** 鸿蒙端无 kotlinx-datetime 依赖，为复用主工程 QimenScreen.kt 提供同包最小垫片。 */
data class LocalDateTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val second: Int = 0,
    val nanosecond: Int = 0,
)

val Int.number: Int get() = this

object TimeZone {
    fun currentSystemDefault(): TimeZone = this
}

fun nowLocal(): LocalDateTime {
    val now = zhiqiu.iztro.ui.localSolarTime()
    return LocalDateTime(now.year, now.month, now.day, now.hour, now.minute)
}
