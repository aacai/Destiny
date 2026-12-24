package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.views.Text
import zhiqiu.crypto.sha256

/**
 * 鸿蒙端 Kuikly 首页。
 * 直接复用主工程 crypto-core 的纯 Kotlin 实现，验证「一套纯逻辑 + Kuikly 渲染」链路已打通。
 */
@Page("destiny_home")
internal class DestinyHomePager : Pager() {

    override fun body(): ViewBuilder {
        val digest = sha256("Destiny Kuikly OHOS".encodeToByteArray())
            .joinToString("") { "%02x".format(it) }
        return {
            attr {
                backgroundColor(Color.WHITE)
                padding(24f)
            }
            Text {
                attr {
                    text("Destiny · 鸿蒙版（Kuikly）")
                    fontSize(24f)
                    color(Color.BLACK)
                }
            }
            Text {
                attr {
                    text("crypto-core sha256 复用验证：$digest")
                    fontSize(13f)
                    color(Color.GRAY)
                    marginTop(16f)
                }
            }
        }
    }
}
