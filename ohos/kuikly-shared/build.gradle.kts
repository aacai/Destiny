import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    kotlin("multiplatform")
    kotlin("plugin.compose")
    id("com.google.devtools.ksp")
}

val kuiklyArtifact = providers.gradleProperty("kuikly.artifact").get()
val coreDirs = providers.gradleProperty("destiny.coreDirs").get().split(",")

// tyme4kt publishes common Kotlin sources but no ohosArm64 binary.
val tymeSources by configurations.creating { isTransitive = false }
dependencies { add(tymeSources.name, "cn.6tail:tyme4kt:1.5.0:sources@jar") }
val unpackTyme by tasks.registering(Sync::class) {
    from(provider { zipTree(tymeSources.singleFile) })
    include("commonMain/**/*.kt")
    into(layout.buildDirectory.dir("generated/tyme"))
}

// Keep the date arithmetic from ComposeIztro. OHOS supplies currentSolarDate via localtime_r.
val chartDates by tasks.registering {
    val source = rootDir.parentFile.resolve("third_party/ComposeIztro/shared/src/commonMain/kotlin/zhiqiu/iztro/ui/HoroscopeDate.kt")
    val out = layout.buildDirectory.file("generated/chartDates/HoroscopeDate.kt")
    inputs.file(source)
    outputs.dir(layout.buildDirectory.dir("generated/chartDates"))
    doLast {
        val code = source.readText()
        val start = code.indexOf("data class SolarDate(")
        require(start >= 0)
        out.get().asFile.writeText("package zhiqiu.iztro.ui\n\n" + code.substring(start))
    }
}

