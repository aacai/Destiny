package zhiqiu.app.destiny.ui.books

import zhiqiu.app.destiny.ohos.bookText

/** 鸿蒙端 BookStore：复用主工程内嵌书目，文本来自 generateBooks 生成的同名字节资源。 */
object BookStore {
    val catalog: List<BookMeta> get() = BookCatalog.catalog

    suspend fun loadBook(id: String): Book? {
        val meta = BookCatalog.catalog.firstOrNull { it.id == id } ?: return null
        val text = runCatching { bookText(id) }.getOrNull() ?: return null
        return BookCatalog.parse(meta, text)
    }
}
