package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.clickable
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.foundation.lazy.LazyColumn
import com.tencent.kuikly.compose.foundation.lazy.rememberLazyListState
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import zhiqiu.app.destiny.ui.books.Book
import zhiqiu.app.destiny.ui.books.BookCatalog
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.theme.DestinyTheme

@Page("destiny_books")
internal class BooksPage : ComposePage() {
    @Composable
    override fun Screen() {
        var opened by remember { mutableStateOf<Book?>(null) }
        var error by remember { mutableStateOf("") }
        val shelf = rememberLazyListState()
        val book = opened
        Header(book?.meta?.title ?: "古籍书架") {
            if (book != null) Action("书架") { opened = null }
        }
        if (book == null) {
            LazyColumn(state = shelf, contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (error.isNotEmpty()) item { Text(error, color = DestinyTheme.ink) }
                BookCatalog.catalog.forEach { meta ->
                    item(key = meta.id) {
                        DestinyCard(Modifier.fillMaxWidth().clickable {
                            val text = bookText(meta.id)
                            opened = text.takeIf { it.isNotBlank() }?.let { BookCatalog.parse(meta, it) }
                            error = if (opened == null) "无法打开《${meta.title}》" else ""
                        }) {
                            Row(Modifier.padding(16.dp)) {
                                Text(meta.title, Modifier.weight(1f), color = DestinyTheme.ink, fontSize = 17.sp)
                                Text(meta.category, color = DestinyTheme.muted, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                book.sections.forEach { section ->
                    if (section.title.isNotBlank()) item {
                        Text(section.title, color = DestinyTheme.accent, fontSize = 20.sp)
                    }
                    items(section.paragraphs.size) { i ->
                        Text(section.paragraphs[i], color = DestinyTheme.ink, fontSize = 17.sp, lineHeight = 30.sp)
                    }
                }
            }
        }
    }
}
