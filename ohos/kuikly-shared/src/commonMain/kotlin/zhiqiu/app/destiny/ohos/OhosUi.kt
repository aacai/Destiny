package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager


/** 统一的自定义 Module 注册入口：在 Pager.createExternalModules() 中返回。 */
fun ohosExternalModules(): Map<String, Module> {
    val result = LinkedHashMap<String, Module>()
    registerOhosModules { name, module -> result[name] = module }
    return result
}

fun Pager.openDestinyPage(pageName: String, params: JSONObject = JSONObject()) {
    acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage(pageName, params)
}
