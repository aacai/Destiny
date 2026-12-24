# 鸿蒙端适配方案（Kuikly）

> 结论先说：采用 **Kuikly + 独立鸿蒙编译链** 适配鸿蒙，主工程现有 Android / iOS / Desktop / Web 四端保持不动。
> 跨端业务逻辑（纯 Kotlin 的 `*-core` 模块）通过 `srcDir` 直接复用到鸿蒙模块，UI 层用 Kuikly DSL 重写，
> 所有版本集中在 `ohos/gradle.properties` 一份版本锁里，改这一处即可整体回退到任意特定版本。
>
> 当前落地的是 Kuikly 在 Maven 上**最新可用的鸿蒙制品链** `2.34.0-2.0.21-ohos`（Kotlin `2.0.21-KBA-010`）。
> 全部构建配置已就位；**编译验证需在具备 JDK 17 + DevEco HarmonyOS SDK 的环境执行，本机未做实跑**（见第 7 节）。

## 1. 为什么选 Kuikly，以及为什么是独立编译链

主工程是 Compose Multiplatform（Kotlin `2.4.10` / CMP `1.12.0` / AGP `9.1.1` / Gradle `9.8.2`），
有 547 个 `.kt` 文件、268+ 个 `@Composable`，且深度依赖 `com.android.kotlin.multiplatform.library`（AGP 9 插件）。
三个硬约束决定了适配方式：

| 约束 | 事实 | 结论 |
|---|---|---|
| 鸿蒙 K/N 编译 | 官方 Kotlin 不支持 `ohosArm64` LLVM，必须用腾讯定制版 `*-KBA-*` | Kotlin 工具链要单独配 |
| Compose 无法直接跑 | Kuikly 用自己的渲染器与 DSL（`com.tencent.kuikly.core.*`），不认 `org.jetbrains.compose` 的 `@Composable` | 鸿蒙端 UI 需另写，不能直接复用 268 个 Composable |
| AGP 版本冲突 | Kuikly 鸿蒙链用 AGP `8.5.0`，而主工程 20+ 模块依赖 AGP 9 才有的 `com.android.kotlin.multiplatform.library` | 主工程不能降 AGP，鸿蒙必须独立编译链 |

因此按 Kuikly 官方推荐的「ohos 单独配置编译链」方式，新增 `ohos/` 作为独立 Gradle 构建
（独立的 `settings.gradle.kts`、`gradle.properties`、Gradle 8.7 wrapper），通过 `-c` 或直接在 `ohos/` 目录下构建，
与主工程四端完全隔离、零破坏。

## 2. 目录结构

```
ohos/
├── gradle.properties                       # 版本锁（唯一改版本的地方）
├── settings.gradle.kts                     # 腾讯源首位 + KSP 走 Plugin Portal
├── build.gradle.kts                        # 插件声明（版本由版本锁注入）
├── gradle/wrapper/                         # Gradle 8.7
├── build-ohos.ps1                          # 一键编译并同步产物到 ohosApp
├── kuikly-shared/                          # KMP 业务模块（产出 libshared.so）
│   ├── build.gradle.kts                    # ohosArm64 target + Kuikly 制品 + KSP + 复用 core 源码
│   └── src/commonMain/kotlin/zhiqiu/app/destiny/ohos/
│       └── DestinyHomePager.kt             # @Page("destiny_home") 首页
└── ohosApp/                                # DevEco 宿主工程
    ├── oh-package.json5 / build-profile.json5 / hvigorfile.ts / hvigor/
    └── entry/
        ├── oh-package.json5                # @kuikly-open/render: 2.34.0
        ├── src/main/module.json5
        ├── src/main/cpp/                   # NAPI：CMakeLists.txt / napi_init.cpp / index.d.ts
        └── src/main/ets/
            ├── entryability/EntryAbility.ets
            └── kuikly/
                ├── MyNativeManager.ets     # loadNative() -> Napi.initKuikly()
                ├── KuiklyViewDelegate.ets
                ├── adapters/               # 日志 / 路由适配器
                └── pages/Index.ets         # Kuikly({ pageName: 'destiny_home' }) 承载容器
```

## 3. 版本锁与回退

所有版本集中在 `ohos/gradle.properties`：

```properties
kuikly.kotlin=2.0.21-KBA-010       # 定制 K/N 工具链，与制品后缀一致
kuikly.agp=8.5.0
kuikly.ksp=2.0.21-1.0.27
kuikly.gradle=8.7
kuikly.artifact=2.34.0-2.0.21-ohos # core / core-annotations / core-ksp 同版本
kuikly.render=2.34.0               # @kuikly-open/render（与 kuikly.artifact 的 Kuikly 版本号一致）
```

`settings.gradle.kts` 的 `pluginManagement.resolutionStrategy.eachPlugin` 把这些版本注入到对应插件，
`kuikly-shared/build.gradle.kts` 用 `providers.gradleProperty("kuikly.artifact")` 读取制品版本。

**回退到任意特定版本**：只改 `ohos/gradle.properties`。例如回退到更早的 Kuikly 版本，
把 `kuikly.artifact` / `kuikly.render` 改成同代版本（Kuikly 版本号必须三端一致），
`kuikly.kotlin` 改成该制品对应的 `KBA` 工具链版本即可。
可选版本清单见腾讯 Maven 元数据：
`https://mirrors.tencent.com/nexus/repository/maven-tencent/com/tencent/kuikly-open/core/maven-metadata.xml`。

**版本号规则**（官方约定，必须一致，否则编译错误或行为不匹配）：
- KMP 制品（`core` / `core-annotations` / `core-ksp` / `compose`）：`Kuikly版本号-Kotlin版本号`，如 `2.34.0-2.0.21-ohos`
- 鸿蒙渲染层 ohpm 包 `@kuikly-open/render`：仅 `Kuikly版本号`，如 `2.34.0`

