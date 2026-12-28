package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.directives.vfor
import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONArray
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.reactive.handler.observableList
import com.tencent.kuikly.core.views.List
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View

private data class ProfileItem(
    val id: String,
    val name: String,
    val summary: String,
    val birthday: String,
)

/** 档案列表：从 @ohos.data.relationalStore 读取，支持删除与跳转排盘。 */
@Page("destiny_profiles")
internal class ProfileListPager : Pager() {

    private var profiles by observableList<ProfileItem>()
    private var status by observable("加载中…")

    override fun createExternalModules(): Map<String, Module> = ohosExternalModules()

    override fun created() {
        super.created()
        reload()
    }

    private fun reload() {
        acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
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
                                id = obj.optString("id"),
                                name = obj.optString("name"),
                                summary = obj.optString("baziSummary"),
                                birthday = obj.optString("solarDateDisplay"),
                            )
                        )
                    }
                }
                profiles.diffUpdate(items)
                status = if (items.isEmpty()) "暂无档案，可在八字排盘页保存命例" else "共 ${items.size} 条档案"
            }
    }

    private fun remove(id: String) {
        acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
            .deleteById(id) { data ->
                if (data?.optBoolean("ok") == true) reload()
            }
    }

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            View {
                attr {
                    backgroundColor(OhosColors.BG)
                    paddingTop(ctx.pagerData.safeAreaInsets.top + 12f)
                    paddingBottom(ctx.pagerData.safeAreaInsets.bottom + 20f)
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
                        text("我的档案")
                        fontSize(24f)
                        color(OhosColors.TEXT)
                    }
                }
                Text {
                    attr {
                        text(ctx.status)
                        fontSize(13f)
                        color(OhosColors.SECONDARY)
                        marginTop(6f)
                    }
                }
                List {
                    attr {
                        marginTop(16f)
                    }
                    vfor({ ctx.profiles }) { item ->
                        View {
                            attr {
                                backgroundColor(OhosColors.CARD)
                                borderRadius(14f)
                                padding(16f)
                                marginBottom(12f)
                            }
                            Text {
                                attr {
                                    text(item.name)
                                    fontSize(17f)
                                    color(OhosColors.TEXT)
                                }
                            }
                            Text {
                                attr {
                                    text(item.birthday)
                                    fontSize(12f)
                                    color(OhosColors.SECONDARY)
                                    marginTop(4f)
                                }
                            }
                            Text {
                                attr {
                                    text(item.summary.replace("\n", " · "))
                                    fontSize(12f)
                                    color(OhosColors.PRIMARY)
                                    marginTop(6f)
                                    lines(2)
                                }
                            }
                            View {
                                attr { marginTop(8f) }
                                event {
                                    click { ctx.remove(item.id) }
                                }
                                Text {
                                    attr {
                                        text("删除")
                                        fontSize(13f)
                                        color(OhosColors.RED)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
