package zhiqiu.app.destiny.profile

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import zhiqiu.liuyao.YaoKind
import zhiqiu.liuyao.hexagramOf

/**
 * 占卜案例的结构化起课数据。字段全部用基础类型，避免起课模块依赖 shared。
 * App.kt 在保存时把这些字段编码成 Profile.payload，查看时解码后交给起课模块重建盘面。
 */

@Serializable
data class LiuYaoPayload(
    /** 六爻名（YaoKind.name）：LAO_YANG/SHAO_YANG/SHAO_YIN/LAO_YIN，6 个。 */
    val yaoKinds: List<String> = emptyList(),
    val year: Int = 0,
    val month: Int = 0,
    val day: Int = 0,
    val hour: Int = 0,
    val minute: Int = 0,
    /** ZhanShi.name */
    val topic: String = "NONE",
    val sub: String = "",
    val guaZhu: String = "",
    val gender: String = "男",
    val question: String = "",
) {
    companion object {
        fun decode(json: String): LiuYaoPayload? = runCatching {
            CasePayloadJson.decodeFromString<LiuYaoPayload>(json)
        }.getOrNull()
    }

    fun encode(): String = CasePayloadJson.encodeToString(this)
}

@Serializable
data class XiaoLiuRenPayload(
    /** 起课模式：NOW/SOLAR/LUNAR/COUNTS */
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
    companion object {
        fun decode(json: String): XiaoLiuRenPayload? = runCatching {
            CasePayloadJson.decodeFromString<XiaoLiuRenPayload>(json)
        }.getOrNull()
    }

    fun encode(): String = CasePayloadJson.encodeToString(this)
}

/** 梅花易数：保存起卦方式与关键输入，重建交给查看器。 */
@Serializable
data class MeiHuaPayload(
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
    companion object {
        fun decode(json: String): MeiHuaPayload? = runCatching {
            CasePayloadJson.decodeFromString<MeiHuaPayload>(json)
        }.getOrNull()
    }

    fun encode(): String = CasePayloadJson.encodeToString(this)
}

/** 奇门遁甲：保存起局时刻与盘制，重建交给查看器。 */
@Serializable
data class QimenPayload(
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
    companion object {
        fun decode(json: String): QimenPayload? = runCatching {
            CasePayloadJson.decodeFromString<QimenPayload>(json)
        }.getOrNull()
    }

    fun encode(): String = CasePayloadJson.encodeToString(this)
}

internal fun Profile.divinationQuestion(): String = when (caseType) {
    CaseType.LIUYAO -> LiuYaoPayload.decode(payload)?.question
    CaseType.XIAOLIUREN -> XiaoLiuRenPayload.decode(payload)?.question
    CaseType.MEIHUA -> MeiHuaPayload.decode(payload)?.question
    CaseType.QIMEN -> QimenPayload.decode(payload)?.question
    else -> ""
} ?: noteField("占问")

internal fun Profile.divinationResult(): String = when (caseType) {
    CaseType.LIUYAO -> {
        val kinds = LiuYaoPayload.decode(payload)?.yaoKinds.orEmpty().mapNotNull { name ->
            YaoKind.entries.find { it.name == name }
        }
        if (kinds.size == 6) {
            val original = hexagramOf(kinds.map { if (it.isYang) 1 else 0 })
            if (kinds.any { it.isMoving }) {
                val changed = hexagramOf(kinds.map { if (it.isYang != it.isMoving) 1 else 0 })
                "${original.fullName} → ${changed.fullName}"
            } else {
                original.fullName
            }
        } else {
            listOf(noteField("本卦"), noteField("变卦")).filter { it.isNotBlank() }.joinToString(" → ")
        }
    }
    CaseType.XIAOLIUREN -> XiaoLiuRenPayload.decode(payload)?.castText.orEmpty().ifBlank { noteField("课式") }
    CaseType.MEIHUA -> MeiHuaPayload.decode(payload)?.let {
        it.hexagramSummary.ifBlank { it.summary }
    }.orEmpty().ifBlank { noteField("卦象") }
    CaseType.QIMEN -> QimenPayload.decode(payload)?.let {
        listOf(it.yuanText, it.dunText).filter { value -> value.isNotBlank() }.joinToString(" · ")
    }.orEmpty().ifBlank { noteField("局式") }
    else -> ""
}

private fun Profile.noteField(label: String): String {
    val prefix = "【$label】"
    return note.lineSequence().firstOrNull { it.startsWith(prefix) }?.removePrefix(prefix)?.trim().orEmpty()
}

private val CasePayloadJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
