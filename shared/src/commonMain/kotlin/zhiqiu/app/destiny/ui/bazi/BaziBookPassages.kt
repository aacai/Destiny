package zhiqiu.app.destiny.ui.bazi

import destiny.shared.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 用户指定的九本命理书，顺序即页面 Tab 顺序。 */
data class BaziBookRef(val id: String, val title: String)

data class BaziBookPassage(val lines: List<String>)

private data class SrcLine(val title: String, val text: String)

/** 按日主天干 + 月令地支，从本地古籍里定位到真正命中的那几句。 */
object BaziBookPassages {
    val books = listOf(
        BaziBookRef("qiongtongbaojian", "穷通宝鉴"),
        BaziBookRef("ditiunsui", "滴天髓"),
        BaziBookRef("bazitiyao", "八字提要"),
        BaziBookRef("zipingzhenquan", "子平真诠"),
        BaziBookRef("tianyuanwuxianjing", "天元巫咸经"),
        BaziBookRef("shenfengtongkao", "神峰通考"),
        BaziBookRef("qianliminggao", "千里命稿"),
        BaziBookRef("wuxingjingji", "五行精纪"),
        BaziBookRef("lixuzhongmingshu", "李虚中命书"),
    )

    private val monthNumber = mapOf(
        "子" to "十一", "丑" to "十二", "寅" to "正", "卯" to "二",
        "辰" to "三", "巳" to "四", "午" to "五", "未" to "六",
        "申" to "七", "酉" to "八", "戌" to "九", "亥" to "十",
    )

    private val season = mapOf(
        "寅" to "春", "卯" to "春", "辰" to "春",
        "巳" to "夏", "午" to "夏", "未" to "夏",
        "申" to "秋", "酉" to "秋", "戌" to "秋",
        "亥" to "冬", "子" to "冬", "丑" to "冬",
    )

    private val element = mapOf(
        "甲" to "木", "乙" to "木", "丙" to "火", "丁" to "火", "戊" to "土",
        "己" to "土", "庚" to "金", "辛" to "金", "壬" to "水", "癸" to "水",
    )

    suspend fun load(dayStem: String, monthBranch: String): Map<String, BaziBookPassage> =
        withContext(Dispatchers.Default) {
            books.associate { ref ->
                val text = runCatching {
                    Res.readBytes("files/books/${ref.id}.txt").decodeToString()
                }.getOrNull().orEmpty()
                ref.id to extract(ref.id, ref.title, text, dayStem, monthBranch)
            }
        }

    fun extract(
        bookId: String,
        bookTitle: String,
        text: String,
        dayStem: String,
        monthBranch: String,
    ): BaziBookPassage {
        if (dayStem.isBlank() || monthBranch.isBlank()) {
            return BaziBookPassage(listOf("等待排盘后显示对应条文。"))
        }
        val src = sourceLines(text)
        if (src.isEmpty()) {
            return BaziBookPassage(listOf("《$bookTitle》文本未能加载。"))
        }

        val scored = src.mapIndexedNotNull { index, line ->
            val points = scoreLine(bookId, line, dayStem, monthBranch)
            if (points > 0) index to points else null
        }
        if (scored.isEmpty()) {
            return BaziBookPassage(
                listOf("《$bookTitle》暂无与「${dayStem}生${monthBranch}月」直接对应的条文。"),
            )
        }

        // 只保留精确度最高的命中点：宁可少，也不要从整章开头堆一堆无关文字。
        val best = scored.maxOf { it.second }
        val centers = scored.filter { it.second == best }.map { it.first }.sorted().take(8)
        val windows = mutableListOf<IntRange>()
        centers.forEach { center ->
            val start = (center - 1).coerceAtLeast(0)
            val end = (center + 2).coerceAtMost(src.lastIndex)
            val last = windows.lastOrNull()
            if (last != null && start <= last.last + 1) {
                windows[windows.lastIndex] = minOf(start, last.first)..maxOf(end, last.last)
            } else {
                windows += start..end
            }
        }

        val out = mutableListOf<String>()
        windows.take(6).forEach { range ->
            val title = src[range.first].title
            if (title.isNotBlank()) out += "【$title】"
            range.forEach { out += src[it].text }
        }
        return BaziBookPassage(out)
    }

    /** 每本书的组织方式不同，用各自最精确的锚点定位，避免泛匹配到别的干支。 */
    private fun scoreLine(bookId: String, line: SrcLine, stem: String, branch: String): Int {
        val body = line.text
        val title = line.title
        val monthNum = monthNumber[branch] ?: ""
        val stemElement = stem + (element[stem] ?: "")
        val seasonName = season[branch] ?: ""

        // 这两本书的序文里也有「甲子」，但不是命例，先剔掉。
        if (bookId == "shenfengtongkao" && body.startsWith("神峰子曰")) return 0
        if (bookId == "wuxingjingji" && body.startsWith("自术家者流兴")) return 0

        val exact = when (bookId) {
            "ditiunsui" -> emptyList()
            "qiongtongbaojian" -> listOf("${monthNum}月${stem}", "${seasonName}${stemElement}")
            "bazitiyao" -> listOf("${branch}月${stem}日")
            "zipingzhenquan" -> listOf("${stem}生${branch}月")
            "tianyuanwuxianjing" -> listOf("论${stemElement}篇", "${stem}${branch}")
            "qianliminggao" -> listOf("${stem}生${branch}月")
            else -> listOf("${stem}${branch}")
        }
        if (exact.any { body.contains(it) || title.contains(it) }) return 20

        // 滴天髓按天干分章，没有按月令分条，取该天干章。
        if (bookId == "ditiunsui" && title == stemElement) return 12

        return 0
    }

    private fun sourceLines(text: String): List<SrcLine> {
        val result = mutableListOf<SrcLine>()
        var title = ""
        text.lines().forEach { raw ->
            val line = raw.trim().removePrefix("\uFEFF").trim()
            if (line.isEmpty() || line == "__TOC__") return@forEach
            val heading = headingOf(line)
            if (heading != null) {
                title = heading
                result += SrcLine(title, line)
                return@forEach
            }
            splitLongLine(line).forEach { result += SrcLine(title, it) }
        }
        return result
    }

    private fun headingOf(line: String): String? = when {
        line.startsWith("=") && line.endsWith("=") && line.length > 2 -> line.trim('=').trim()
        line.startsWith("#") -> line.trim('#').trim()
        line.startsWith("第") && line.contains("章") -> line
        line.startsWith("卷") && line.length <= 12 -> line
        else -> null
    }

    /** 李虚中命书等整段超长，按句读切开，命中点才能落在正确的小段上。 */
    private fun splitLongLine(line: String): List<String> {
        if (line.length <= 320) return listOf(line)
        val parts = mutableListOf<String>()
        val sb = StringBuilder()
        line.forEach { ch ->
            sb.append(ch)
            if ((ch == '。' || ch == '；' || ch == '？' || ch == '！') && sb.length >= 200) {
                parts += sb.toString()
                sb.clear()
            }
            if (sb.length >= 320) {
                parts += sb.toString()
                sb.clear()
            }
        }
        if (sb.isNotEmpty()) parts += sb.toString()
        return parts
    }
}
