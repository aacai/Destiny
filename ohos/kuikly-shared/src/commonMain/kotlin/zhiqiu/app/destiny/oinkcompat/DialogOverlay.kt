@file:OptIn(com.tencent.kuikly.compose.ui.ExperimentalComposeUiApi::class)
package zhiqiu.app.destiny.oinkcompat

import androidx.compose.runtime.Composable
import com.tencent.kuikly.compose.foundation.layout.Box
import com.tencent.kuikly.compose.foundation.layout.fillMaxSize
import com.tencent.kuikly.compose.ui.Alignment
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.window.Popup
import com.tencent.kuikly.compose.ui.window.PopupProperties

/** Kuikly 无 androidx.compose.ui.window.Dialog；用 Popup 浮层承载，内容沿用主工程自带遮罩。 */
@Composable
fun DialogOverlay(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    Popup(
        onDismissRequest = onDismissRequest,
        alignment = Alignment.Center,
        properties = PopupProperties(focusable = true),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            content()
        }
    }
}
