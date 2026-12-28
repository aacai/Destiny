package zhiqiu.app.destiny.ohos

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.layout.FlexDirection
import com.tencent.kuikly.core.module.Module
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Input
import com.tencent.kuikly.core.views.Scroller
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View

/** 八字排盘页：输入出生信息，调用 tyme4oh 排盘，并可存入本地档案库。 */
@Page("destiny_bazi")
internal class BaziPager : Pager() {

    private var name by observable("")
    private var gender by observable("男")
    private var year by observable("1990")
    private var month by observable("6")
    private var day by observable("15")
    private var hour by observable("10")
    private var minute by observable("30")
    private var resultText by observable("填写出生信息后点击「开始排盘」")
    private var saveHint by observable("")

    override fun createExternalModules(): Map<String, Module> = ohosExternalModules()

    private fun inputParams(): JSONObject = JSONObject()
        .put("year", year.toIntOrNull() ?: 1990)
        .put("month", month.toIntOrNull() ?: 1)
        .put("day", day.toIntOrNull() ?: 1)
        .put("hour", hour.toIntOrNull() ?: 0)
        .put("minute", minute.toIntOrNull() ?: 0)
        .put("second", 0)
        .put("gender", gender)

    private fun calculate() {
        val data = acquireModule<KRTymeModule>(KRTymeModule.MODULE_NAME)
            .eightChar(inputParams())
        if (data == null) {
            resultText = "排盘失败，请检查日期（如 1900-2100 年）"
            return
        }
        val lines = mutableListOf<String>()
        lines.add(data.optString("solarLabel"))
        lines.add(data.optString("termLabel"))
        lines.add(data.optString("qiYunLabel"))
        lines.add("")
        lines.add("【四柱】")
        val pillars = data.optJSONArray("pillars")
        if (pillars != null) {
            for (i in 0 until pillars.length()) {
                val p = pillars.optJSONObject(i) ?: continue
                lines.add("${p.optString("title")}  ${p.optString("name")}  " +
                    "干神:${p.optString("stemGod")}  支神:${p.optString("branchGod")}  藏干:${p.optString("hideBrief")}")
            }
        }
        lines.add("")
        lines.add("【大运】")
        val decades = data.optJSONArray("decades")
        if (decades != null) {
            for (i in 0 until decades.length()) {
                val d = decades.optJSONObject(i) ?: continue
                lines.add("${d.optString("startAge")}-${d.optString("endAge")}岁  ${d.optString("startYear")}  ${d.optString("name")}")
            }
        }
        lines.add("")
        lines.add("【流年】")
        val years = data.optJSONArray("years")
        if (years != null) {
            for (i in 0 until years.length()) {
                val y = years.optJSONObject(i) ?: continue
                lines.add("${y.optString("year")}年  ${y.optString("age")}岁  ${y.optString("name")}")
            }
        }
        resultText = lines.joinToString("\n")
        saveHint = ""
    }

