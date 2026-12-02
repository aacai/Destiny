package zhiqiu.app.destiny.ui.yangzhai

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import zhiqiu.app.destiny.ui.books.ReaderStore

/** 户型布局：宫位索引(0..8) → 该宫位放置的成员简称列表。 */
typealias LayoutMap = Map<Int, List<String>>

/**
 * 阳宅布局存档：语义与原 HouseStudy/HouseRepository 一致，
 * 仅把底层键值存储换成 Destiny 的 ReaderStore。
 */
class YangZhaiRepository(private val store: ReaderStore) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun saveDefault(map: LayoutMap) {
        store.putAndWait(DEFAULT, json.encodeToString(map))
    }

    suspend fun loadDefault(): LayoutMap? =
        store.get(DEFAULT)?.let { raw ->
            runCatching { json.decodeFromString<LayoutMap>(raw) }.getOrNull()
        }

    suspend fun saveNamed(name: String, map: LayoutMap) {
        if (name.isBlank()) return
        store.putAndWait(archiveKey(name), json.encodeToString(map))
        val set = listArchives().toMutableSet().apply { add(name) }
        store.putAndWait(ARCHIVES, json.encodeToString(set))
    }

    suspend fun loadNamed(name: String): LayoutMap? =
        store.get(archiveKey(name))?.let { raw ->
            runCatching { json.decodeFromString<LayoutMap>(raw) }.getOrNull()
        }

    suspend fun deleteNamed(name: String) {
        store.putAndWait(archiveKey(name), "{}")
        val set = listArchives().toMutableSet().apply { remove(name) }
        store.putAndWait(ARCHIVES, json.encodeToString(set))
    }

    suspend fun listArchives(): Set<String> =
        store.get(ARCHIVES)?.let { raw ->
            runCatching { json.decodeFromString<Set<String>>(raw) }.getOrNull()
        } ?: emptySet()

    private companion object {
        const val DEFAULT = "yangzhai.layout.default"
        const val ARCHIVES = "yangzhai.layout.archives"

        fun archiveKey(name: String): String = "yangzhai.layout.named.$name"
    }
}
