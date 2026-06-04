$ErrorActionPreference = "Stop"

$root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$jdk = "C:\tmp\jdk-17\jdk-17.0.19+10"
$sdk = Join-Path $root ".android-sdk"

if (!(Test-Path (Join-Path $jdk "bin\java.exe"))) {
    throw "JDK 17 not found at $jdk"
}

if (!(Test-Path (Join-Path $sdk "platforms\android-35"))) {
    throw "Android SDK 35 not found at $sdk"
}

$env:JAVA_HOME = $jdk
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk
$env:GRADLE_USER_HOME = Join-Path $env:USERPROFILE ".gradle"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"

& (Join-Path $root "gradlew.bat") assembleDebug --offline
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
