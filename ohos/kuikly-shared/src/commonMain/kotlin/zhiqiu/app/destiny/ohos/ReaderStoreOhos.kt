package zhiqiu.app.destiny.ui.books

import com.tencent.kuikly.core.module.SharedPreferencesModule

/** 鸿蒙端 ReaderStore 垫片：底层为 Kuikly SharedPreferencesModule。 */
class ReaderStore(private val sp: SharedPreferencesModule) {
    suspend fun get(key: String): String? = sp.getString(key).takeIf { it.isNotEmpty() }

    fun put(key: String, value: String) {
        sp.setString(key, value)
    }

    suspend fun putAndWait(key: String, value: String) {
        sp.setString(key, value)
    }
}
