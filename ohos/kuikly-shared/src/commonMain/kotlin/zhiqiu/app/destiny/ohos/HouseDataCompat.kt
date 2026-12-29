package zhiqiu.fengshui

import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.yangzhai.BAGUA_GRID
import zhiqiu.yangzhai.HOUSE_DATA_JSON
import zhiqiu.yangzhai.displayNameOf

/** 鸿蒙端无 kotlinx-serialization；用 JSONObject 解析同一份内嵌方位解读数据。 */
data class DirectionEntry(
    val direction: String = "",
    val interpretation: String = "",
)

data class HouseData(
    val interpretations: Map<String, Map<String, DirectionEntry>> = emptyMap(),
)

object HouseDataLoader {
    fun load(): HouseData {
        val root = runCatching { JSONObject(HOUSE_DATA_JSON) }.getOrNull() ?: return HouseData()
        val obj = root.optJSONObject("element_direction_interpretations") ?: return HouseData()
        val result = mutableMapOf<String, Map<String, DirectionEntry>>()
        obj.keys().forEach { member ->
            val dirs = obj.optJSONObject(member) ?: return@forEach
            val map = mutableMapOf<String, DirectionEntry>()
            dirs.keys().forEach { key ->
                val e = dirs.optJSONObject(key) ?: return@forEach
                map[key] = DirectionEntry(e.optString("direction"), e.optString("interpretation"))
            }
            result[member] = map
        }
        return HouseData(result)
    }
}

fun HouseData.interpretationFor(memberShort: String, baguaKey: String): String? {
    if (baguaKey == "中") return null
    return interpretations[displayNameOf(memberShort)]?.get(baguaKey)?.interpretation?.takeIf { it.isNotBlank() }
}

fun HouseData.allDirectionsFor(memberShort: String): List<Pair<String, String>> =
    BAGUA_GRID.mapNotNull { (key, dir) ->
        if (key == "中") return@mapNotNull null
        interpretations[displayNameOf(memberShort)]?.get(key)?.interpretation
            ?.takeIf { it.isNotBlank() }?.let { dir to it }
    }
