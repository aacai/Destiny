package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.nvi.serialization.json.JSONArray
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.liuyao.ui.LiuYaoSave

/** 与主工程 LiuYaoPayload（shared/profile/CasePayload.kt）字段一一对应的 JSON 编解码。 */
internal data class LiuYaoArchivePayload(
    val yaoKinds: List<String> = emptyList(),
    val year: Int = 0,
    val month: Int = 0,
    val day: Int = 0,
    val hour: Int = 0,
    val minute: Int = 0,
    val topic: String = "NONE",
    val sub: String = "",
    val guaZhu: String = "",
    val gender: String = "男",
    val question: String = "",
) {
    fun encode(): String = JSONObject().apply {
        put("yaoKinds", JSONArray().apply { yaoKinds.forEach { put(it) } })
        put("year", year)
        put("month", month)
        put("day", day)
        put("hour", hour)
        put("minute", minute)
        put("topic", topic)
        put("sub", sub)
        put("guaZhu", guaZhu)
        put("gender", gender)
        put("question", question)
    }.toString()

    companion object {
        fun decode(json: String): LiuYaoArchivePayload? = runCatching {
            val obj = JSONObject(json)
            val arr = obj.optJSONArray("yaoKinds")
            val kinds = buildList {
                if (arr != null) for (i in 0 until arr.length()) add(arr.optString(i).orEmpty())
            }
            LiuYaoArchivePayload(
                yaoKinds = kinds,
                year = obj.optInt("year"),
                month = obj.optInt("month"),
                day = obj.optInt("day"),
                hour = obj.optInt("hour"),
                minute = obj.optInt("minute"),
                topic = obj.optString("topic").ifBlank { "NONE" },
                sub = obj.optString("sub"),
                guaZhu = obj.optString("guaZhu"),
                gender = obj.optString("gender").ifBlank { "男" },
                question = obj.optString("question"),
            )
        }.getOrNull()

        fun fromSave(save: LiuYaoSave): LiuYaoArchivePayload = LiuYaoArchivePayload(
            yaoKinds = save.yaoKinds,
            year = save.year,
            month = save.month,
            day = save.day,
            hour = save.hour,
            minute = save.minute,
            topic = save.topic,
            sub = save.sub,
            guaZhu = save.guaZhu,
            gender = save.gender,
            question = save.question,
        )
    }
}

/** 将 LiuYaoSave 组装成与档案表对齐的 Profile 行（含 caseType / payload）。 */
internal fun LiuYaoSave.toProfileRecord(id: String = this.id): JSONObject {
    val payload = LiuYaoArchivePayload.fromSave(this).encode()
    return JSONObject().apply {
        put("id", id)
        put("name", name)
        put("gender", "")
        put("birthdayType", "")
        put("birthday", "")
        put("timeIndex", 0)
        put("isLeapMonth", 0)
        put("fixLeap", 1)
        put("baziSummary", "")
        put("caseType", "liuyao")
        put("payload", payload)
        put("groupName", groupName)
        put("note", note)
    }
}
