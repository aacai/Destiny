package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager

object OhosColors {
    val BG = Color(0xFFF7F6F2L)
    val CARD = Color(0xFFFFFFFFL)
    val PRIMARY = Color(0xFF8B5E3CL)
    val PRIMARY_LIGHT = Color(0xFFF3EBE2L)
    val TEXT = Color(0xFF2A2622L)
    val SECONDARY = Color(0xFF7C766EL)
    val DIVIDER = Color(0xFFE8E4DCL)
    val WHITE = Color(0xFFFFFFFFL)
    val RED = Color(0xFFC0392BL)
}

/** 统一的自定义 Module 注册入口：在 Pager.createExternalModules() 中返回。 */
fun ohosExternalModules(): Map<String, Module> {
    val result = LinkedHashMap<String, Module>()
    registerOhosModules { name, module -> result[name] = module }
    return result
}

fun Pager.openDestinyPage(pageName: String, params: JSONObject = JSONObject()) {
    acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage(pageName, params)
}
