param(
    [string]$InputApk = "app\build\outputs\apk\debug\app-debug.apk",
    [string]$OutputApk = "app\build\outputs\apk\debug\app-debug-hardened.apk",
    [string]$Keystore = "$env:USERPROFILE\.android\debug.keystore",
    [string]$KeyAlias = "androiddebugkey",
    [string]$KeyPass = "android"
)

$ErrorActionPreference = "Stop"

$btRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk\build-tools"
$btDir = Get-ChildItem -Path $btRoot -Directory | Sort-Object Name -Descending | Select-Object -First 1
if (-not $btDir) {
    throw "Android SDK build-tools bulunamadı: $btRoot"
}

$zipalign = Join-Path $btDir.FullName "zipalign.exe"
$apksigner = Join-Path $btDir.FullName "apksigner.bat"

$workDir = Split-Path -Parent $OutputApk
New-Item -ItemType Directory -Force -Path $workDir | Out-Null

$cleanUnsigned = Join-Path $workDir "app-clean-unsigned.apk"
$shieldedApk = Join-Path $workDir "app-clean-unsigned.shielded.apk"
$alignedApk = Join-Path $workDir "app-clean-aligned.apk"

python "$PSScriptRoot\repack_unsigned_apk.py" $InputApk $cleanUnsigned
npx -y bla-agents@latest defend $cleanUnsigned --intensity bankrupt -o $shieldedApk --json | Out-Null
& $zipalign -P 16 -f 4 $shieldedApk $alignedApk
& $apksigner sign --ks $Keystore --ks-pass "pass:$KeyPass" --key-pass "pass:$KeyPass" --ks-key-alias $KeyAlias --out $OutputApk $alignedApk
& $apksigner verify --verbose $OutputApk

Write-Output "BLA sertleştirilmiş APK hazır: $OutputApk"
