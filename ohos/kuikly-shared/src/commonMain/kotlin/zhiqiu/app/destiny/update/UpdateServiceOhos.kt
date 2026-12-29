package zhiqiu.app.destiny.update

import com.tencent.kuikly.core.module.NetworkModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume

const val CURRENT_APP_VERSION = "1.0.0"

private const val REPOSITORY = "https://github.com/aacai/Destiny"
private val MIRRORS = listOf(
    "https://v4.gh-proxy.org/",
    "https://v6.gh-proxy.org/",
    "https://cdn.gh-proxy.org/",
    "https://xiwuxian.gh-proxy.org/",
)

sealed interface UpdateResult {
    data class Available(
        val version: String,
        val notes: String,
        val downloadUrl: String,
    ) : UpdateResult

    data class Current(val version: String = CURRENT_APP_VERSION) : UpdateResult

    data class Failed(val message: String) : UpdateResult
}

/** 由 SettingsPager 在 Pager 作用域注入 NetworkModule。 */
object OhosUpdateNetworkHolder {
    var network: NetworkModule? = null
}

/** 鸿蒙端等价更新检查：复用主工程镜像策略，走 Kuikly NetworkModule（短超时 10s）。 */
class UpdateService {
    suspend fun check(): UpdateResult = try {
        withTimeout(10_000L) {
            var lastError = "无法连接更新服务器"
            for (mirror in MIRRORS) {
                when (val result = checkMirror(mirror)) {
                    is UpdateResult.Available, is UpdateResult.Current -> return@withTimeout result
                    is UpdateResult.Failed -> lastError = result.message
                }
            }
            UpdateResult.Failed(lastError)
        }
    } catch (_: Exception) {
        UpdateResult.Failed("检查更新超时")
    }

    private suspend fun checkMirror(mirror: String): UpdateResult {
        val network = OhosUpdateNetworkHolder.network ?: return UpdateResult.Failed("网络模块不可用")
        val url = "${mirror}${REPOSITORY.removePrefix("https://")}/releases/latest"
        val raw = suspendCancellableCoroutine<String?> { cont ->
            network.httpRequest(
                url = url,
                isPost = false,
                param = JSONObject(),
                headers = JSONObject().put("Accept", "application/json"),
                timeout = 8,
            ) { data, success, errorMsg, _ ->
                if (cont.isActive) cont.resume(if (success) data.toString() else null)
            }
        } ?: return UpdateResult.Failed("服务器返回失败")

        val release = runCatching { JSONObject(raw) }.getOrNull() ?: return UpdateResult.Failed("发布信息解析失败")
        val version = release.optString("tag_name").removePrefix("v")
            .ifBlank { release.optString("name").removePrefix("v") }
        if (version.isBlank()) return UpdateResult.Failed("发布信息缺少版本号")
        if (compareVersions(version, CURRENT_APP_VERSION) <= 0) return UpdateResult.Current()
        val assets = release.optJSONArray("assets")
        var sourceUrl = release.optString("html_url")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                if (name.startsWith("Destiny-") && name.contains("harmony", ignoreCase = true)) {
                    sourceUrl = asset.optString("browser_download_url").ifBlank { sourceUrl }
                    break
                }
            }
        }
        return UpdateResult.Available(
            version = version,
            notes = release.optString("body").trim(),
            downloadUrl = if (sourceUrl.startsWith("http")) mirror + sourceUrl.removePrefix("https://") else sourceUrl,
        )
    }

    private fun compareVersions(a: String, b: String): Int {
        val pa = a.split('.').mapNotNull { it.toIntOrNull() }
        val pb = b.split('.').mapNotNull { it.toIntOrNull() }
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val x = pa.getOrElse(i) { 0 }
            val y = pb.getOrElse(i) { 0 }
            if (x != y) return x.compareTo(y)
        }
        return 0
    }
}
