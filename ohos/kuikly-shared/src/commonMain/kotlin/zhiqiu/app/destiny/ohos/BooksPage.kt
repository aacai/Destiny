package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.module.SharedPreferencesModule
import zhiqiu.app.destiny.ui.books.BookshelfScreen
import zhiqiu.app.destiny.ui.books.ReaderScreen
import zhiqiu.app.destiny.ui.books.ReaderStore

/** 古籍书架与阅读器：直接复用主工程 BookshelfScreen / ReaderScreen。 */
@Page("destiny_books")
internal class BooksPage : ComposePage() {
    @Composable
    override fun Screen() {
        val sp = acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
        val store = remember(sp) { ReaderStore(sp) }
        var openedBook by remember { mutableStateOf<String?>(null) }
        val bookId = openedBook
        if (bookId != null) {
            ReaderScreen(
                bookId = bookId,
                readerStore = store,
                onBack = { openedBook = null },
            )
        } else {
            BookshelfScreen(
                onBack = { acquireModule<RouterModule>(RouterModule.MODULE_NAME).closePage() },
                onOpen = { openedBook = it },
                readerStore = store,
            )
        }
    }
}
