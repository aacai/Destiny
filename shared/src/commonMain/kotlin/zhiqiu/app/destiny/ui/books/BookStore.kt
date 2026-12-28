package zhiqiu.app.destiny.ui.books

import destiny.shared.generated.resources.Res

object BookStore {
    private const val RESOURCE_DIR = "files/books/"
    val catalog get() = BookCatalog.catalog
    fun parse(meta: BookMeta, txt: String) = BookCatalog.parse(meta, txt)

    private val cache = mutableMapOf<String, Book>()

    /**
     * 加载并解析古籍。资源缺失或解析失败返回 null（不再抛到 UI 协程里卡住「加载中」）。
     */
    suspend fun loadBook(id: String): Book? {
        cache[id]?.let { return it }
        val meta = catalog.find { it.id == id } ?: return null
        return runCatching {
            val txt = Res.readBytes("$RESOURCE_DIR$id.txt").decodeToString()
            parse(meta, txt).also { cache[id] = it }
        }.getOrNull()
    }
}
