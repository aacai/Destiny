package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.meihua.ui.MeiHuaSave

/** 与主工程 MeiHuaPayload（shared/profile/CasePayload.kt）字段一一对应的 JSON 编解码。 */
internal data class MeiHuaArchivePayload(
    val tab: String = "NOW",
    val question: String = "",
    val lunarMonth: Int = 1,
    val lunarDay: Int = 1,
    val hourBranch: Int = 1,
    val yearBranch: Int = 1,
    val leap: Boolean = false,
    val upperNum: String = "3",
    val lowerNum: String = "5",
    val summary: String = "",
    val upperTrigram: String = "",
    val lowerTrigram: String = "",
    val movingYao: Int = 0,
    val posture: String = "",
    val solarText: String = "",
    val hexagramSummary: String = "",
) {
    fun encode(): String = JSONObject().apply {
        put("tab", tab)
        put("question", question)
        put("lunarMonth", lunarMonth)
        put("lunarDay", lunarDay)
        put("hourBranch", hourBranch)
        put("yearBranch", yearBranch)
        put("leap", if (leap) 1 else 0)
        put("upperNum", upperNum)
        put("lowerNum", lowerNum)
        put("summary", summary)
        put("upperTrigram", upperTrigram)
        put("lowerTrigram", lowerTrigram)
        put("movingYao", movingYao)
        put("posture", posture)
        put("solarText", solarText)
        put("hexagramSummary", hexagramSummary)
    }.toString()

    companion object {
        fun decode(json: String): MeiHuaArchivePayload? = runCatching {
            val obj = JSONObject(json)
            MeiHuaArchivePayload(
                tab = obj.optString("tab").ifBlank { "NOW" },
                question = obj.optString("question"),
                lunarMonth = obj.optInt("lunarMonth", 1),
                lunarDay = obj.optInt("lunarDay", 1),
                hourBranch = obj.optInt("hourBranch", 1),
                yearBranch = obj.optInt("yearBranch", 1),
                leap = obj.optBoolean("leap"),
                upperNum = obj.optString("upperNum").ifBlank { "3" },
                lowerNum = obj.optString("lowerNum").ifBlank { "5" },
                summary = obj.optString("summary"),
                upperTrigram = obj.optString("upperTrigram"),
                lowerTrigram = obj.optString("lowerTrigram"),
                movingYao = obj.optInt("movingYao"),
                posture = obj.optString("posture"),
                solarText = obj.optString("solarText"),
                hexagramSummary = obj.optString("hexagramSummary"),
            )
        }.getOrNull()

        fun fromSave(save: MeiHuaSave): MeiHuaArchivePayload = MeiHuaArchivePayload(
            tab = save.tab,
            question = save.question,
            lunarMonth = save.lunarMonth,
            lunarDay = save.lunarDay,
            hourBranch = save.hourBranch,
            yearBranch = save.yearBranch,
            leap = save.leap,
            upperNum = save.upperNum,
            lowerNum = save.lowerNum,
            summary = save.summary,
            upperTrigram = save.upperTrigram,
            lowerTrigram = save.lowerTrigram,
            movingYao = save.movingYao,
            posture = save.posture,
            solarText = save.solarText,
            hexagramSummary = save.hexagramSummary,
        )
    }
}

/** 将 MeiHuaSave 组装成与档案表对齐的 Profile 行（含 caseType / payload）。 */
internal fun MeiHuaSave.toProfileRecord(id: String = this.id): JSONObject {
    val payload = MeiHuaArchivePayload.fromSave(this).encode()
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
        put("caseType", "meihua")
        put("payload", payload)
        put("groupName", groupName)
        put("note", note)
    }
}
