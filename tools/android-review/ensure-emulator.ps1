param(
    [Parameter(Mandatory = $true)]
    $Config
)

$ErrorActionPreference = "Stop"

function Get-DeviceState {
    $result = Invoke-SleepPetAdb -Config $Config -ArgumentList @("devices") -TimeoutSeconds 5
    if (-not (Test-SleepPetAdbSuccess -Result $result)) {
        return [pscustomobject]@{
            QuerySucceeded = $false
            State = ""
            Failure = Get-SleepPetAdbFailureSummary -Result $result
        }
    }

    foreach ($line in ($result.Output -split "`r?`n")) {
        if ($line -match ("^{0}\s+(\S+)" -f [regex]::Escape($Config.Serial))) {
            return [pscustomobject]@{
                QuerySucceeded = $true
                State = $Matches[1]
                Failure = $null
            }
        }
    }
    [pscustomobject]@{
        QuerySucceeded = $true
        State = ""
        Failure = $null
    }
}

function Test-BootCompleted {
    $result = Invoke-SleepPetAdb `
        -Config $Config `
        -ArgumentList @("-s", $Config.Serial, "shell", "getprop", "sys.boot_completed") `
        -TimeoutSeconds 5
    [pscustomobject]@{
        QuerySucceeded = Test-SleepPetAdbSuccess -Result $result
        BootCompleted = (Test-SleepPetAdbSuccess -Result $result) -and ($result.Output.Trim() -eq "1")
        Failure = if (Test-SleepPetAdbSuccess -Result $result) {
            $null
        } else {
            Get-SleepPetAdbFailureSummary -Result $result
        }
    }
}

function Get-ConfiguredEmulatorProcesses {
    $emulatorRoot = [System.IO.Path]::GetFullPath((Split-Path -Parent $Config.Emulator))
    $avdPattern = "(?i)(?:^|\s)-avd\s+`"?{0}`"?(?:\s|$)" -f [regex]::Escape($Config.AvdName)
    $portPattern = "(?i)(?:^|\s)-port\s+`"?{0}`"?(?:\s|$)" -f [regex]::Escape($Config.EmulatorPort)

    $processesById = @{}
    $allEmulatorProcesses = @(Get-Process emulator, qemu-system-x86_64 -ErrorAction SilentlyContinue |
        Where-Object {
            $_.Path -and
            [System.IO.Path]::GetFullPath($_.Path).StartsWith(
                $emulatorRoot,
                [System.StringComparison]::OrdinalIgnoreCase
            )
        })

    if (Test-Path -LiteralPath $Config.EmulatorPidFile) {
        $recordedPid = 0
        if ([int]::TryParse((Get-Content -LiteralPath $Config.EmulatorPidFile -Raw).Trim(), [ref]$recordedPid)) {
            $recordedProcess = Get-Process -Id $recordedPid -ErrorAction SilentlyContinue
            if ($recordedProcess -and $recordedProcess.Path -and
                [System.IO.Path]::GetFullPath($recordedProcess.Path).StartsWith(
                    $emulatorRoot,
                    [System.StringComparison]::OrdinalIgnoreCase
                )) {
                $processesById[$recordedProcess.Id] = $recordedProcess
            }
        }
    }

    try {
        $configuredProcesses = @(Get-CimInstance Win32_Process -ErrorAction Stop |
            Where-Object {
                $_.Name -in @("emulator.exe", "qemu-system-x86_64.exe") -and
                $_.ExecutablePath -and
                [System.IO.Path]::GetFullPath($_.ExecutablePath).StartsWith(
                    $emulatorRoot,
                    [System.StringComparison]::OrdinalIgnoreCase
                ) -and
                $_.CommandLine -match $avdPattern -and
                $_.CommandLine -match $portPattern
            })
        foreach ($configuredProcess in $configuredProcesses) {
            $process = Get-Process -Id $configuredProcess.ProcessId -ErrorAction SilentlyContinue
            if ($process) {
                $processesById[$process.Id] = $process
            }
        }
    } catch {
        # Some Codex desktop processes do not expose a working CIM provider.
        # The PID file and parent-process fallback below remain available.
    }

    if ($processesById.Count -eq 0) {
        $emulatorParents = @($allEmulatorProcesses | Where-Object { $_.ProcessName -eq "emulator" })
        if ($emulatorParents.Count -eq 1) {
            $processesById[$emulatorParents[0].Id] = $emulatorParents[0]
        } elseif ($emulatorParents.Count -eq 0) {
            $qemuProcesses = @($allEmulatorProcesses | Where-Object { $_.ProcessName -eq "qemu-system-x86_64" })
            if ($qemuProcesses.Count -eq 1) {
                $processesById[$qemuProcesses[0].Id] = $qemuProcesses[0]
            }
        }
    }

    $addedChild = $true
    while ($addedChild) {
        $addedChild = $false
        foreach ($process in $allEmulatorProcesses) {
            if (-not $processesById.ContainsKey($process.Id) -and
                $process.Parent -and
                $processesById.ContainsKey($process.Parent.Id)) {
                $processesById[$process.Id] = $process
                $addedChild = $true
            }
        }
    }

    @($processesById.Values)
}

function Test-EmulatorProcessRunning {
    [bool](Get-ConfiguredEmulatorProcesses)
}

function Stop-ConfiguredEmulator {
    $processes = @(Get-ConfiguredEmulatorProcesses)
    if ($processes.Count -eq 0) {
        return
    }

    Write-SleepPetReviewLog -Config $Config -Message "Stopping unresponsive emulator $($Config.AvdName)."
    $processes |
        Sort-Object { if ($_.ProcessName -eq "qemu-system-x86_64") { 0 } else { 1 } } |
        ForEach-Object {
            Stop-Process -Id $_.Id -Force -ErrorAction SilentlyContinue
        }
    Remove-Item -LiteralPath $Config.EmulatorPidFile -Force -ErrorAction SilentlyContinue
    Start-Sleep -Seconds 2
}

function Test-AdbServerResponsive {
    param(
        [Parameter(Mandatory = $true)]
        $Config
    )

    $firstAttempt = Invoke-SleepPetAdb -Config $Config -ArgumentList @("devices") -TimeoutSeconds 5
    $secondAttempt = Invoke-SleepPetAdb -Config $Config -ArgumentList @("devices") -TimeoutSeconds 5
    $combinedOutput = "$($firstAttempt.Output)$($firstAttempt.ErrorOutput)$($secondAttempt.Output)$($secondAttempt.ErrorOutput)"

    $firstAttempt.Completed -and
        ($firstAttempt.ExitCode -eq 0) -and
        $secondAttempt.Completed -and
        ($secondAttempt.ExitCode -eq 0) -and
        ($combinedOutput -notmatch "(?i)(failed|error|could not)")
}

function Start-AdbServerWithTimeout {
    param(
        [Parameter(Mandatory = $true)]
        $Config
    )

    $result = Invoke-SleepPetAdb -Config $Config -ArgumentList @("start-server") -TimeoutSeconds 10
    $result.Completed -and ($result.ExitCode -eq 0) -and
        ("$($result.Output)$($result.ErrorOutput)" -notmatch "(?i)(failed|error|could not)")
}

function Stop-ConfiguredAdbProcesses {
    param(
        [Parameter(Mandatory = $true)]
        $Config
    )

    $targetPath = [System.IO.Path]::GetFullPath($Config.Adb)
    Get-Process adb -ErrorAction SilentlyContinue |
        Where-Object { $_.Path -and ([System.IO.Path]::GetFullPath($_.Path) -eq $targetPath) } |
        Stop-Process -Force -ErrorAction SilentlyContinue
}

function Ensure-AdbServer {
    param(
        [Parameter(Mandatory = $true)]
        $Config
    )

    $wasResponsive = Test-AdbServerResponsive -Config $Config
    if ($wasResponsive) {
        Write-SleepPetReviewLog -Config $Config -Message "ADB server is already responsive."
        return
    }

    Reset-AdbServer -Config $Config -Reason "Initial ADB responsiveness check failed."
}

function Reset-AdbServer {
    param(
        [Parameter(Mandatory = $true)]
        $Config,
        [Parameter(Mandatory = $true)]
        [string] $Reason
    )

    Write-SleepPetReviewLog -Config $Config -Message "Recovering unresponsive ADB server. $Reason"
    # ADB can leave a process behind that accepts a socket but no longer serves
    # commands. Replace it only after the responsiveness check fails; restarting
    # a healthy server can disconnect an already running emulator.
    Stop-ConfiguredAdbProcesses -Config $Config
    Start-Sleep -Seconds 1

    Write-SleepPetReviewLog -Config $Config -Message "Starting ADB server."
    if ((Start-AdbServerWithTimeout -Config $Config) -and (Test-AdbServerResponsive -Config $Config)) {
        Write-SleepPetReviewLog -Config $Config -Message "ADB server recovered."
        return
    }

    throw "ADB server did not become available after recovery: $Reason"
}

function Invoke-EmulatorWindowCentering {
    $centerScript = Join-Path $PSScriptRoot "center-emulator-window.ps1"
    if (-not (Test-Path -LiteralPath $centerScript)) {
        return
    }

    $titlePattern = "Android Emulator - $($Config.AvdName)*"
    $messages = & $centerScript -TitlePattern $titlePattern -Attempts 1 -RetryDelayMilliseconds 0 2>$null
    foreach ($message in $messages) {
        if ($message -like "Centered emulator window*" -and $message -ne $script:lastCenteredMessage) {
            $script:lastCenteredMessage = $message
            Write-SleepPetReviewLog -Config $Config -Message $message
        }
    }
}

function Invoke-EmulatorAdbWarningDismissal {
    $dismissScript = Join-Path $PSScriptRoot "dismiss-emulator-adb-warning.ps1"
    if (-not (Test-Path -LiteralPath $dismissScript)) {
        return
    }

    $messages = & $dismissScript -Attempts 1 -RetryDelayMilliseconds 0 2>$null
    foreach ($message in $messages) {
        if ($message -eq "Closed emulator ADB warning.") {
            Write-SleepPetReviewLog -Config $Config -Message $message
        }
    }
}

function Start-ReviewEmulator {
    param(
        [switch] $ColdBoot
    )

    if (Test-EmulatorProcessRunning) {
        Write-SleepPetReviewLog -Config $Config -Message "Existing emulator process detected; waiting for its ADB connection."
        $script:started = $true
        return
    }

    $bootMode = if ($ColdBoot) { " with a cold boot" } else { "" }
    Write-SleepPetReviewLog -Config $Config -Message "Starting emulator $($Config.AvdName)$bootMode."
    $emulatorArguments = [System.Collections.Generic.List[string]]::new()
    @(
        "-avd", $Config.AvdName,
        "-port", $Config.EmulatorPort,
        "-netdelay", "none",
        "-netspeed", "full",
        "-scale", "1.0",
        "-adb-path", $Config.Adb
    ) | ForEach-Object { $emulatorArguments.Add($_) }
    if ($ColdBoot) {
        $emulatorArguments.Add("-no-snapshot-load")
    }

    Set-Content -LiteralPath $Config.EmulatorStdoutLog -Value ""
    Set-Content -LiteralPath $Config.EmulatorStderrLog -Value ""
    $emulatorProcess = Start-Process -FilePath $Config.Emulator `
        -ArgumentList $emulatorArguments `
        -RedirectStandardOutput $Config.EmulatorStdoutLog `
        -RedirectStandardError $Config.EmulatorStderrLog `
        -PassThru
    Set-Content -LiteralPath $Config.EmulatorPidFile -Value $emulatorProcess.Id

    $script:started = $true
    $script:offlineSince = $null
    Start-Sleep -Milliseconds 500
    Invoke-EmulatorAdbWarningDismissal
    Invoke-EmulatorWindowCentering
}

if (-not (Test-Path -LiteralPath $Config.Adb)) {
    throw "Cannot find adb: $($Config.Adb)"
}
if (-not (Test-Path -LiteralPath $Config.Emulator)) {
    throw "Cannot find emulator: $($Config.Emulator)"
}

Set-SleepPetEmulatorPreferences -Config $Config
Ensure-AdbServer -Config $Config

$started = Test-EmulatorProcessRunning
$offlineSince = $null
$emulatorRestartCount = 0
$offlineRecoveryGraceSeconds = 30
$lastCenteredMessage = $null
$emulatorBooted = $false
$forceColdBootOnNextStart = $false

for ($attempt = 0; $attempt -lt 180; $attempt++) {
    $deviceQuery = Get-DeviceState
    if (-not $deviceQuery.QuerySucceeded) {
        Reset-AdbServer -Config $Config -Reason "Device-state query $($deviceQuery.Failure)."
        Start-Sleep -Seconds 1
        continue
    }
    $state = $deviceQuery.State

    Invoke-EmulatorAdbWarningDismissal

    if ($started -and (($attempt % 2) -eq 0)) {
        Invoke-EmulatorWindowCentering
    }

    if ($state -eq "device") {
        $bootQuery = Test-BootCompleted
        if (-not $bootQuery.QuerySucceeded) {
            Reset-AdbServer -Config $Config -Reason "Boot-state query $($bootQuery.Failure)."
            Start-Sleep -Seconds 1
            continue
        }

        if ($bootQuery.BootCompleted) {
            Invoke-EmulatorWindowCentering
            Write-SleepPetReviewLog -Config $Config -Message "Emulator booted."
            $emulatorBooted = $true
            break
        }

        if (($attempt % 5) -eq 0) {
            Write-SleepPetReviewLog -Config $Config -Message "Waiting for Android boot."
        }
    } elseif ($started) {
        if (-not $offlineSince) {
            $offlineSince = Get-Date
            $bridgeState = if ($state -eq "offline") { "offline" } else { "not listed" }
            Write-SleepPetReviewLog -Config $Config -Message "Configured emulator is $bridgeState in ADB; waiting for its bridge."
        }

        $offlineSeconds = ((Get-Date) - $offlineSince).TotalSeconds
        $shouldRecover = (-not (Test-EmulatorProcessRunning)) -or
            ($offlineSeconds -ge $offlineRecoveryGraceSeconds)

        if ($shouldRecover -and $emulatorRestartCount -lt 1) {
            $emulatorRestartCount++
            Write-SleepPetReviewLog -Config $Config -Message "Configured emulator did not reconnect; retrying once with a cold boot."
            Stop-ConfiguredEmulator
            $started = $false
            $offlineSince = $null
            $forceColdBootOnNextStart = $true
            $state = ""
        } elseif (($attempt % 5) -eq 0) {
            Write-SleepPetReviewLog -Config $Config -Message "Waiting for configured emulator device."
        }
    } else {
        $offlineSince = $null
    }

    if (-not $started) {
        Start-ReviewEmulator -ColdBoot:$forceColdBootOnNextStart
        $forceColdBootOnNextStart = $false
    }

    Start-Sleep -Seconds 1
}

if (-not $emulatorBooted) {
    throw "Emulator did not finish booting in time. Diagnostics: $($Config.EmulatorStderrLog)"
}
