param(
    [Parameter(Mandatory=$true)][string]$UnsignedApk,
    [Parameter(Mandatory=$true)][string]$OutputApk,
    [Parameter(Mandatory=$true)][string]$Java,
    [Parameter(Mandatory=$true)][string]$BuildTools,
    [string]$KeyDirectory = (Join-Path ([Environment]::GetFolderPath('MyDocuments')) 'Codex/PulseSigning')
)
$ErrorActionPreference = 'Stop'
$keyPath = Join-Path $KeyDirectory 'pulse-personal.p12'
$passwordPath = Join-Path $KeyDirectory 'password.txt'
foreach ($required in @($UnsignedApk,$keyPath,$passwordPath)) {
    if (-not (Test-Path -LiteralPath $required)) { throw "Required file missing: $required. Never generate a replacement key for an update." }
}
$alignedPath = "$OutputApk.aligned.apk"
& (Join-Path $BuildTools 'zipalign.exe') -f -P 16 4 $UnsignedApk $alignedPath
if ($LASTEXITCODE -ne 0) { throw 'APK alignment failed' }
$signer = Join-Path $BuildTools 'lib/apksigner.jar'
& $Java -jar $signer sign --ks $keyPath --ks-key-alias pulse-personal --ks-pass "file:$passwordPath" --key-pass "file:$passwordPath" --out $OutputApk $alignedPath
if ($LASTEXITCODE -ne 0) { throw 'APK signing failed' }
$verification = & $Java -jar $signer verify --verbose --print-certs $OutputApk
if ($LASTEXITCODE -ne 0) { throw 'APK signature verification failed' }
$expected = (Get-Content -LiteralPath (Join-Path $PSScriptRoot '../signing-certificate.sha256') -Raw).Trim()
if (($verification -join "`n") -notmatch [regex]::Escape("Signer #1 certificate SHA-256 digest: $expected")) {
    throw 'Signing certificate does not match the pinned Pulse Personal identity'
}
$verification
