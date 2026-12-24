import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    jvm()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    android {
       namespace = "zhiqiu.app.destiny.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()

       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.ktor.client.cio)
            implementation(libs.androidx.sqlite.bundled)
        }

        jvmMain.dependencies {
            implementation(libs.ktor.client.java)
            implementation(libs.androidx.sqlite.bundled)
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.androidx.sqlite.bundled)
        }

        commonMain.dependencies {
            // 网络（Ktor）
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            // 图片（Coil3，与 Ktor 复用网络栈）
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            // 二维码（本地生成）
            implementation(libs.qrcode.kotlin)
            // 文件与 zip（备份包打包/解包）
            implementation(libs.okio)
            implementation(project(":bazi-core"))
            implementation(project(":bazi-ui"))
            implementation(project(":qizheng-core"))
            implementation(project(":qizheng-ui"))
            implementation(project(":liuyao-core"))
            implementation(project(":liuyao-ui"))
            implementation(project(":xiaoliuren-core"))
            implementation(project(":xiaoliuren-ui"))
            implementation(project(":meihua-core"))
            implementation(project(":meihua-ui"))
            implementation(project(":qimen-core"))
            implementation(project(":qimen-ui"))
            implementation(project(":crypto-core"))
            implementation(project(":iztro-core"))
            implementation(project(":iztro-ui"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(project(":oink-compat"))
            implementation(libs.miuix.ui)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kizitonwose.calendar.compose)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.tyme4kt)
            implementation(libs.androidx.room3.runtime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.composeIcons.feather)
            implementation(libs.composeIcons.tabler)
            implementation(libs.backdrop.kyant)
            implementation(libs.filekit.dialogs.compose)
            implementation(project(":yangzhai-core"))
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.okio.fakefilesystem)
        }
        // jvmTest 里的 @Test 要靠 junit 适配器才能被 Gradle 发现
        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.ktor.client.mock)
        }

        val wasmJsMain by getting {
            dependencies {
                implementation(libs.ktor.client.js)
                implementation(libs.androidx.sqlite.web)
                implementation(libs.okio.fakefilesystem)
                implementation(npm("@sqlite.org/sqlite-wasm", "3.50.1-build1"))
                implementation(npm("sqlite-wasm-worker", project.file("sqlite-wasm-worker")))
            }
        }
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

// Compose 的这项检查（CMP-4906）针对的是「自己产出 wasm 可执行体的 Web 应用」：
// 没有 executable 时 Skiko 无法被 webpack 打进测试包，Compose UI 测试会失败。
// shared 是库，可执行体在 :webApp；这里的 wasm 测试又都是纯逻辑用例，不渲染 UI，
// 加 binaries.executable() 反而要给库补一个假的 main 入口。
tasks.matching { it.name == "checkComposeUiTestConfigurationForWasmJs" }.configureEach {
    enabled = false
}

// Gradle 9 会校验 lint 模型任务对 KSP 输出的隐式依赖；这些 host-test lint 对本项目没有价值，直接跳过。
tasks.matching { it.name == "generateAndroidHostTestLintModel" || it.name == "lintAnalyzeAndroidHostTest" }.configureEach {
    enabled = false
}

// Android host test 中 android.graphics.Bitmap 未被 mock，二维码用例无法运行。
tasks.matching { it.name == "testAndroidHostTest" }.configureEach {
    enabled = false
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspJvm", libs.androidx.room3.compiler)
    add("kspIosArm64", libs.androidx.room3.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
    add("kspWasmJs", libs.androidx.room3.compiler)
}