// Share the application layouts. Kuikly uses AndroidX runtime with its own UI namespace.
val adaptDestinyUi by tasks.registering(Sync::class) {
    inputs.property("adaptUiRules", "settings-screen-v2")
    val repo = rootDir.parentFile
    from(repo.resolve("third_party/ComposeIztro/shared/src/commonMain/kotlin/zhiqiu/iztro")) {
        include("ui/*.kt", "AstrolabeBridge.kt", "AstrolabeDemo.kt", "IztrolabeProps.kt", "RememberIztro.kt")
        exclude("ui/HoroscopeDate.kt")
        // Kuikly clips centered, wrap-content native labels inside a scrolling row.
        filesMatching("ui/HoroscopeTimeline.kt") {
            filter { line: String -> line.replace("textAlign = TextAlign.Center,", "textAlign = TextAlign.Start,") }
        }
        filesMatching("ui/IzpalaceCenter.kt") {
            filter { line: String -> if (line.startsWith("package ")) "@file:OptIn(com.tencent.kuikly.compose.foundation.layout.ExperimentalLayoutApi::class)\n$line" else line }
        }
    }
    for (module in listOf("meihua", "xiaoliuren")) {
        from(repo.resolve("$module/$module-ui/src/commonMain/kotlin")) {
            include("**/*Board.kt", "**/*Theme.kt", "**/UiStrings.kt")
            if (module == "meihua") include("**/MeiHuaScreen.kt")
            if (module == "xiaoliuren") include("**/XiaoLiuRenScreen.kt")
            include("**/BackButton.kt")
            filesMatching("**/BackButton.kt") {
                filter { line: String ->
                    if (line.startsWith("import compose.icons")) "" else line.replace("FeatherIcons.ChevronLeft", "null")
                }
            }
            if (module == "xiaoliuren") {
                // 规则弹窗正文交给 AlertDialog 兼容层的 LazyColumn，规避 chartScroll 溢出
                filesMatching("**/XiaoLiuRenScreen.kt") {
                    filter { line: String -> line.replace(".verticalScroll(rememberScrollState()),", "") }
                }
            }
        }
    }
    from(repo.resolve("bazi/bazi-ui/src/commonMain/kotlin")) { include("**/*.kt") }
    from(repo.resolve("liuyao/liuyao-ui/src/commonMain/kotlin")) {
        include("**/*.kt")
        // Kuikly 无 compose-icons / ImageVector，返回按钮图标由 oinkcompat.Icon 自绘
        filesMatching("**/BackButton.kt") {
            filter { line: String ->
                if (line.startsWith("import compose.icons")) "" else line.replace("FeatherIcons.ChevronLeft", "null")
            }
        }
        // Kuikly 的 LazyColumn 无 flingBehavior/rememberSnapFlingBehavior，滚轮仍由 centerIndex 定位
        filesMatching("**/TimeWheelPicker.kt") {
            filter { line: String ->
                if (line.contains("rememberSnapFlingBehavior") || line.contains("flingBehavior =")) ""
                else line
            }
        }
        // FlowRow 在 Kuikly 需显式 OptIn；卦象定位走兼容层滚动偏移
        for (name in listOf("LiuYaoScreen.kt", "ResultPage.kt")) {
            filesMatching("**/$name") {
                filter { line: String ->
                    val optIn = if (line.startsWith("package ")) "@file:OptIn(com.tencent.kuikly.compose.foundation.layout.ExperimentalLayoutApi::class)\n" else ""
                    val patched = if (name == "ResultPage.kt") {
                        line.replace(
                            "scroll.animateScrollTo(chartTop)",
                            "zhiqiu.app.destiny.oinkcompat.requestChartScrollTo(scroll, chartTop)",
                        )
                    } else line
                    "$optIn$patched"
                }
            }
        }
        // ZhouyiBrowserScreen 的拼音上标：Kuikly SpanStyle 构造 internal、无 BaselineShift/剪贴板，
        // 用 TextStyle.toSpanStyle 等价小号着色，SelectionContainer/剪贴板走 oinkcompat 兼容。
        filesMatching("**/ZhouyiBrowserScreen.kt") {
            filter { line: String ->
                line.replace("import com.tencent.kuikly.compose.foundation.text.selection.SelectionContainer", "import zhiqiu.app.destiny.oinkcompat.SelectionContainer")
                    .replace("import com.tencent.kuikly.compose.ui.platform.LocalClipboardManager", "import zhiqiu.app.destiny.oinkcompat.LocalClipboardManager")
                    .replace("import com.tencent.kuikly.compose.ui.text.style.BaselineShift", "")
                    .replace("baselineShift = BaselineShift.Superscript,", "")
                    .replace("SpanStyle(", "zhiqiu.app.destiny.oinkcompat.pinyinSpanStyle(")
            }
        }
    }
    from(repo.resolve("qimen/qimen-ui/src/commonMain/kotlin")) {
        include("**/QimenBoard.kt", "**/QimenTheme.kt", "**/UiStrings.kt", "**/QimenScreen.kt", "**/BackButton.kt")
        filesMatching("**/BackButton.kt") {
            filter { line: String ->
                if (line.startsWith("import compose.icons")) "" else line.replace("FeatherIcons.ChevronLeft", "null")
            }
        }
        filesMatching("**/QimenScreen.kt") {
            filter { line: String ->
                line.replace("import kotlin.time.Clock", "")
                    .replace("import kotlinx.datetime.toLocalDateTime", "")
                    .replace("Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())", "kotlinx.datetime.nowLocal()")
            }
        }
    }
    from(repo.resolve("qizheng/qizheng-ui/src/commonMain/kotlin")) {
        include("**/QizhengSettingsPage.kt", "**/UiStrings.kt", "**/QizhengWheel.kt", "**/QizhengTheme.kt")
        filesMatching("**/QizhengSettingsPage.kt") { filter { line: String -> if ("SwitchDefaults" in line) "" else line } }
    }
    from(repo.resolve("shared/src/commonMain/kotlin/zhiqiu/app/destiny/ui")) {
        include("AddProfileScreen.kt", "qizheng/QizhengSection.kt", "bazi/BaziGlossary.kt", "qizheng/XiuPalette.kt", "books/BookCatalog.kt", "books/BookshelfScreen.kt", "books/ReaderScreen.kt", "settings/SettingsScreen.kt", "FeatureContent.kt", "DockContent.kt", "components/DestinyCard.kt", "components/DestinyControls.kt", "CaseDetailScreen.kt", "IosBackButton.kt", "components/DestinyUi.kt", "yangzhai/YangZhaiScreen.kt")
        filesMatching("AddProfileScreen.kt") {
            filter { line: String ->
                if (line.startsWith("import compose.icons.") || line.startsWith("import kotlin.time.") ||
                    line.contains("@OptIn(ExperimentalTime") || line.contains("rememberSnapFlingBehavior") ||
                    line.contains(".graphics.vector.ImageVector")) ""
                else line.replace("ImageVector", "Any").replace("package zhiqiu.app.destiny.ui", "@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)\npackage zhiqiu.app.destiny.ui")
                    .replace("Clock.System.now().toEpochMilliseconds()", "platform.posix.time(null) * 1000L")
                    .replace(Regex("FeatherIcons[.]([a-zA-Z]+)"), "\"$1\"")
            }
        }
        filesMatching("qizheng/QizhengSection.kt") {
            filter { line: String ->
                if (line.contains("import zhiqiu.app.destiny.ui.theme.LocalDestinyAppThemes") ||
                    line.contains("import androidx.compose.runtime.saveable.rememberSaveable")) ""
                else line.replace("rememberSaveable(", "remember(")
                    .replace("LocalDestinyAppThemes.current.qizheng", "zhiqiu.qizheng.ui.QizhengThemeConfig.Default")
                    .replace("import androidx.compose.ui.window.Dialog", "import zhiqiu.app.destiny.oinkcompat.DialogOverlay as Dialog")
            }
        }
        filesMatching("**/SettingsScreen.kt") {
            filter { line: String ->
                if (line.startsWith("import top.yukonga.miuix.kmp") ||
                    line.startsWith("import com.tencent.kuikly.compose.ui.window.DialogProperties") ||
                    line.trimStart().startsWith("properties = DialogProperties") ||
                    line.contains("val colors = if (colorMode == DestinyColorMode.Dark)")
                ) ""
                else line
                    .replace("Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {", "DialogOverlay(onDismissRequest = onClose) {")
                    .replace("Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {", "DialogOverlay(onDismissRequest = onDismiss) {")
                    .replace("import com.tencent.kuikly.compose.ui.window.Dialog", "import zhiqiu.app.destiny.oinkcompat.DialogOverlay")
                    .replace("import com.tencent.kuikly.compose.ui.platform.LocalUriHandler", "import zhiqiu.app.destiny.oinkcompat.LocalUriHandler")
                    .replace(Regex("(?<![A-Za-z])Dialog\\("), "DialogOverlay(")
                    .replace("MiuixTheme(colors = colors) {", "Column {")
                    .replace("MiuixCard(modifier = Modifier.fillMaxWidth()) {", "DestinyCard(modifier = Modifier.fillMaxWidth()) {")
                    .replace("MiuixText(text = \"Miuix 原生组件预览\", fontSize = 13.sp)", "Text(text = \"Miuix 原生组件预览\", color = DestinyTheme.ink, fontSize = 13.sp)")
                    .replace("MiuixText(text = \"Miuix Switch\", modifier = Modifier.weight(1f), fontSize = 13.sp)", "Text(text = \"Miuix Switch\", color = DestinyTheme.ink, modifier = Modifier.weight(1f), fontSize = 13.sp)")
                    .replace("MiuixSwitch(checked = checked, onCheckedChange = { checked = it })", "Text(if (checked) \"开启\" else \"关闭\", color = DestinyTheme.accent)")
                    .replace("MiuixButton(onClick = { checked = !checked }) {", "Box(Modifier.fillMaxWidth().clip(DestinyControlCorner).background(DestinyTheme.accent).clickable { checked = !checked }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {")
                    .replace("MiuixText(text = if (checked) \"Miuix Button\" else \"已切换\", fontSize = 13.sp)", "Text(text = if (checked) \"Miuix Button\" else \"已切换\", color = Color.White, fontSize = 13.sp)")
            }
        }
        filesMatching("**/YangZhaiScreen.kt") {
            filter { line: String ->
                if (line.startsWith("import compose.icons") || line.startsWith("import com.tencent.kuikly.compose.ui.window.DialogProperties") || line.contains("properties = DialogProperties")) ""
                else line.replace("import com.tencent.kuikly.compose.ui.graphics.vector.ImageVector", "")
                    .replace("ImageVector", "Any?")
                    .replace(Regex("FeatherIcons\\.[A-Za-z]+"), "null")
                    .replace("import com.tencent.kuikly.compose.ui.window.Dialog", "import zhiqiu.app.destiny.oinkcompat.DialogOverlay")
                    .replace(Regex("(?<![A-Za-z])Dialog\\("), "DialogOverlay(")
                    .replace("theme.danger", "theme.accent")
                    .replace("DestinyTheme.danger", "DestinyTheme.accent")
                    .replace("import zhiqiu.yangzhai.HouseDataLoader", "import zhiqiu.fengshui.HouseDataLoader")
                    .replace("import zhiqiu.yangzhai.HouseData", "import zhiqiu.fengshui.HouseData")
                    .replace("import zhiqiu.yangzhai.interpretationFor", "import zhiqiu.fengshui.interpretationFor")
            }
        }
        for (name in listOf("books/BookshelfScreen.kt", "books/ReaderScreen.kt")) {
            filesMatching("**/$name") {
                filter { line: String ->
                    if (line.startsWith("import compose.icons")) ""
                    else line.replace("FeatherIcons.ArrowLeft", "\"feather_arrow_left\"")
                        .replace("FeatherIcons.List", "\"feather_list\"")
                        .replace("FeatherIcons.Type", "\"feather_type\"")
                }
            }
        }
        for (name in listOf("IosBackButton.kt", "components/DestinyUi.kt")) {
            filesMatching("**/$name") {
                filter { line: String ->
                    if (line.startsWith("import compose.icons")) ""
                    else line.replace("FeatherIcons.ChevronLeft", "null")
                        .replace("import com.tencent.kuikly.compose.ui.graphics.vector.ImageVector", "")
                        .replace("ImageVector", "Any?")
                        .replace("theme.danger", "theme.accent")
                        .replace("DestinyTheme.danger", "DestinyTheme.accent")
                }
            }
        }
    }
    from(repo.resolve("shared/src/commonMain/kotlin/zhiqiu/app/destiny")) {
        include("profile/Profile.kt", "chart/AstrolabeFactory.kt", "qizheng/QizhengFromProfile.kt", "time/TimeIndexLabels.kt")
        filesMatching("profile/Profile.kt") {
            filter { line: String ->
                if (line.startsWith("import androidx.room3.") || line.startsWith("import kotlinx.serialization.") ||
                    line.startsWith("@Entity") || line.startsWith("@Serializable")) ""
                else line.replace("@PrimaryKey ", "")
            }
        }
    }
    from(repo.resolve("shared/src/commonMain/kotlin/zhiqiu/app/destiny/i18n")) { include("AppStrings.kt") }
    from(repo.resolve("third_party/okui/oink/src/commonMain/kotlin/zhiqiu/applewidgets/kmp/oink/theme/OinkColors.kt")) {
        filter { line: String -> if (line.startsWith("import zhiqiu.applewidgets.")) "" else line }
    }
    into(layout.buildDirectory.dir("generated/destinyUi"))
    filteringCharset = "UTF-8"
    filter { line: String ->
        line.replace("androidx.compose.foundation.", "com.tencent.kuikly.compose.foundation.")
            .replace("androidx.compose.animation.", "com.tencent.kuikly.compose.animation.")
            .replace("com.tencent.kuikly.compose.foundation.verticalScroll", "zhiqiu.app.destiny.oinkcompat.verticalScroll")
            .replace("com.tencent.kuikly.compose.foundation.horizontalScroll", "zhiqiu.app.destiny.oinkcompat.horizontalScroll")
            .replace("com.tencent.kuikly.compose.foundation.gestures.transformable", "zhiqiu.app.destiny.oinkcompat.transformable")
            .replace("TextLayoutResult", "CanvasTextLayoutResult")
            .replace("androidx.compose.ui.platform.LocalWindowInfo", "zhiqiu.app.destiny.oinkcompat.LocalWindowInfo")
            .replace("androidx.compose.ui.", "com.tencent.kuikly.compose.ui.")
            .replace("import zhiqiu.app.destiny.oinkcompat.HorizontalDivider", "import com.tencent.kuikly.compose.material3.HorizontalDivider")
            .replace("import zhiqiu.app.destiny.oinkcompat.Text", "import com.tencent.kuikly.compose.material3.Text")
    }
}

