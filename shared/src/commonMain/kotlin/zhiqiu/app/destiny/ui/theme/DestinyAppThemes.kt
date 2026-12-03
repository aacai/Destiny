package zhiqiu.app.destiny.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import zhiqiu.iztro.bazi.ui.BaziColors
import zhiqiu.iztro.bazi.ui.BaziThemeConfig
import zhiqiu.iztro.ui.IztroThemeConfig
import zhiqiu.liuyao.ui.PanThemeConfig
import zhiqiu.meihua.ui.MhThemeConfig
import zhiqiu.qizheng.ui.QizhengThemeConfig
import zhiqiu.xiaoliuren.ui.XlrThemeConfig

private val BaziWarmLight = BaziColors.Light.copy(
    page = Color(0xFFFAF9F5),
    panel = Color(0xFFF3F0E8),
    ink = Color(0xFF2B2B2B),
    muted = Color(0xFF8B877E),
    label = Color(0xFF8B877E),
    sectionMuted = Color(0xFFA29D92),
    phaseBarBg = Color(0xFFF5F2EA),
    phaseDivider = Color(0x1A6B5E4B),
    softDivider = Color(0x146B5E4B),
    natalLuckDivider = Color(0x146B5E4B),
)

private val BaziWarmDark = BaziColors.Dark.copy(
    page = Color(0xFF171614),
    panel = Color(0xFF262420),
    ink = Color(0xFFEDE9E1),
    muted = Color(0xFFA9A399),
    label = Color(0xFFA9A399),
    sectionMuted = Color(0xFF827D74),
    phaseBarBg = Color(0xFF2E2B26),
    phaseDivider = Color(0x26EDE9E1),
    softDivider = Color(0x1AEDE9E1),
    natalLuckDivider = Color(0x1AEDE9E1),
)

/**
 * 宿主成套主题：一次注入各盘 lightTheme / darkTheme。
 *
 * ```
 * App(
 *   themes = DestinyAppThemes.Default.copy(
 *     app = DestinyThemeConfig.Default.copy(
 *       lightTheme = LightDestinyColors.copy(accent = Color(0xFF8B5A2B)),
 *     ),
 *     iztro = IztroThemeConfig.Default.copy(
 *       darkTheme = DarkIztroColors.copy(boardBg = Color(0xFF121212)),
 *     ),
 *   ),
 * )
 * ```
 */
data class DestinyAppThemes(
    val app: DestinyThemeConfig = DestinyThemeConfig.Default,
    val iztro: IztroThemeConfig = IztroThemeConfig.Default,
    val bazi: BaziThemeConfig = BaziThemeConfig(
        lightTheme = BaziWarmLight,
        darkTheme = BaziWarmDark,
    ),
    val pan: PanThemeConfig = PanThemeConfig.Default,
    val qizheng: QizhengThemeConfig = QizhengThemeConfig.Default,
    val xlr: XlrThemeConfig = XlrThemeConfig.Default,
    val mh: MhThemeConfig = MhThemeConfig.Default,
) {
    companion object {
        val Default = DestinyAppThemes()
    }
}

val LocalDestinyAppThemes = staticCompositionLocalOf { DestinyAppThemes.Default }
