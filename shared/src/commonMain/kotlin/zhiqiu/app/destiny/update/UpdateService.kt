package zhiqiu.app.destiny.update

import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import zhiqiu.app.destiny.Platform
import zhiqiu.app.destiny.getPlatform

const val CURRENT_APP_VERSION = "1.0.0"

private const val REPOSITORY = "https://github.com/aacai/Destiny"
private val MIRRORS = listOf(
    "https://v4.gh-proxy.org/",
    "https://v6.gh-proxy.org/",
    "https://cdn.gh-proxy.org/",
    "https://xiwuxian.gh-proxy.org/",
)
private val JSON = Json { ignoreUnknownKeys = true; isLenient = true }

@Serializable
private data class GitHubRelease(
    val tag_name: String = "",
    val name: String = "",
    val body: String = "",
    val html_url: String = "",
    val assets: List<GitHubAsset> = emptyList(),
)

@Serializable
private data class GitHubAsset(
    val name: String = "",
    val browser_download_url: String = "",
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

class UpdateService(private val http: HttpClient) {
    suspend fun check(): UpdateResult {
        var lastError = "无法连接更新服务器"
        for (mirror in MIRRORS) {
            try {
                val response = http.get("${mirror}${REPOSITORY.removePrefix("https://")}/releases/latest") {
                    header(HttpHeaders.UserAgent, "Destiny/$CURRENT_APP_VERSION")
                    accept(ContentType.Application.Json)
                }
                if (!response.status.isSuccess()) {
                    lastError = "服务器返回 HTTP ${response.status.value}"
                    continue
                }
                val release = JSON.decodeFromString<GitHubRelease>(response.bodyAsText())
                val version = release.tag_name.removePrefix("v").ifBlank { release.name.removePrefix("v") }
                if (version.isBlank()) {
                    lastError = "发布信息缺少版本号"
                    continue
                }
                if (compareVersions(version, CURRENT_APP_VERSION) <= 0) {
                    return UpdateResult.Current()
                }
                val asset = release.assets.firstOrNull { isExpectedAsset(it.name, getPlatform()) }
                val sourceUrl = asset?.browser_download_url ?: release.html_url
                return UpdateResult.Available(
                    version = version,
                    notes = release.body.trim(),
                    downloadUrl = mirror + sourceUrl.removePrefix("https://"),
                )
            } catch (error: Exception) {
                lastError = error.message?.takeIf { it.isNotBlank() } ?: lastError
            }
        }
        return UpdateResult.Failed(lastError)
    }
}

private fun isExpectedAsset(name: String, platform: Platform): Boolean {
    // Release 的 tag 和资产文件名可能来自不同的构建任务，平台后缀更可靠。
    return when {
        platform.name.startsWith("Android") -> name.startsWith("Destiny-") && name.endsWith("-release.apk")
        platform.name.contains("mac", ignoreCase = true) -> name.startsWith("Destiny-") && name.endsWith("-arm64.dmg")
        platform.name.contains("Windows", ignoreCase = true) -> name.startsWith("Destiny-") && name.endsWith("-x64.msi")
        platform.name.contains("Linux", ignoreCase = true) -> name.startsWith("Destiny-") && name.endsWith("-x64.deb")
        else -> false
    }
}

private fun compareVersions(left: String, right: String): Int {
    val a = left.split('.', '-', '+').map { it.toIntOrNull() ?: 0 }
    val b = right.split('.', '-', '+').map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(a.size, b.size)) {
        val result = (a.getOrElse(i) { 0 }).compareTo(b.getOrElse(i) { 0 })
        if (result != 0) return result
    }
    return 0
}
