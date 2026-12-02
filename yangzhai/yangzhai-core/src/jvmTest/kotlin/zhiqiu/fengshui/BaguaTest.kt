package zhiqiu.yangzhai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BaguaTest {

    @Test
    fun mingGuaUsesCenturyFormula() {
        assertEquals("离" to Group.东四, calculateMingGua(1990, Gender.男).let { it.trigram.key to it.group })
        assertEquals("乾" to Group.西四, calculateMingGua(1990, Gender.女).let { it.trigram.key to it.group })
        assertEquals("兑" to Group.西四, calculateMingGua(2000, Gender.男).let { it.trigram.key to it.group })
    }

    @Test
    fun fiveGoesToKunForMaleAndGenForFemale() {
        assertEquals("坤", calculateMingGua(1994, Gender.男).trigram.key)
        assertEquals("坎", calculateMingGua(1994, Gender.女).trigram.key)
    }

    @Test
    fun fortuneMapIsComplete() {
        assertEquals(8, FORTUNE_MAP.size)
        FORTUNE_MAP.values.forEach { assertEquals(8, it.size) }
        assertEquals(FortuneStar.生气, FORTUNE_MAP["坎"]?.get("巽"))
        assertEquals(FortuneStar.绝命, FORTUNE_MAP["坎"]?.get("坤"))
    }

    @Test
    fun houseDataLoads() {
        val data = HouseDataLoader.load()
        assertNotNull(data.interpretationFor("父", "离"))
        assertTrue(data.allDirectionsFor("厨").isNotEmpty())
    }
}
