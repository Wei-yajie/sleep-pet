param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $GradleArguments
)

$ErrorActionPreference = "Stop"

. (Join-Path $PSScriptRoot "tools\android-toolchain.ps1")

$toolchain = Get-SleepPetAndroidToolchain -ProjectDir $PSScriptRoot
Initialize-SleepPetAndroidEnvironment -Toolchain $toolchain

& (Join-Path $PSScriptRoot "gradlew.bat") @GradleArguments
if ($LASTEXITCODE -ne 0) {
    throw "Gradle failed with exit code $LASTEXITCODE."
}
