$ErrorActionPreference = "Stop"

. (Join-Path $PSScriptRoot "review-env.ps1")

$config = Get-SleepPetReviewConfig
Initialize-SleepPetReviewEnvironment -Config $config
& (Join-Path $PSScriptRoot "ensure-review-avd.ps1") -Config $config
& (Join-Path $PSScriptRoot "ensure-emulator.ps1") -Config $config

Write-Output "Sleep Pet emulator is ready: $($config.AvdName), $($config.Serial)."
