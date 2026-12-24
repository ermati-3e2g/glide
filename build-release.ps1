param([switch]$InitializeKey)
$ErrorActionPreference = 'Stop'
if (!$env:JAVA_HOME) { $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr' }
if (!$env:ANDROID_HOME) { $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk" }
$keys = Join-Path $env:USERPROFILE '.android\GlideRelease'
$store = Join-Path $keys 'glide.p12'
$protected = Join-Path $keys 'password.dpapi'
$signer = Join-Path $env:ANDROID_HOME 'build-tools\36.0.0\apksigner.bat'
$output = Join-Path $PSScriptRoot 'app\build\outputs\apk\release'
$apk = Join-Path $output 'Glide-release.apk'
Push-Location $PSScriptRoot
try {
    & .\gradlew.bat --offline :app:assembleRelease :app:lintRelease --console=plain
    if ($LASTEXITCODE) { throw 'Release build failed' }
    if ($InitializeKey) {
        if (Test-Path -LiteralPath $keys) { throw 'Signing folder exists. Refusing to replace the key.' }
        New-Item -ItemType Directory -Path $keys | Out-Null
        $bytes = [byte[]]::new(32)
        [Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
        $secret = ConvertTo-SecureString ([Convert]::ToBase64String($bytes)) -AsPlainText -Force
        ConvertFrom-SecureString $secret | Set-Content -LiteralPath $protected
        $env:GLIDE_STORE_PASSWORD = [Net.NetworkCredential]::new('', $secret).Password
        & "$env:JAVA_HOME\bin\keytool.exe" -genkeypair -alias glide -keystore $store -storetype PKCS12 -storepass:env GLIDE_STORE_PASSWORD -keyalg RSA -keysize 3072 -validity 12000 -dname 'CN=Glide Android Release'
        if ($LASTEXITCODE) { throw 'Key creation failed' }
    }
    if (!(Test-Path $store) -or !(Test-Path $protected)) { throw 'Missing release signing files' }
    $secret = Get-Content -LiteralPath $protected | ConvertTo-SecureString
    $env:GLIDE_STORE_PASSWORD = [Net.NetworkCredential]::new('', $secret).Password
    & $signer sign --ks $store --ks-key-alias glide --ks-pass env:GLIDE_STORE_PASSWORD --out $apk "$output\app-release-unsigned.apk"
    if ($LASTEXITCODE) { throw 'Signing failed' }
    & $signer verify --verbose --print-certs $apk
    if ($LASTEXITCODE) { throw 'Signature verification failed' }
    Write-Output $apk
} finally {
    $env:GLIDE_STORE_PASSWORD = $null
    Pop-Location
}
