rootProject.name = "Destiny"

pluginManagement {
    repositories {
        // 国内镜像优先，官方源保留在后兜底（镜像未同步的新版本会自动回源）。
        maven("https://maven.aliyun.com/repository/public")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        // Kuikly 定制 Kotlin（2.4.21-KBA-001）与 Kuikly 制品仅发布在腾讯源
        maven("https://mirrors.tencent.com/nexus/repository/maven-tencent/")
        maven("https://mirrors.tencent.com/nexus/repository/gradle-plugins/")
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        // 同上：镜像在前、官方源在后，保证冷门依赖仍能回源。
        maven("https://maven.aliyun.com/repository/public")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        maven("https://mirrors.tencent.com/nexus/repository/maven-tencent/")
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":desktopApp")
include(":shared")

include(":applewidgets-ui")
project(":applewidgets-ui").projectDir = file("third_party/okui/applewidgets-ui")
include(":oink")
project(":oink").projectDir = file("third_party/okui/oink")
include(":oink-compat")

include(":bazi-core")
project(":bazi-core").projectDir = file("bazi/bazi-core")

include(":bazi-ui")
project(":bazi-ui").projectDir = file("bazi/bazi-ui")

include(":qizheng-core")
project(":qizheng-core").projectDir = file("qizheng/qizheng-core")

include(":qizheng-ui")
project(":qizheng-ui").projectDir = file("qizheng/qizheng-ui")

include(":liuyao-core")
project(":liuyao-core").projectDir = file("liuyao/liuyao-core")

include(":liuyao-ui")
project(":liuyao-ui").projectDir = file("liuyao/liuyao-ui")

include(":xiaoliuren-core")
project(":xiaoliuren-core").projectDir = file("xiaoliuren/xiaoliuren-core")

include(":xiaoliuren-ui")
project(":xiaoliuren-ui").projectDir = file("xiaoliuren/xiaoliuren-ui")

include(":meihua-core")
project(":meihua-core").projectDir = file("meihua/meihua-core")

include(":meihua-ui")
project(":meihua-ui").projectDir = file("meihua/meihua-ui")

include(":qimen-core")
project(":qimen-core").projectDir = file("qimen/qimen-core")

include(":qimen-ui")
project(":qimen-ui").projectDir = file("qimen/qimen-ui")

include(":crypto-core")
project(":crypto-core").projectDir = file("crypto/crypto-core")

include(":yangzhai-core")
project(":yangzhai-core").projectDir = file("yangzhai/yangzhai-core")

include(":iztro-core")
project(":iztro-core").projectDir = file("third_party/ComposeIztro/iztro-core")

include(":iztro-ui")
project(":iztro-ui").projectDir = file("third_party/ComposeIztro/shared")

include(":webApp")
