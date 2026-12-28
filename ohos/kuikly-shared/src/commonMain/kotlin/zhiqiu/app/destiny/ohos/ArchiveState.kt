package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.foundation.lazy.LazyColumn
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.compose.foundation.lazy.LazyListState
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.GlassDockContentInset
import zhiqiu.app.destiny.ui.theme.DestinyTheme
import com.tencent.kuikly.core.nvi.serialization.json.JSONArray

import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import zhiqiu.app.destiny.ui.components.DestinyInputField

private data class ProfileItem(
    val raw: JSONObject,
    val id: String,
    val name: String,
    val summary: String,
    val birthday: String,
)

internal class ArchiveState(private val database: KRDatabaseModule) {
    private var profiles by mutableStateOf(emptyList<ProfileItem>())
    private var status by mutableStateOf("加载中…")

    fun reload() {
        database
            .selectAll { data ->
                if (data?.optBoolean("ok") != true) {
                    status = "读取档案失败：${data?.optString("error") ?: "未知错误"}"
                    return@selectAll
                }
                val items = mutableListOf<ProfileItem>()
                val raw = data.optString("items")
                if (raw.isNotEmpty()) {
                    val arr = JSONArray(raw)
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        items.add(
                            ProfileItem(
                                raw = obj,
                                id = obj.optString("id"),
                                name = obj.optString("name"),
                                summary = obj.optString("baziSummary"),
                                birthday = obj.optString("solarDateDisplay"),
                            )
                        )
                    }
                }
                profiles = items
                status = if (items.isEmpty()) "暂无档案，可在八字排盘页保存命例" else "共 ${items.size} 条档案"
            }
    }

    private fun remove(id: String) {
        database
            .deleteById(id) { data ->
                if (data?.optBoolean("ok") == true) reload()
            }
    }

    private var query by mutableStateOf("")

    @Composable
    fun Content(state: LazyListState, open: (JSONObject) -> Unit) {
        var pending by remember { mutableStateOf<String?>(null) }
        LazyColumn(state = state, contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = GlassDockContentInset), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text(status, color = DestinyTheme.muted) }
            item { DestinyInputField(query, { query = it }, placeholder = "搜索姓名、分组、备注或日期") }
            val matches = profiles.filter { p ->
                listOf(p.name, p.birthday, p.raw.optString("groupName"), p.raw.optString("note"))
                    .any { it.contains(query.trim(), ignoreCase = true) }
            }
            if (matches.isEmpty() && query.isNotBlank()) item { Text("没有匹配的命例", color = DestinyTheme.muted) }
            matches.forEach { profile ->
                item(key = profile.id) {
                    DestinyCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(profile.name + " · " + profile.raw.optString("groupName"), color = DestinyTheme.ink, fontSize = 18.sp)
                            Text(profile.birthday, color = DestinyTheme.muted)
                            Text(profile.summary, color = DestinyTheme.ink)
                            val note = profile.raw.optString("note")
                            if (note.isNotBlank()) Text(note, color = DestinyTheme.muted)
                            Row {
                                Action("查看与编辑") { open(profile.raw) }
                                if (pending == profile.id) {
                                    Action("取消") { pending = null }
                                    Action("确认删除") { pending = null; remove(profile.id) }
                                } else Action("删除") { pending = profile.id }
                            }
                        }
                    }
                }
            }
        }
    }
}
