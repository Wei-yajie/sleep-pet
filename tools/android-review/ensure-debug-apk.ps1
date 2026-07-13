param(
    [Parameter(Mandatory = $true)]
    $Config
)

$ErrorActionPreference = "Stop"

function Build-DebugApk {
    Write-SleepPetReviewLog -Config $Config -Message "Building debug APK."
    Push-Location $Config.ProjectDir
    try {
        & .\gradlew.ps1 --no-daemon :app:assembleDebug 2>&1 |
            Tee-Object -FilePath $Config.Log -Append
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle build failed with exit code $LASTEXITCODE."
        }
    } finally {
        Pop-Location
    }
}

Build-DebugApk

function Install-DebugApk {
    Write-SleepPetReviewLog -Config $Config -Message "Installing latest debug APK."
    $result = Invoke-SleepPetAdb `
        -Config $Config `
        -ArgumentList @("-s", $Config.Serial, "install", "-r", $Config.DebugApk) `
        -TimeoutSeconds 90
    Write-SleepPetAdbResultToLog -Config $Config -Result $result
    $installOutput = "$($result.Output)`n$($result.ErrorOutput)"
    [pscustomobject]@{
        Succeeded = (Test-SleepPetAdbSuccess -Result $result) -and ($installOutput -notmatch "(?i)\bFailure\b")
        Result = $result
    }
}

$install = Install-DebugApk
if (-not $install.Succeeded) {
    Write-SleepPetReviewLog -Config $Config -Message (
        "APK install failed; recovering emulator. {0}" -f
        (Get-SleepPetAdbFailureSummary -Result $install.Result)
    )
    & (Join-Path $PSScriptRoot "ensure-emulator.ps1") -Config $Config
    $install = Install-DebugApk
}

if (-not $install.Succeeded) {
    throw "APK install failed after emulator recovery: $(Get-SleepPetAdbFailureSummary -Result $install.Result)"
}
