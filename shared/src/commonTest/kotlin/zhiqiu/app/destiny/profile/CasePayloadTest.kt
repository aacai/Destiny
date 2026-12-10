package zhiqiu.app.destiny.profile

import zhiqiu.meihua.castFromRandomNumbers
import zhiqiu.meihua.castRandom
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CasePayloadTest {
    @Test
    fun divinationArchiveIncludesQimenAndLeavesNatalChartsSeparate() {
        assertEquals(CaseType.LIFE, CaseType.groupOf(CaseType.BAZI))
        for (type in CaseType.DIVINATION_TYPES) {
            assertEquals(CaseType.DIVINATION_GROUP, CaseType.groupOf(type))
        }
    }

    @Test
    fun structuredRecordKeepsItsResultWhenNotesAreEdited() {
        val profile = record(
            CaseType.XIAOLIUREN,
            XiaoLiuRenPayload(question = "行程顺利吗", castText = "大安 → 留连 → 速喜").encode(),
        ).copy(note = "后来补的备注")
        assertEquals("行程顺利吗", profile.divinationQuestion())
        assertEquals("大安 → 留连 → 速喜", profile.divinationResult())
    }

    @Test
    fun legacyRecordsUseSavedSummaryAndRespectAnExplicitlyEmptyQuestion() {
        val profile = record(CaseType.XIAOLIUREN, """{"question":""}""")
            .copy(note = "【占问】旧占问\n【课式】大安 → 留连 → 速喜")
        assertEquals("", profile.divinationQuestion())
        assertEquals("旧占问", profile.copy(payload = "").divinationQuestion())
        assertEquals("大安 → 留连 → 速喜", profile.divinationResult())

        val meiHua = record(CaseType.MEIHUA, """{"summary":"手选 上离下巽 二爻动"}""")
        assertEquals("手选 上离下巽 二爻动", meiHua.divinationResult())
    }

    @Test
    fun savedRandomNumbersReconstructTheSameMeiHuaChart() {
        val chart = castRandom(random = Random(13), lunarMonthForWang = 9, question = "占问")
        val numbers = assertNotNull(chart.numbers)
        val payload = MeiHuaPayload(
            tab = "RANDOM",
            question = chart.question,
            lunarMonth = 9,
            upperNum = numbers.first.toString(),
            lowerNum = numbers.second.toString(),
        )
        val saved = assertNotNull(MeiHuaPayload.decode(payload.encode()))
        val reopened = castFromRandomNumbers(
            saved.upperNum.toInt(), saved.lowerNum.toInt(), saved.lunarMonth, saved.question,
        )
        assertEquals(chart, reopened)
    }

    private fun record(type: String, payload: String) = Profile(
        id = "test",
        name = "",
        gender = "",
        birthdayType = "",
        birthday = "",
        timeIndex = 0,
        caseType = type,
        payload = payload,
        createdAt = 1L,
        updatedAt = 1L,
    )
}
