package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.module.CallbackFn
import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject

/**
 * 鸿蒙侧历法/排盘能力（tyme4oh）。
 * 对应 ArkTS: TymeModuleAdapter.ets
 */
class KRTymeModule : Module() {
    override fun moduleName(): String = MODULE_NAME

    fun eightChar(params: JSONObject): JSONObject? {
        val raw = syncToNativeMethod("eightChar", params, null) ?: return null
        return runCatching { JSONObject(raw) }.getOrNull()
    }

    fun calendarInfo(params: JSONObject): JSONObject? {
        val raw = syncToNativeMethod("calendarInfo", params, null) ?: return null
        return runCatching { JSONObject(raw) }.getOrNull()
    }

    companion object {
        const val MODULE_NAME = "KRTymeModule"
    }
}

/**
 * 鸿蒙侧档案库（@ohos.data.relationalStore），表结构与主应用 Profile 对齐。
 * 对应 ArkTS: DatabaseModuleAdapter.ets
 */
class KRDatabaseModule : Module() {
    override fun moduleName(): String = MODULE_NAME

    fun selectAll(callback: CallbackFn) {
        asyncToNativeMethod("selectAll", null, callback)
    }

    fun insert(profile: JSONObject, callback: CallbackFn) {
        asyncToNativeMethod("insert", profile, callback)
    }

    fun update(profile: JSONObject, callback: CallbackFn) {
        asyncToNativeMethod("update", profile, callback)
    }

    fun deleteById(id: String, callback: CallbackFn) {
        asyncToNativeMethod("deleteById", JSONObject().put("id", id), callback)
    }

    companion object {
        const val MODULE_NAME = "KRDatabaseModule"
    }
}

/**
 * 鸿蒙侧文件能力（@ohos.file.fs）。
 * 对应 ArkTS: FileModuleAdapter.ets
 */
class KRFileModule : Module() {
    override fun moduleName(): String = MODULE_NAME

    fun filesDir(): String {
        return syncToNativeMethod("filesDir", null, null) ?: ""
    }

    fun readText(path: String): String? {
        return syncToNativeMethod("readText", JSONObject().put("path", path), null)
    }

    fun writeText(path: String, content: String): Boolean {
        val result = syncToNativeMethod(
            "writeText",
            JSONObject().put("path", path).put("content", content),
            null
        )
        return result == "true" || result == "1"
    }

    fun list(dir: String): JSONObject? {
        val raw = syncToNativeMethod("list", JSONObject().put("dir", dir), null) ?: return null
        return runCatching { JSONObject(raw) }.getOrNull()
    }

    fun delete(path: String): Boolean {
        val result = syncToNativeMethod("delete", JSONObject().put("path", path), null)
        return result == "true" || result == "1"
    }

    companion object {
        const val MODULE_NAME = "KRFileModule"
    }
}

/** 统一注册自定义 NativeModule（Pager / ComposeContainer 均可调用）。 */
fun registerOhosModules(register: (String, Module) -> Unit) {
    register(KRTymeModule.MODULE_NAME, KRTymeModule())
    register(KRDatabaseModule.MODULE_NAME, KRDatabaseModule())
    register(KRFileModule.MODULE_NAME, KRFileModule())
}