## 4. 关于「最新鸿蒙版本」的取舍（重要）

调研过 Kuikly 官方仓库 `main`，存在两套鸿蒙链，选 Maven 制品链的原因记录在此：

| 链 | Kotlin | 制品形态 | 采不采用 |
|---|---|---|---|
| **Maven 制品链**（当前采用） | `2.0.21-KBA-010` | `2.34.0-2.0.21-ohos` 全套已发布到腾讯 Maven | 采用：坐标齐全、无需源码集成、官方模板默认 |
| 源码链（最新 demo） | `2.4.21-KBA-001` | Kuikly **未发布 Maven 制品**，需克隆 KuiklyUI 源码一起编译，且会拉起 `org.jetbrains.kotlin.plugin.compose:2.4.21-KBA-001` | 暂不采用：需源码集成 + compose 插件解析，在国内镜像环境下解析易失败 |

结论：Maven 上**最新可用的鸿蒙制品**就是 `2.34.0-2.0.21-ohos`。
若后续要跟到 `2.4.21-KBA-001` 源码链，需克隆 KuiklyUI 到 `third_party/KuiklyUI` 并改用源码集成，
且要解决 KBA compose 插件的镜像解析问题，这是独立的升级任务。

另外：主工程 `settings.gradle.kts` 增加了 `maven-tencent` / `gradle-plugins` 两个源（仅为后续兜底），
主工程的 `kotlin` 仍保持标准 `2.4.10`、KSP `2.3.11`——**KBA 定制版绝不进主工程**，
否则 `org.jetbrains.kotlin.plugin.compose` 等插件会用 KBA 版本去解析导致四端构建失败。

## 5. 纯逻辑复用机制

`ohos/kuikly-shared/build.gradle.kts` 通过 `kotlin.srcDir` 直接挂主工程 core 模块的 `commonMain` 源码，
不复制、不依赖主工程 Gradle 配置：

```kotlin
val coreDirs = providers.gradleProperty("destiny.coreDirs").get().split(",")
// 默认：bazi/bazi-core,crypto/crypto-core
coreDirs.forEach { rel ->
    kotlin.srcDir(rootDir.resolve("$rel/src/commonMain/kotlin"))
}
```

因此只有**纯 Kotlin、零平台 API** 的 `*-core` 模块能直接复用。`DestinyHomePager.kt` 调用了
`crypto-core` 的 `sha256` 作为链路打通验证。要接入更多纯逻辑模块，在 `gradle.properties` 的
`destiny.coreDirs` 追加路径，并补上该模块所需的 `commonMain` 依赖（如 `bazi-core` 需 `tyme4kt`、`kotlinx-datetime`）。

带 Compose UI 的 `*-ui` 模块、以及依赖 Room / Coil / Ktor 等无 `ohosArm64` 产物的库，
都不能直接挂进来，需要单独做 ohosArm64 适配或替换为 Kuikly 对应实现。

## 6. 构建与运行

前置环境：JDK 17、DevEco Studio（HarmonyOS SDK，设 `OHOS_SDK_HOME` 指向
`<DevEco>\sdk\default\openharmony`）、Windows/Linux（KBA-010 支持 Windows 编译）。

```powershell
cd ohos
$env:OHOS_SDK_HOME = "<DevEco>\sdk\default\openharmony"
.\gradlew.bat --refresh-dependencies :kuikly-shared:linkDebugSharedOhosArm64
# 或一键编译并同步产物：
.\build-ohos.ps1
```

编译产物：`ohos/kuikly-shared/build/bin/ohosArm64/sharedDebugShared/libshared.so` 与 `libshared_api.h`，
由 `build-ohos.ps1` 拷贝到 `ohosApp/entry/libs/arm64-v8a/` 和
`ohosApp/entry/src/main/cpp/thirdparty/biz_entry/`。

然后用 DevEco Studio 打开 `ohosApp/`，`ohpm install` 后编译运行：
- `entry/oh-package.json5` 依赖 `@kuikly-open/render: 2.34.0`
- `CMakeLists.txt` 链接 `kuikly_shared`（业务 so）与 `kuikly_render`（渲染层）
- `napi_init.cpp` 的 `InitKuikly` 调用 `libshared_symbols()->kotlin.root.initKuikly()`，由 `MyNativeManager.loadNative()` 触发
- `EntryAbility.onCreate` 注册日志/路由适配器，`pages/Index.ets` 用 `Kuikly({ pageName: 'destiny_home' })` 承载首页

`--refresh-dependencies` 用于清掉国内镜像对 KBA 版本可能缓存的负面解析结果。

## 7. 当前状态与待验证项

已落地：完整配置骨架、版本锁、纯逻辑复用、Kuikly 首页、DevEco 宿主工程、构建脚本。
关键制品坐标已逐个在腾讯 Maven / Gradle Plugin Portal 核实存在（见第 3、4 节）。

**尚未验证**（本机无 JDK / OHOS SDK / 无法运行 Gradle）：
- `linkDebugSharedOhosArm64` 的完整编译，尤其 KSP `core-ksp` 生成 `KuiklyCoreEntry` 是否顺利
- `crypto-core` / 后续 core 模块在 `ohosArm64` K/N 下的编译兼容性
- DevEco 侧 `ohpm install`、NAPI 链接与真机渲染

待鸿蒙 UI 真正铺开时，还需要补：日志/路由适配器的完整实现、图片/字体等按需适配器、页面路由，
以及把现有 `*-ui` 的 Composable 逐步用 Kuikly DSL 重写。
