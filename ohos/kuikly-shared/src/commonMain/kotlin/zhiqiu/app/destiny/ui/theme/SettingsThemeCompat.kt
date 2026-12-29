package zhiqiu.app.destiny.ui.theme

/** 对齐主工程外观模式枚举与偏好键。 */
enum class DestinyColorMode {
    Light,
    Dark;

    companion object {
        const val PrefKey = "app.colorMode"
    }
}

/** 对齐主工程主题风格枚举与偏好键（鸿蒙端以 Oink 令牌渲染）。 */
enum class DestinyThemeSkin {
    Oink,
    Miuix;

    companion object {
        const val PrefKey = "app.themeSkin"
    }
}
