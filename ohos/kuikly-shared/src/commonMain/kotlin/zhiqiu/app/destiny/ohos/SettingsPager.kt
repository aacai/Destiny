package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.module.SharedPreferencesModule
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View

/** 设置与工具：主题偏好（SP）、文件读写（@ohos.file.fs）、关于。 */
@Page("destiny_settings")
internal class SettingsPager : Pager() {

    private var darkMode by observable(false)
    private var fileInfo by observable("")

    override fun createExternalModules(): Map<String, Module> = ohosExternalModules()

    override fun created() {
        super.created()
        val sp = acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
        darkMode = sp.getString("dark_mode") == "1"
        val filesDir = acquireModule<KRFileModule>(KRFileModule.MODULE_NAME).filesDir()
        fileInfo = "应用文件目录：$filesDir"
    }

    private fun toggleTheme() {
        darkMode = !darkMode
        acquireModule<SharedPreferencesModule>(SharedPreferencesModule.MODULE_NAME)
            .setString("dark_mode", if (darkMode) "1" else "0")
    }

    private fun testFileIo() {
        val file = acquireModule<KRFileModule>(KRFileModule.MODULE_NAME)
        val dir = file.filesDir()
        val path = if (dir.endsWith("/")) "${dir}ohos_selftest.txt" else "$dir/ohos_selftest.txt"
        val ok = file.writeText(path, "Destiny OHOS file test")
        val read = file.readText(path)
        val list = file.list(dir)
        fileInfo = "写入:${if (ok) "成功" else "失败"} · 读取:$read · 文件数:${list?.optJSONArray("names")?.length() ?: 0}"
    }

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            View {
                attr {
                    backgroundColor(OhosColors.BG)
                    paddingTop(ctx.pagerData.safeAreaInsets.top + 12f)
                    paddingBottom(ctx.pagerData.safeAreaInsets.bottom + 24f)
                    paddingLeft(20f)
                    paddingRight(20f)
                }
                View {
                    attr { paddingBottom(12f) }
                    event {
                        click { ctx.acquireModule<RouterModule>(RouterModule.MODULE_NAME).closePage() }
                    }
                    Text {
                        attr {
                            text("‹ 返回")
                            fontSize(18f)
                            color(OhosColors.PRIMARY)
                        }
                    }
                }
                Text {
                    attr {
                        text("设置与工具")
                        fontSize(24f)
                        color(OhosColors.TEXT)
                    }
                }
                View {
                    attr {
                        backgroundColor(OhosColors.CARD)
                        borderRadius(14f)
                        padding(16f)
                        marginTop(16f)
                    }
                    event { click { ctx.toggleTheme() } }
                    Text {
                        attr {
                            text("深色模式：${if (ctx.darkMode) "开启" else "关闭"}（点击切换）")
                            fontSize(16f)
                            color(OhosColors.TEXT)
                        }
                    }
                }
                View {
                    attr {
                        backgroundColor(OhosColors.CARD)
                        borderRadius(14f)
                        padding(16f)
                        marginTop(12f)
                    }
                    Text {
                        attr {
                            text("文件读写自检")
                            fontSize(16f)
                            color(OhosColors.TEXT)
                        }
                    }
                    Text {
                        attr {
                            text(ctx.fileInfo)
                            fontSize(12f)
                            color(OhosColors.SECONDARY)
                            marginTop(6f)
                        }
                    }
                    View {
                        attr {
                            backgroundColor(OhosColors.PRIMARY_LIGHT)
                            borderRadius(8f)
                            padding(10f)
                            marginTop(12f)
                        }
                        event { click { ctx.testFileIo() } }
                        Text {
                            attr {
                                text("运行读写测试")
                                fontSize(14f)
                                color(OhosColors.PRIMARY)
                                textAlignCenter()
                            }
                        }
                    }
                }
                View {
                    attr {
                        backgroundColor(OhosColors.CARD)
                        borderRadius(14f)
                        padding(16f)
                        marginTop(12f)
                    }
                    Text {
                        attr {
                            text("关于 Destiny · 鸿蒙版")
                            fontSize(16f)
                            color(OhosColors.TEXT)
                        }
                    }
                    Text {
                        attr {
                            text("Kuikly Compose/DSL + 鸿蒙原生能力桥接（tyme4oh / RDB / fs）")
                            fontSize(12f)
                            color(OhosColors.SECONDARY)
                            marginTop(6f)
                        }
                    }
                }
            }
        }
    }
}
