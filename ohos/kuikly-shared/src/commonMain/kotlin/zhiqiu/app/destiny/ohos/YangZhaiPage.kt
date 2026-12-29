package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.module.SharedPreferencesModule
import zhiqiu.app.destiny.ui.books.ReaderStore
import zhiqiu.app.destiny.ui.yangzhai.YangZhaiScreen

/** 与桌面/移动主工程共用同一套阳宅户型 UI 源码；本机偏好走 SharedPreferencesModule。 */
@Page("destiny_house")
internal class YangZhaiPager : ComposePage() {
    @Composable
    override fun Screen() {
        val sp = acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
        val store = remember(sp) { ReaderStore(sp) }
        YangZhaiScreen(
            readerStore = store,
            onBack = { acquireModule<RouterModule>(RouterModule.MODULE_NAME).closePage() },
        )
    }
}
