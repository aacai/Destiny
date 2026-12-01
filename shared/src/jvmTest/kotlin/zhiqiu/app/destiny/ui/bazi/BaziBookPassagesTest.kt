package zhiqiu.app.destiny.ui.bazi

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class BaziBookPassagesTest {

    /** 甲生子月：逐本核对是否定位到该书真正对应的条文。 */
    @Test
    fun jiaZiPassagesHitTheRightText() {
        val expected = mapOf(
            "qiongtongbaojian" to "十一月甲木",
            "ditiunsui" to "甲为根干之木",
            "bazitiyao" to "子月甲日乙丑时",
            "zipingzhenquan" to "假如甲生子月",
            "tianyuanwuxianjing" to "甲子乃天赦之格",
            "shenfengtongkao" to "甲寅甲子",
            "qianliminggao" to "甲生子月，干透癸水",
            "wuxingjingji" to "甲子从革之金",
            "lixuzhongmingshu" to "甲子天官藏",
        )
        // 唯一信源：所有平台都从 shared 的 composeResources 读取。
        val booksDir = "src/commonMain/composeResources/files/books"

        BaziBookPassages.books.forEach { ref ->
            val path = "$booksDir/${ref.id}.txt"
            val text = File(path).readText()
            val passage = BaziBookPassages.extract(ref.id, ref.title, text, "甲", "子")
            val joined = passage.lines.joinToString("\n")
            assertTrue(
                joined.contains(expected.getValue(ref.id)),
                "${ref.title} 未定位到对应条文：\n$joined",
            )
        }
    }
}
