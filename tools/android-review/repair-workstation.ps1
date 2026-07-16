$ErrorActionPreference = "Stop"

. (Join-Path $PSScriptRoot "review-env.ps1")

$config = Get-SleepPetReviewConfig
Initialize-SleepPetReviewEnvironment -Config $config

[Environment]::SetEnvironmentVariable("JAVA_HOME", $config.JavaHome, "User")
[Environment]::SetEnvironmentVariable("ANDROID_HOME", $config.AndroidSdkRoot, "User")
[Environment]::SetEnvironmentVariable("ANDROID_SDK_ROOT", $config.AndroidSdkRoot, "User")

& (Join-Path $PSScriptRoot "ensure-review-avd.ps1") -Config $config

& (Join-Path $PSScriptRoot "install-component-gallery-shortcut.ps1") -OpenMainApp
if ($LASTEXITCODE -ne 0) {
    throw "Desktop shortcut repair failed."
}

Push-Location $config.ProjectDir
try {
    & .\gradlew.ps1 --version
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle environment verification failed with exit code $LASTEXITCODE."
    }
} finally {
    Pop-Location
}

Write-Output "Sleep Pet workstation configuration is healthy."
Write-Output "JAVA_HOME=$($config.JavaHome)"
Write-Output "ANDROID_SDK_ROOT=$($config.AndroidSdkRoot)"
Write-Output "ANDROID_AVD_HOME=$($config.AndroidAvdHome)"
Write-Output "ANDROID_USER_HOME=$($config.AndroidUserHome)"
Write-Output "AVD=$($config.AvdName) PORT=$($config.EmulatorPort) SERIAL=$($config.Serial)"
