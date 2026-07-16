param(
    [switch] $PauseOnError
)

$ErrorActionPreference = "Stop"

. (Join-Path $PSScriptRoot "review-env.ps1")

$config = Get-SleepPetReviewConfig
Initialize-SleepPetReviewEnvironment -Config $config

try {
    & (Join-Path $PSScriptRoot "ensure-emulator.ps1") -Config $config

    $packageCheck = Invoke-SleepPetAdb `
        -Config $config `
        -ArgumentList @("-s", $config.Serial, "shell", "pm", "path", $config.Package) `
        -TimeoutSeconds 10
    $packageInstalled = (Test-SleepPetAdbSuccess -Result $packageCheck) -and
        ($packageCheck.Output -match ("(?m)^package:.+{0}" -f [regex]::Escape($config.Package)))

    if (-not $packageInstalled) {
        Write-SleepPetReviewLog -Config $config -Message "$($config.Package) is not installed; building and installing it."
        & (Join-Path $PSScriptRoot "ensure-debug-apk.ps1") -Config $config
    } else {
        Write-SleepPetReviewLog -Config $config -Message "$($config.Package) is already installed; skipping APK rebuild."
    }

    & (Join-Path $PSScriptRoot "open-activity.ps1") `
        -Config $config `
        -Activity $config.MainActivity
    exit 0
} catch {
    Write-SleepPetReviewLog -Config $config -Message "ERROR: $($_.Exception.Message)"
    if ($PauseOnError) {
        Read-Host "Press Enter to close"
    }
    exit 1
}