// Embed the same UTF-8 texts without passing whole books through a synchronous JS bridge.
val bookSources = layout.buildDirectory.dir("generated/books")
val generateBooks by tasks.registering {
    val books = rootDir.parentFile.resolve("shared/src/commonMain/composeResources/files/books")
    inputs.dir(books)
    outputs.dir(bookSources)
    doLast {
        val output = bookSources.get().file("BookResources.kt").asFile
        output.parentFile.mkdirs()
        output.bufferedWriter().use { writer ->
            writer.appendLine("package zhiqiu.app.destiny.ohos")
            writer.appendLine("internal fun bookText(id: String): String = when (id) {")
            books.listFiles().orEmpty().filter { it.extension == "txt" }.sortedBy { it.name }.forEach { file ->
                require(file.nameWithoutExtension.matches(Regex("[a-z0-9_]+")))
                writer.appendLine("    \"${file.nameWithoutExtension}\" -> buildString {")
                file.readText().chunked(8000).forEach { part ->
                    val escaped = part.replace("\\", "\\\\").replace("\"", "\\\"")
                        .replace("$", "\\$").replace("\n", "\\n").replace("\r", "\\r")
                    writer.appendLine("        append(\"$escaped\")")
                }
                writer.appendLine("    }")
            }
            writer.appendLine("    else -> error(\"Unknown book\")")
            writer.appendLine("}")
        }
    }
}

