# 一键构建鸿蒙 HAP：编译 Kotlin/Native so -> ohpm install -> hvigorw assembleHap
# 前置：JDK 17 与 HarmonyOS SDK（build-ohos.ps1 自动探测）

$ErrorActionPreference = 'Stop'
$ohosRoot = $PSScriptRoot
$appDir = Join-Path $ohosRoot 'ohosApp'

& (Join-Path $ohosRoot 'build-ohos.ps1')
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

function Find-OhosSdk {
    if ($env:OHOS_SDK_HOME -and (Test-Path "$env:OHOS_SDK_HOME\ets")) { return $env:OHOS_SDK_HOME }
    foreach ($c in @(
        'D:\env\commandline-tools-windows-x64-26.0.1.450\command-line-tools\sdk\default\openharmony',
        'D:\soft-tool\DevEco Studio\sdk\default\openharmony'
    )) {
        if (Test-Path "$c\ets") { return $c }
    }
    return $null
}

$sdk = Find-OhosSdk
if (-not $sdk) { Write-Error '未找到 HarmonyOS SDK'; exit 1 }
$env:OHOS_SDK_HOME = $sdk

function Find-HvigorTool($name) {
    foreach ($base in @(
        'D:\env\commandline-tools-windows-x64-26.0.1.450\command-line-tools\bin',
        'D:\soft-tool\DevEco Studio\tools\ohpm\bin',
        "$env:LOCALAPPDATA\Huawei\Sdk\default\openharmony"
    )) {
        $candidate = Join-Path $base $name
        if (Test-Path $candidate) { return $candidate }
    }
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    return $null
}

$ohpm = Find-HvigorTool 'ohpm.bat'
$hvigorw = Find-HvigorTool 'hvigorw.bat'
if (-not $ohpm -or -not $hvigorw) { Write-Error '未找到 ohpm.bat / hvigorw.bat'; exit 1 }

Write-Host "==> ohpm install (root + entry)"
Push-Location $appDir
try {
    & $ohpm install --all
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    Push-Location (Join-Path $appDir 'entry')
    try {
        & $ohpm install
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    } finally { Pop-Location }
    Write-Host '==> hvigorw assembleHap'
    & $hvigorw assembleHap --no-daemon
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
} finally { Pop-Location }

Write-Host '==> 公共测试签名 + 验签'
& (Join-Path $ohosRoot 'sign-hap.ps1')
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$hap = Get-ChildItem (Join-Path $appDir 'entry/build/default/outputs/default') -Filter 'entry-default-signed.hap' -ErrorAction SilentlyContinue |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
if ($hap) { Write-Host "==> 签名 HAP: $($hap.FullName) ($([math]::Round($hap.Length / 1MB, 2)) MB)" }
else { Write-Warning '未找到签名 HAP 输出' }
