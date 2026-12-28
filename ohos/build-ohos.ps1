# 一键编译 Kuikly 鸿蒙跨端产物（libshared.so + libshared_api.h）并同步到 ohosApp
# 自动探测 JDK 17 与 OHOS_SDK_HOME；版本回退只改 ohos/gradle.properties

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

function Find-Jdk17 {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
        $ver = & "$env:JAVA_HOME\bin\java.exe" -version 2>&1 | Out-String
        if ($ver -match 'version "17\.') { return $env:JAVA_HOME }
    }
    $candidates = @(
        'C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot',
        'C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot',
        'C:\Program Files\Java\jdk-17'
    )
    foreach ($c in $candidates) {
        if (Test-Path "$c\bin\java.exe") { return $c }
    }
    $found = Get-ChildItem 'C:\Program Files\Java','C:\Program Files\Microsoft','C:\Program Files\Eclipse Adoptium' -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match 'jdk-17' } | Select-Object -First 1
    if ($found -and (Test-Path "$($found.FullName)\bin\java.exe")) { return $found.FullName }
    return $null
}

function Find-OhosSdk {
    if ($env:OHOS_SDK_HOME -and (Test-Path "$env:OHOS_SDK_HOME\ets")) { return $env:OHOS_SDK_HOME }
    $candidates = @(
        'D:\env\commandline-tools-windows-x64-26.0.1.450\command-line-tools\sdk\default\openharmony',
        'D:\soft-tool\DevEco Studio\sdk\default\openharmony',
        "$env:LOCALAPPDATA\Huawei\Sdk\default\openharmony"
    )
    foreach ($c in $candidates) {
        if (Test-Path "$c\ets") { return $c }
    }
    return $null
}

$jdk = Find-Jdk17
if (-not $jdk) { Write-Error '未找到 JDK 17，请设置 JAVA_HOME 指向 JDK 17'; exit 1 }
$sdk = Find-OhosSdk
if (-not $sdk) { Write-Error '未找到 HarmonyOS SDK，请设置 OHOS_SDK_HOME 指向 openharmony 目录'; exit 1 }

$env:JAVA_HOME = $jdk
$env:OHOS_SDK_HOME = $sdk
$env:PATH = "$jdk\bin;$env:PATH"

Write-Host "==> JAVA_HOME=$jdk"
Write-Host "==> OHOS_SDK_HOME=$sdk"
Write-Host '==> 编译 ohosArm64 产物（见 gradle.properties 版本锁）'
.\gradlew.bat -c settings.gradle.kts :kuikly-shared:linkDebugSharedOhosArm64 --no-daemon --console=plain
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$so = 'kuikly-shared/build/bin/ohosArm64/sharedDebugShared/libshared.so'
$hdr = 'kuikly-shared/build/bin/ohosArm64/sharedDebugShared/libshared_api.h'
$soDst = 'ohosApp/entry/libs/arm64-v8a'
$hdrDst = 'ohosApp/entry/src/main/cpp/thirdparty/biz_entry'

New-Item -ItemType Directory -Force -Path $soDst, $hdrDst | Out-Null
Copy-Item $so $soDst
Copy-Item $hdr $hdrDst
Write-Host '==> 已同步 libshared.so 与 libshared_api.h 到 ohosApp'
