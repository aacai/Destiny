package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.qimen.ui.QimenSave

/** 与主工程 QimenPayload（shared/profile/CasePayload.kt）字段一一对应。 */
internal data class QimenArchivePayload(
    val mode: String = "Now",
    val question: String = "",
    val year: Int = 0,
    val month: Int = 0,
    val day: Int = 0,
    val hour: Int = 0,
    val minute: Int = 0,
    val plate: String = "Zhuan",
    val boundary: String = "Hour23",
    val solarText: String = "",
    val pillarText: String = "",
    val yuanText: String = "",
    val dunText: String = "",
) {
    fun encode(): String = JSONObject().apply {
        put("mode", mode)
        put("question", question)
        put("year", year)
        put("month", month)
        put("day", day)
        put("hour", hour)
        put("minute", minute)
        put("plate", plate)
        put("boundary", boundary)
        put("solarText", solarText)
        put("pillarText", pillarText)
        put("yuanText", yuanText)
        put("dunText", dunText)
    }.toString()

    companion object {
        fun decode(json: String): QimenArchivePayload? = runCatching {
            val obj = JSONObject(json)
            QimenArchivePayload(
                mode = obj.optString("mode").ifBlank { "Now" },
                question = obj.optString("question"),
                year = obj.optInt("year"),
                month = obj.optInt("month"),
                day = obj.optInt("day"),
                hour = obj.optInt("hour"),
                minute = obj.optInt("minute"),
                plate = obj.optString("plate").ifBlank { "Zhuan" },
                boundary = obj.optString("boundary").ifBlank { "Hour23" },
                solarText = obj.optString("solarText"),
                pillarText = obj.optString("pillarText"),
                yuanText = obj.optString("yuanText"),
                dunText = obj.optString("dunText"),
            )
        }.getOrNull()
    }
}

/** 将 QimenSave 组装成与档案表对齐的 Profile 行（含 caseType / payload）。 */
internal fun QimenSave.toProfileRecord(id: String = this.id): JSONObject {
    val payload = QimenArchivePayload(
        mode = mode, question = question,
        year = year, month = month, day = day, hour = hour, minute = minute,
        plate = plate, boundary = boundary,
        solarText = solarText, pillarText = pillarText, yuanText = yuanText, dunText = dunText,
    ).encode()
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
        put("caseType", "qimen")
        put("payload", payload)
        put("groupName", groupName)
        put("note", note)
    }
}
