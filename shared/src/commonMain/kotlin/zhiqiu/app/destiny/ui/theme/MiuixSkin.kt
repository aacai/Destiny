package zhiqiu.app.destiny.ui.theme

import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/** 主题风格：决定整套令牌来源（换皮肤 = 换令牌，业务组件实现不换）。 */
enum class DestinyThemeSkin {
    Oink,
    Miuix,
    ;

    val prefValue: String
        get() = when (this) {
            Oink -> "oink"
            Miuix -> "miuix"
        }

    companion object {
        const val PrefKey = "app.themeSkin"

        fun fromPref(value: String?): DestinyThemeSkin =
            if (value.equals("miuix", ignoreCase = true)) Miuix else Oink
    }
}

/**
 * miuix 色板 → Destiny 色板映射，与 [OinkColors.toDestinyColors] 对称。
 * male/female 为 miuix 未覆盖的语义色，沿用内置色板，避免引入新字面量。
 */
private fun top.yukonga.miuix.kmp.theme.Colors.toDestinyColors(
    isDark: Boolean,
    male: Color,
    female: Color,
) = DestinyColors(
    isDark = isDark,
    page = background,
    card = surfaceContainer,
    panel = surface,
    ink = onBackground,
    muted = onSurfaceVariantSummary,
    line = dividerLine,
    accent = primary,
    danger = error,
    male = male,
    female = female,
)

/** 内置 miuix 日间色板：由 miuix lightColorScheme 派生。 */
val MiuixLightDestinyColors = lightColorScheme().toDestinyColors(
    isDark = false,
    male = LightDestinyColors.male,
    female = LightDestinyColors.female,
)

/** 内置 miuix 夜间色板：由 miuix darkColorScheme 派生。 */
val MiuixDarkDestinyColors = darkColorScheme().toDestinyColors(
    isDark = true,
    male = DarkDestinyColors.male,
    female = DarkDestinyColors.female,
)

/** 切换到 miuix 皮肤时注入的成套令牌。 */
val MiuixDestinyThemeConfig = DestinyThemeConfig(
    lightTheme = MiuixLightDestinyColors,
    darkTheme = MiuixDarkDestinyColors,
)
