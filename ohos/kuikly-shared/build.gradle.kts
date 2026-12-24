import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    kotlin("multiplatform")
    id("com.google.devtools.ksp")
}

val kuiklyArtifact = providers.gradleProperty("kuikly.artifact").get()
val coreDirs = providers.gradleProperty("destiny.coreDirs").get().split(",")
val tyme4kt = providers.gradleProperty("tyme4kt").get()
val datetime = providers.gradleProperty("kotlinx-datetime").get()

@OptIn(ExperimentalKotlinGradlePluginApi::class)
kotlin {
    ohosArm64 {
        binaries.sharedLib("shared")
    }

    sourceSets {
        commonMain {
            // 复用主工程纯逻辑 core 的 commonMain 源码（零 UI 依赖，可在 KBA-010 下编译）
            coreDirs.forEach { rel ->
                kotlin.srcDir(rootDir.resolve("$rel/src/commonMain/kotlin"))
            }
            dependencies {
                implementation("com.tencent.kuikly-open:core:$kuiklyArtifact")
                implementation("com.tencent.kuikly-open:core-annotations:$kuiklyArtifact")
                implementation("cn.6tail:tyme4kt:$tyme4kt")
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:$datetime")
            }
        }
    }
}

dependencies {
    add("kspOhosArm64", "com.tencent.kuikly-open:core-ksp:$kuiklyArtifact")
}
