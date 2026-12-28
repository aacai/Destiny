package zhiqiu.app.destiny.ohos

import androidx.compose.runtime.*
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.foundation.lazy.LazyColumn
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.core.annotations.Page
import zhiqiu.app.destiny.ui.components.DestinyCard
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** 设置与工具：主题偏好（SP）、文件读写（@ohos.file.fs）、关于。 */
@Page("destiny_settings")
internal class SettingsPager : ComposePage() {

    private var fileInfo by mutableStateOf("")

    private fun testFileIo() {
        val file = acquireModule<KRFileModule>(KRFileModule.MODULE_NAME)
        val dir = file.filesDir()
        val path = if (dir.endsWith("/")) "${dir}ohos_selftest.txt" else "$dir/ohos_selftest.txt"
        val ok = file.writeText(path, "Destiny OHOS file test")
        val read = file.readText(path)
        val list = file.list(dir)
        fileInfo = "写入:${if (ok) "成功" else "失败"} · 读取:$read · 文件数:${list?.optJSONArray("names")?.length() ?: 0}"
    }

    @Composable
    override fun Screen() {
        Header("设置")
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                DestinyCard(Modifier.fillMaxWidth()) {
                    Action(if (dark) "深色模式 · 已开启" else "深色模式 · 已关闭") { toggleTheme() }
                }
            }
            item {
                DestinyCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("本地存储", color = DestinyTheme.ink, fontSize = 18.sp)
                        Action("检查文件读写") { testFileIo() }
                        if (fileInfo.isNotEmpty()) Text(fileInfo, color = DestinyTheme.muted)
                    }
                }
            }
            item { Text("Destiny · 鸿蒙版", color = DestinyTheme.muted) }
        }
    }
}
