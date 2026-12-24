# 一键编译 Kuikly 鸿蒙跨端产物（libshared.so + libshared_api.h）并同步到 ohosApp
# 前置：JDK 17、OHOS_SDK_HOME 指向 DevEco SDK 的 openharmony 目录
# 版本回退只改 ohos/gradle.properties

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

if (-not $env:OHOS_SDK_HOME) {
    Write-Error '请先设置 OHOS_SDK_HOME（DevEco Studio SDK 下的 openharmony 目录）'
    exit 1
}

Write-Host '==> 编译 ohosArm64 产物（见 gradle.properties 版本锁）'
.\gradlew.bat -c settings.gradle.kts :kuikly-shared:linkDebugSharedOhosArm64 --stacktrace

$so = 'kuikly-shared/build/bin/ohosArm64/sharedDebugShared/libshared.so'
$hdr = 'kuikly-shared/build/bin/ohosArm64/sharedDebugShared/libshared_api.h'
$soDst = 'ohosApp/entry/libs/arm64-v8a'
$hdrDst = 'ohosApp/entry/src/main/cpp/thirdparty/biz_entry'

New-Item -ItemType Directory -Force -Path $soDst, $hdrDst | Out-Null
Copy-Item $so $soDst
Copy-Item $hdr $hdrDst
Write-Host '==> 已同步 libshared.so 与 libshared_api.h 到 ohosApp，请用 DevEco Studio 打开 ohosApp 编译运行'
