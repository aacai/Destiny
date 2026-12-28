package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View

/**
 * 鸿蒙端功能首页：今日历法由 tyme4oh 提供，入口对齐主应用核心功能。
 */
@Page("destiny_home")
internal class DestinyHomePager : Pager() {

    private var todayInfo by observable("历法加载中…")
    private var todayDate by observable("")

    override fun createExternalModules(): Map<String, Module> = ohosExternalModules()

    override fun created() {
        super.created()
        reloadCalendar()
    }

    private fun reloadCalendar() {
        val info = acquireModule<KRTymeModule>(KRTymeModule.MODULE_NAME)
            .calendarInfo(JSONObject()) ?: return
        todayDate = info.optString("solar")
        todayInfo = "${info.optString("lunar")} · ${info.optString("term")} · ${info.optString("sixtyCycle")}"
    }

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            View {
                attr {
                    backgroundColor(OhosColors.BG)
                    paddingTop(ctx.pagerData.safeAreaInsets.top + 16f)
                    paddingBottom(ctx.pagerData.safeAreaInsets.bottom + 24f)
                    paddingLeft(20f)
                    paddingRight(20f)
                }
                Text {
                    attr {
                        text("Destiny")
                        fontSize(30f)
                        color(OhosColors.TEXT)
                    }
                }
                Text {
                    attr {
                        text("紫微 · 八字 · 七政 · 六爻 · 梅花 · 奇门")
                        fontSize(13f)
                        color(OhosColors.SECONDARY)
                        marginTop(6f)
                    }
                }
                View {
                    attr {
                        backgroundColor(OhosColors.CARD)
                        borderRadius(14f)
                        padding(16f)
                        marginTop(20f)
                    }
                    Text {
                        attr {
                            text(ctx.todayDate)
                            fontSize(13f)
                            color(OhosColors.SECONDARY)
                        }
                    }
                    Text {
                        attr {
                            text(ctx.todayInfo)
                            fontSize(16f)
                            color(OhosColors.PRIMARY)
                            marginTop(6f)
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
                    event {
                        click { ctx.openDestinyPage("destiny_bazi") }
                    }
                    Text {
                        attr {
                            text("八字排盘")
                            fontSize(17f)
                            color(OhosColors.TEXT)
                        }
                    }
                    Text {
                        attr {
                            text("四柱 · 大运 · 流年 · 起运")
                            fontSize(12f)
                            color(OhosColors.SECONDARY)
                            marginTop(4f)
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
                    event {
                        click { ctx.openDestinyPage("destiny_profiles") }
                    }
                    Text {
                        attr {
                            text("我的档案")
                            fontSize(17f)
                            color(OhosColors.TEXT)
                        }
                    }
                    Text {
                        attr {
                            text("命例与卜卦记录（本地数据库）")
                            fontSize(12f)
                            color(OhosColors.SECONDARY)
                            marginTop(4f)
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
                    event {
                        click { ctx.openDestinyPage("destiny_settings") }
                    }
                    Text {
                        attr {
                            text("设置与工具")
                            fontSize(17f)
                            color(OhosColors.TEXT)
                        }
                    }
                    Text {
                        attr {
                            text("主题 · 文件 · 关于")
                            fontSize(12f)
                            color(OhosColors.SECONDARY)
                            marginTop(4f)
                        }
                    }
                }
            }
        }
    }
}
