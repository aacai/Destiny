package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.xiaoliuren.ui.XiaoLiuRenSave

/** 与主工程 XiaoLiuRenPayload（shared/profile/CasePayload.kt）字段一一对应的 JSON 编解码。 */
internal data class XiaoLiuRenArchivePayload(
    val mode: String = "NOW",
    val question: String = "",
    val solarYear: Int = 0,
    val solarMonth: Int = 0,
    val solarDay: Int = 0,
    val solarHour: Int = 0,
    val solarMinute: Int = 0,
    val lunarMonth: Int = 0,
    val lunarDay: Int = 0,
    val hourBranchIndex: Int = 0,
    val isLeapMonth: Boolean = false,
    val countMonth: Int = 0,
    val countDay: Int = 0,
    val countHour: Int = 0,
    val castText: String = "",
) {
    fun encode(): String = JSONObject().apply {
        put("mode", mode)
        put("question", question)
        put("solarYear", solarYear)
        put("solarMonth", solarMonth)
        put("solarDay", solarDay)
        put("solarHour", solarHour)
        put("solarMinute", solarMinute)
        put("lunarMonth", lunarMonth)
        put("lunarDay", lunarDay)
        put("hourBranchIndex", hourBranchIndex)
        put("isLeapMonth", if (isLeapMonth) 1 else 0)
        put("countMonth", countMonth)
        put("countDay", countDay)
        put("countHour", countHour)
        put("castText", castText)
    }.toString()

    companion object {
        fun decode(json: String): XiaoLiuRenArchivePayload? = runCatching {
            val obj = JSONObject(json)
            XiaoLiuRenArchivePayload(
                mode = obj.optString("mode").ifBlank { "NOW" },
                question = obj.optString("question"),
                solarYear = obj.optInt("solarYear"),
                solarMonth = obj.optInt("solarMonth"),
                solarDay = obj.optInt("solarDay"),
                solarHour = obj.optInt("solarHour"),
                solarMinute = obj.optInt("solarMinute"),
                lunarMonth = obj.optInt("lunarMonth"),
                lunarDay = obj.optInt("lunarDay"),
                hourBranchIndex = obj.optInt("hourBranchIndex"),
                isLeapMonth = obj.optBoolean("isLeapMonth"),
                countMonth = obj.optInt("countMonth"),
                countDay = obj.optInt("countDay"),
                countHour = obj.optInt("countHour"),
                castText = obj.optString("castText"),
            )
        }.getOrNull()

        fun fromSave(save: XiaoLiuRenSave): XiaoLiuRenArchivePayload = XiaoLiuRenArchivePayload(
            mode = save.mode,
            question = save.question,
            solarYear = save.solarYear,
            solarMonth = save.solarMonth,
            solarDay = save.solarDay,
            solarHour = save.solarHour,
            solarMinute = save.solarMinute,
            lunarMonth = save.lunarMonth,
            lunarDay = save.lunarDay,
            hourBranchIndex = save.hourBranchIndex,
            isLeapMonth = save.isLeapMonth,
            countMonth = save.countMonth,
            countDay = save.countDay,
            countHour = save.countHour,
            castText = save.castText,
        )
    }
}

/** 将 XiaoLiuRenSave 组装成与档案表对齐的 Profile 行（含 caseType / payload）。 */
internal fun XiaoLiuRenSave.toProfileRecord(id: String = this.id): JSONObject {
    val payload = XiaoLiuRenArchivePayload.fromSave(this).encode()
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
        put("caseType", "xiaoliuren")
        put("payload", payload)
        put("groupName", groupName)
        put("note", note)
    }
}
