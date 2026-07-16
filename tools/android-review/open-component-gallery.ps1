param(
    [switch] $PauseOnError,
    [switch] $OpenMainApp
)

$ErrorActionPreference = "Stop"

$toolsDir = Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path $toolsDir "review-env.ps1")

$config = Get-SleepPetReviewConfig
Initialize-SleepPetReviewEnvironment -Config $config
$targetActivity = if ($OpenMainApp) { $config.MainActivity } else { $config.ComponentGalleryActivity }
$targetLabel = if ($OpenMainApp) { "Sleep Pet app" } else { "Component gallery" }
$launchMutex = [System.Threading.Mutex]::new($false, "Local\SleepPetReviewLauncher-$targetLabel")
$hasLaunchMutex = $false

function Invoke-ReviewDeviceCommand {
    param(
        [Parameter(Mandatory = $true)]
        [string[]] $ArgumentList,
        [string] $Description,
        [int] $TimeoutSeconds = 10
    )

    $result = Invoke-SleepPetAdb `
        -Config $config `
        -ArgumentList $ArgumentList `
        -TimeoutSeconds $TimeoutSeconds
    if (Test-SleepPetAdbSuccess -Result $result) {
        return
    }

    $failure = Get-SleepPetAdbFailureSummary -Result $result
    Write-SleepPetReviewLog -Config $config -Message "$Description failed; rechecking emulator. $failure"
    & (Join-Path $toolsDir "ensure-emulator.ps1") -Config $config

    $retry = Invoke-SleepPetAdb `
        -Config $config `
        -ArgumentList $ArgumentList `
        -TimeoutSeconds $TimeoutSeconds
    if (-not (Test-SleepPetAdbSuccess -Result $retry)) {
        throw "$Description failed after emulator recovery: $(Get-SleepPetAdbFailureSummary -Result $retry)"
    }
}

try {
    try {
        $hasLaunchMutex = $launchMutex.WaitOne(0)
    } catch [System.Threading.AbandonedMutexException] {
        $hasLaunchMutex = $true
    }

    if (-not $hasLaunchMutex) {
        Write-Host "$targetLabel is already starting."
        exit 0
    }

    Set-Content -LiteralPath $config.Log -Value ("[{0}] {1} launch requested." -f (Get-Date -Format "yyyy-MM-dd HH:mm:ss"), $targetLabel)

    try {
        & (Join-Path $toolsDir "ensure-emulator.ps1") -Config $config
        & (Join-Path $toolsDir "center-emulator-window.ps1") -TitlePattern "Android Emulator - $($config.AvdName)*" |
            ForEach-Object { Add-Content -LiteralPath $config.Log -Value $_ }

        Invoke-ReviewDeviceCommand `
            -ArgumentList @("-s", $config.Serial, "shell", "input", "keyevent", "KEYCODE_WAKEUP") `
            -Description "Waking emulator"
        Invoke-ReviewDeviceCommand `
            -ArgumentList @("-s", $config.Serial, "shell", "wm", "dismiss-keyguard") `
            -Description "Dismissing emulator keyguard"

        & (Join-Path $toolsDir "ensure-debug-apk.ps1") -Config $config
        & (Join-Path $toolsDir "open-activity.ps1") -Config $config -Activity $targetActivity
        & (Join-Path $toolsDir "center-emulator-window.ps1") -TitlePattern "Android Emulator - $($config.AvdName)*" |
            ForEach-Object { Add-Content -LiteralPath $config.Log -Value $_ }

        Write-SleepPetReviewLog -Config $config -Message "$targetLabel opened."
        Start-Sleep -Seconds 1
        exit 0
    } catch {
        Write-SleepPetReviewLog -Config $config -Message "ERROR: $($_.Exception.Message)"
        Write-Host ""
        Write-Host "Log: $($config.Log)"
        if ($PauseOnError) {
            Read-Host "Press Enter to close"
        }
        exit 1
    }
} finally {
    if ($hasLaunchMutex) {
        $launchMutex.ReleaseMutex()
    }
    $launchMutex.Dispose()
}