    private fun saveProfile() {
        val now = 1700000000000L
        val profile = JSONObject()
            .put("id", "ohos_${now}_${(0..9999).random()}")
            .put("name", name.ifEmpty { "未命名命例" })
            .put("gender", gender)
            .put("birthdayType", "solar")
            .put("birthday", "$year-$month-$day")
            .put("timeIndex", 0)
            .put("isLeapMonth", 0)
            .put("fixLeap", 1)
            .put("solarDateDisplay", "$year-$month-$day $hour:$minute")
            .put("baziSummary", resultText.lineSequence().firstOrNull() ?: "")
            .put("caseType", "bazi")
            .put("groupName", "默认")
            .put("createdAt", now)
            .put("updatedAt", now)
        acquireModule<KRDatabaseModule>(KRDatabaseModule.MODULE_NAME)
            .insert(profile) { data ->
                saveHint = if (data?.optBoolean("ok") == true) "已保存到档案" else "保存失败"
            }
    }

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            Scroller {
                attr {
                    backgroundColor(OhosColors.BG)
                    paddingTop(ctx.pagerData.safeAreaInsets.top + 12f)
                    paddingBottom(ctx.pagerData.safeAreaInsets.bottom + 24f)
                    paddingLeft(20f)
                    paddingRight(20f)
                }
                View {
                    attr {
                        paddingBottom(12f)
                    }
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
                        text("八字排盘")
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
                    Text {
                        attr {
                            text("姓名")
                            fontSize(13f)
                            color(OhosColors.SECONDARY)
                        }
                    }
                    Input {
                        attr {
                            overflow(true)
                            placeholder("姓名（可选）")
                            fontSize(16f)
                            color(OhosColors.TEXT)
                            marginTop(6f)
                            backgroundColor(OhosColors.BG)
                            borderRadius(8f)
                        }
                        event {
                            textDidChange { ctx.name = it.text }
                        }
                    }
                    Text {
                        attr {
                            text("性别：${ctx.gender}（点击切换）")
                            fontSize(14f)
                            color(OhosColors.PRIMARY)
                            marginTop(12f)
                        }
                    }
                    event {
                        click { ctx.gender = if (ctx.gender == "男") "女" else "男" }
                    }
                    View {
                        attr {
                            flexDirection(FlexDirection.ROW)
                            marginTop(8f)
                        }
                        Input {
                            attr {
                                overflow(true)
                                width(56f)
                                placeholder("年")
                                keyboardTypeNumber()
                                fontSize(14f)
                                color(OhosColors.TEXT)
                                backgroundColor(OhosColors.BG)
                                borderRadius(8f)
                            }
                            event { textDidChange { ctx.year = it.text } }
                        }
                        Input {
                            attr {
                                overflow(true)
                                width(48f)
                                placeholder("月")
                                keyboardTypeNumber()
                                fontSize(14f)
                                color(OhosColors.TEXT)
                                backgroundColor(OhosColors.BG)
                                borderRadius(8f)
                                marginLeft(8f)
                            }
                            event { textDidChange { ctx.month = it.text } }
                        }
                        Input {
                            attr {
                                overflow(true)
                                width(48f)
                                placeholder("日")
                                keyboardTypeNumber()
                                fontSize(14f)
                                color(OhosColors.TEXT)
                                backgroundColor(OhosColors.BG)
                                borderRadius(8f)
                                marginLeft(8f)
                            }
                            event { textDidChange { ctx.day = it.text } }
                        }
                        Input {
                            attr {
                                overflow(true)
                                width(48f)
                                placeholder("时")
                                keyboardTypeNumber()
                                fontSize(14f)
                                color(OhosColors.TEXT)
                                backgroundColor(OhosColors.BG)
                                borderRadius(8f)
                                marginLeft(8f)
                            }
                            event { textDidChange { ctx.hour = it.text } }
                        }
                        Input {
                            attr {
                                overflow(true)
                                width(48f)
                                placeholder("分")
                                keyboardTypeNumber()
                                fontSize(14f)
                                color(OhosColors.TEXT)
                                backgroundColor(OhosColors.BG)
                                borderRadius(8f)
                                marginLeft(8f)
                            }
                            event { textDidChange { ctx.minute = it.text } }
                        }
                    }
                    View {
                        attr {
                            backgroundColor(OhosColors.PRIMARY)
                            borderRadius(10f)
                            padding(12f)
                            marginTop(16f)
                        }
                        event {
                            click { ctx.calculate() }
                        }
                        Text {
                            attr {
                                text("开始排盘")
                                fontSize(16f)
                                color(OhosColors.WHITE)
                                textAlignCenter()
                            }
                        }
                    }
                    View {
                        attr {
                            backgroundColor(OhosColors.PRIMARY_LIGHT)
                            borderRadius(10f)
                            padding(12f)
                            marginTop(10f)
                        }
                        event {
                            click { ctx.saveProfile() }
                        }
                        Text {
                            attr {
                                text("保存到档案${if (ctx.saveHint.isEmpty()) "" else " · ${ctx.saveHint}"}")
                                fontSize(15f)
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
                        marginTop(14f)
                    }
                    Text {
                        attr {
                            text(ctx.resultText)
                            fontSize(14f)
                            color(OhosColors.TEXT)
                        }
                    }
                }
            }
        }
    }
}
