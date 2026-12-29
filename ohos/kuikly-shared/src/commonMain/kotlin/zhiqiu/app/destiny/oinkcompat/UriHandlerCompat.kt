package zhiqiu.app.destiny.oinkcompat

import androidx.compose.runtime.staticCompositionLocalOf

/** 鸿蒙端外链跳转垫片：对齐主工程 LocalUriHandler.openUri 签名。 */
class CompatUriHandler(
    private val onOpen: (String) -> Unit = {},
) {
    fun openUri(uri: String) = onOpen(uri)
}

val LocalUriHandler = staticCompositionLocalOf { CompatUriHandler() }
