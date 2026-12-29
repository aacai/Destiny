package zhiqiu.app.destiny.ui.yangzhai

import com.tencent.kuikly.core.nvi.serialization.json.JSONArray
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.app.destiny.ui.books.ReaderStore

/** 户型布局：宫位索引(0..8) → 该宫位放置的成员简称列表。 */
typealias LayoutMap = Map<Int, List<String>>

/** 与主工程 YangZhaiRepository 同语义，底层用 JSONObject + ReaderStore。 */
class YangZhaiRepository(private val store: ReaderStore) {
    suspend fun saveDefault(map: LayoutMap) = store.putAndWait(DEFAULT, encode(map))

    suspend fun loadDefault(): LayoutMap? = store.get(DEFAULT)?.let { decode(it) }

    suspend fun saveNamed(name: String, map: LayoutMap) {
        if (name.isBlank()) return
        store.putAndWait(archiveKey(name), encode(map))
        val set = listArchives().toMutableSet().apply { add(name) }
        store.putAndWait(ARCHIVES, encodeNames(set))
    }

    suspend fun loadNamed(name: String): LayoutMap? = store.get(archiveKey(name))?.let { decode(it) }

    suspend fun deleteNamed(name: String) {
        store.putAndWait(archiveKey(name), "{}")
        val set = listArchives().toMutableSet().apply { remove(name) }
        store.putAndWait(ARCHIVES, encodeNames(set))
    }

    suspend fun listArchives(): Set<String> = store.get(ARCHIVES)?.let { raw ->
        runCatching {
            val arr = JSONArray(raw)
            val names = mutableSetOf<String>()
            for (i in 0 until arr.length()) arr.optString(i)?.takeIf { it.isNotBlank() }?.let { names.add(it) }
            names
        }.getOrNull()
    } ?: emptySet()

    private fun encode(map: LayoutMap): String = JSONObject().apply {
        map.forEach { (k, v) ->
            put(k.toString(), JSONArray().apply { v.forEach { put(it) } })
        }
    }.toString()

    private fun decode(raw: String): LayoutMap? = runCatching {
        val obj = JSONObject(raw)
        val result = mutableMapOf<Int, List<String>>()
        for (key in obj.keys()) {
            val idx = key.toIntOrNull() ?: continue
            val arr = obj.optJSONArray(key) ?: continue
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) arr.optString(i)?.takeIf { it.isNotBlank() }?.let { list.add(it) }
            result[idx] = list
        }
        result
    }.getOrNull()

    private fun encodeNames(names: Set<String>): String =
        JSONArray().apply { names.forEach { put(it) } }.toString()

    private companion object {
        const val DEFAULT = "yangzhai.layout.default"
        const val ARCHIVES = "yangzhai.layout.archives"
        fun archiveKey(name: String): String = "yangzhai.layout.named.$name"
    }
}
