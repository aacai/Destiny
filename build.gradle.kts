plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.androidx.room3) apply false
    alias(libs.plugins.kotlinSerialization) apply false
}

// 版本号唯一来源：Android versionName/versionCode、桌面包版本、CI 产物改名都从这里派生。
extra["appVersion"] = "1.0.0"

subprojects {
    // AGP 当前版本与 Gradle 9 的 lint 工作项不兼容（Unexpected lint invalid arguments），
    // 全量构建时跳过 lint 分析，代码编译与打包不受影响。
    tasks.matching { it.name.startsWith("lint") }.configureEach {
        enabled = false
    }

    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (
                requested.group == "org.jetbrains.compose.annotation-internal" ||
                requested.group == "org.jetbrains.compose.collection-internal"
            ) {
                // 1.12.0 稳定版尚未发布这两个内部坐标，对齐到同代 alpha
                useVersion("1.12.0-alpha02")
                because("Compose ${libs.versions.composeMultiplatform.get()} internals published as alpha02")
            } else if (
                requested.group.startsWith("org.jetbrains.compose") &&
                !requested.name.startsWith("material3-window-size-class")
            ) {
                // material3-window-size-class 系列无 1.12.0 稳定版（miuix 声明 1.12.0-alpha03），含平台变体，不参与对齐
                useVersion(libs.versions.composeMultiplatform.get())
                because("Align Compose Multiplatform artifacts with plugin ${libs.versions.composeMultiplatform.get()}")
            }
        }
    }
}
