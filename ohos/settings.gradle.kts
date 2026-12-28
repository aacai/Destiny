pluginManagement {
    val kotlinVersion = providers.gradleProperty("kuikly.kotlin").get()
    val agpVersion = providers.gradleProperty("kuikly.agp").get()
    val kspVersion = providers.gradleProperty("kuikly.ksp").get()

    // 插件版本统一由 gradle.properties 版本锁注入，回退只改这一处
    resolutionStrategy {
        eachPlugin {
            when (requested.id.id) {
                "org.jetbrains.kotlin.multiplatform",
                "org.jetbrains.kotlin.android",
                "org.jetbrains.kotlin.plugin.compose",
                "org.jetbrains.kotlin.jvm" -> useVersion(kotlinVersion)
                "com.android.application", "com.android.library" -> useVersion(agpVersion)
                "com.google.devtools.ksp" -> useVersion(kspVersion)
            }
        }
    }

    // 腾讯源放首位：KBA 定制 Kotlin 与 Kuikly 制品仅在此发布，避免被前缀镜像的 404 干扰
    repositories {
        maven("https://mirrors.tencent.com/nexus/repository/maven-tencent/")
        maven("https://mirrors.tencent.com/nexus/repository/gradle-plugins/")
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://mirrors.tencent.com/nexus/repository/maven-tencent/")
        google()
        mavenCentral()
    }
}

rootProject.name = "DestinyOhos"
include(":kuikly-shared")
