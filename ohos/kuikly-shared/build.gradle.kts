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
        }
    }
    from(repo.resolve("bazi/bazi-ui/src/commonMain/kotlin")) { include("**/*.kt") }
    from(repo.resolve("liuyao/liuyao-ui/src/commonMain/kotlin")) { include("**/PanBoard.kt") }
    from(repo.resolve("qimen/qimen-ui/src/commonMain/kotlin")) {
        include("**/QimenBoard.kt", "**/QimenTheme.kt", "**/UiStrings.kt")
    }
    from(repo.resolve("qizheng/qizheng-ui/src/commonMain/kotlin")) {
        include("**/QizhengWheel.kt", "**/QizhengTheme.kt")
    }
    from(repo.resolve("shared/src/commonMain/kotlin/zhiqiu/app/destiny/ui")) {
        include("books/BookCatalog.kt", "FeatureContent.kt", "DockContent.kt", "components/DestinyCard.kt", "components/DestinyControls.kt")
    }
    from(repo.resolve("third_party/okui/oink/src/commonMain/kotlin/zhiqiu/applewidgets/kmp/oink/theme/OinkColors.kt")) {
        filter { line: String -> if (line.startsWith("import zhiqiu.applewidgets.")) "" else line }
    }
    into(layout.buildDirectory.dir("generated/destinyUi"))
    filteringCharset = "UTF-8"
    filter { line: String ->
        line.replace("androidx.compose.foundation.", "com.tencent.kuikly.compose.foundation.")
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
            kotlin.exclude("**/SolarCasting.kt",
                "zhiqiu/fengshui/HouseData*.kt")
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
