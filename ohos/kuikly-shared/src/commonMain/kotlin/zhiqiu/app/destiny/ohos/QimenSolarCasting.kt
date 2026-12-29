package zhiqiu.qimen

/** 鸿蒙端起局时刻来自 localSolarTime()，与主工程 qimen-core/SolarCasting.kt 同构。 */
fun castNow(
    plate: PlateKind = PlateKind.Zhuan,
    boundary: DayBoundary = DayBoundary.Hour23,
): QimenChart {
    val now = zhiqiu.iztro.ui.localSolarTime()
    return cast(now.year, now.month, now.day, now.hour, now.minute, plate, boundary)
}