@OptIn(ExperimentalKotlinGradlePluginApi::class)
kotlin {
    ohosArm64 {
        binaries.sharedLib("shared")
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(chartDates)
            kotlin.srcDir(adaptDestinyUi)
            kotlin.srcDir(generateBooks)
            kotlin.srcDir(unpackTyme)
            kotlin.srcDir(rootDir.parentFile.resolve("third_party/ComposeIztro/iztro-core/src/commonMain/kotlin"))
            kotlin.srcDir(rootDir.parentFile.resolve("qizheng/qizheng-core/src/commonMain/kotlin"))
            kotlin.srcDir(rootDir.parentFile.resolve("bazi/bazi-core/src/commonMain/kotlin/zhiqiu/iztro/bazi"))
            // Solar conversion runs in tyme4oh. The calculations use the same sources as shared.
            for (module in listOf("liuyao", "xiaoliuren", "meihua", "qimen", "yangzhai")) {
                kotlin.srcDir(rootDir.parentFile.resolve("$module/$module-core/src/commonMain/kotlin"))
            }
            kotlin.exclude("**/SolarCasting.kt", "zhiqiu/fengshui/HouseData.kt")
            // 复用主工程纯逻辑 core 的 commonMain 源码（零 UI 依赖，可在 KBA-010 下编译）
            coreDirs.forEach { rel ->
                kotlin.srcDir(rootDir.resolve("$rel/src/commonMain/kotlin"))
            }
            dependencies {
                implementation("com.tencent.kuikly-open:compose:$kuiklyArtifact")
                implementation("com.tencent.kuikly-open:core:$kuiklyArtifact")
                implementation("com.tencent.kuikly-open:core-annotations:$kuiklyArtifact")
            }
        }
    }
}

dependencies {
    add("kspOhosArm64", "com.tencent.kuikly-open:core-ksp:$kuiklyArtifact")
}
