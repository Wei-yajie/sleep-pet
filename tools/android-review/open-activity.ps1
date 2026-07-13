param(
    [Parameter(Mandatory = $true)]
    $Config,
    [Parameter(Mandatory = $true)]
    [string] $Activity
)

$ErrorActionPreference = "Stop"

function Start-ReviewActivity {
    Write-SleepPetReviewLog -Config $Config -Message "Opening $Activity."
    $stopResult = Invoke-SleepPetAdb `
        -Config $Config `
        -ArgumentList @("-s", $Config.Serial, "shell", "am", "force-stop", $Config.Package) `
        -TimeoutSeconds 10
    if (-not (Test-SleepPetAdbSuccess -Result $stopResult)) {
        return [pscustomobject]@{
            Succeeded = $false
            Result = $stopResult
        }
    }

    $startResult = Invoke-SleepPetAdb `
        -Config $Config `
        -ArgumentList @("-s", $Config.Serial, "shell", "am", "start", "-W", "-n", "$($Config.Package)/$Activity") `
        -TimeoutSeconds 30
    Write-SleepPetAdbResultToLog -Config $Config -Result $startResult
    $startOutput = "$($startResult.Output)`n$($startResult.ErrorOutput)"
    [pscustomobject]@{
        Succeeded = (Test-SleepPetAdbSuccess -Result $startResult) -and
            ($startOutput -match "(?m)^Status:\s+ok\s*$")
        Result = $startResult
    }
}

$activityStart = Start-ReviewActivity
if (-not $activityStart.Succeeded) {
    Write-SleepPetReviewLog -Config $Config -Message (
        "Activity start failed; recovering emulator. {0}" -f
        (Get-SleepPetAdbFailureSummary -Result $activityStart.Result)
    )
    & (Join-Path $PSScriptRoot "ensure-emulator.ps1") -Config $Config
    $activityStart = Start-ReviewActivity
}

if (-not $activityStart.Succeeded) {
    throw "Failed to open $Activity after emulator recovery: $(Get-SleepPetAdbFailureSummary -Result $activityStart.Result)"
}
