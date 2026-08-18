param(
    [Parameter(Mandatory = $true)]
    $Config
)

$ErrorActionPreference = "Stop"

if (-not ("SleepPetProcessInspection" -as [type])) {
    Add-Type -TypeDefinition @'
using System;
using System.Runtime.InteropServices;
using System.Text;

public static class SleepPetProcessInspection {
    [StructLayout(LayoutKind.Sequential)]
    struct ProcessBasicInformation {
        public IntPtr Reserved1;
        public IntPtr PebBaseAddress;
        public IntPtr Reserved2_0;
        public IntPtr Reserved2_1;
        public IntPtr UniqueProcessId;
        public IntPtr Reserved3;
    }

    [StructLayout(LayoutKind.Sequential)]
    struct UnicodeString {
        public ushort Length;
        public ushort MaximumLength;
        public IntPtr Buffer;
    }

    [DllImport("ntdll.dll")]
    static extern int NtQueryInformationProcess(IntPtr process, int informationClass, ref ProcessBasicInformation information, int length, out int returnLength);
    [DllImport("kernel32.dll", SetLastError = true)]
    static extern IntPtr OpenProcess(uint access, bool inheritHandle, int processId);
    [DllImport("kernel32.dll", SetLastError = true)]
    static extern bool ReadProcessMemory(IntPtr process, IntPtr address, byte[] buffer, int size, out IntPtr bytesRead);
    [DllImport("kernel32.dll")]
    static extern bool CloseHandle(IntPtr handle);

    public static string GetCommandLine(int processId) {
        const uint queryInformation = 0x0400;
        const uint virtualMemoryRead = 0x0010;
        var handle = OpenProcess(queryInformation | virtualMemoryRead, false, processId);
        if (handle == IntPtr.Zero) return null;
        try {
            var information = new ProcessBasicInformation();
            int returnLength;
            if (NtQueryInformationProcess(handle, 0, ref information, Marshal.SizeOf<ProcessBasicInformation>(), out returnLength) != 0) return null;
            int pointerSize = IntPtr.Size;
            var parametersAddress = IntPtr.Add(information.PebBaseAddress, pointerSize == 8 ? 0x20 : 0x10);
            var pointerBuffer = new byte[pointerSize];
            IntPtr bytesRead;
            if (!ReadProcessMemory(handle, parametersAddress, pointerBuffer, pointerBuffer.Length, out bytesRead)) return null;
            var parameters = pointerSize == 8
                ? new IntPtr(BitConverter.ToInt64(pointerBuffer, 0))
                : new IntPtr(BitConverter.ToInt32(pointerBuffer, 0));
            var commandLineAddress = IntPtr.Add(parameters, pointerSize == 8 ? 0x70 : 0x40);
            var stringBuffer = new byte[Marshal.SizeOf<UnicodeString>()];
            if (!ReadProcessMemory(handle, commandLineAddress, stringBuffer, stringBuffer.Length, out bytesRead)) return null;
            var nativeString = new UnicodeString();
            var nativeStringHandle = Marshal.AllocHGlobal(stringBuffer.Length);
            try {
                Marshal.Copy(stringBuffer, 0, nativeStringHandle, stringBuffer.Length);
                nativeString = Marshal.PtrToStructure<UnicodeString>(nativeStringHandle);
            } finally {
                Marshal.FreeHGlobal(nativeStringHandle);
            }
            if (nativeString.Length == 0 || nativeString.Buffer == IntPtr.Zero) return String.Empty;
            var textBuffer = new byte[nativeString.Length];
            if (!ReadProcessMemory(handle, nativeString.Buffer, textBuffer, textBuffer.Length, out bytesRead)) return null;
            return Encoding.Unicode.GetString(textBuffer);
        } finally {
            CloseHandle(handle);
        }
    }
}
'@ -ErrorAction Stop
}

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

    $validatedParents = @($allEmulatorProcesses | Where-Object {
        $_.ProcessName -eq "emulator" -and
        [System.IO.Path]::GetFullPath($_.Path) -eq [System.IO.Path]::GetFullPath($Config.Emulator) -and
        $null -ne ($commandLine = [SleepPetProcessInspection]::GetCommandLine($_.Id)) -and
        $commandLine -match $avdPattern -and
        $commandLine -match $portPattern
    })

    if (Test-Path -LiteralPath $Config.EmulatorPidFile) {
        $recordedPid = 0
        if ([int]::TryParse((Get-Content -LiteralPath $Config.EmulatorPidFile -Raw).Trim(), [ref]$recordedPid)) {
            $recordedProcess = $validatedParents | Where-Object Id -eq $recordedPid | Select-Object -First 1
            if ($recordedProcess) {
                $processesById[$recordedProcess.Id] = $recordedProcess
            } else {
                Remove-Item -LiteralPath $Config.EmulatorPidFile -Force -ErrorAction SilentlyContinue
            }
        } else {
            Remove-Item -LiteralPath $Config.EmulatorPidFile -Force -ErrorAction SilentlyContinue
        }
    }
    foreach ($parent in $validatedParents) {
        $processesById[$parent.Id] = $parent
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

    # The ADB server is shared with other projects. Never terminate or replace
    # it from this project; a stalled bridge is an explicit maintenance failure.
    Write-SleepPetReviewLog -Config $Config -Message "ADB server is not responsive; attempting a bounded start-server request without stopping the shared server."
    if ((Start-AdbServerWithTimeout -Config $Config) -and (Test-AdbServerResponsive -Config $Config)) {
        Write-SleepPetReviewLog -Config $Config -Message "ADB server became responsive without process replacement."
        return
    }

    throw "Shared ADB server is not responsive. Automatic recovery is disabled to protect other project emulators."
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

function Start-ReviewEmulator {
    param(
        [switch] $ColdBoot
    )

    if (Test-EmulatorProcessRunning) {
        Write-SleepPetReviewLog -Config $Config -Message "Existing Sleep Pet emulator process detected; waiting for its ADB connection."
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
        "-gpu", "swiftshader_indirect",
        "-adb-path", $Config.Adb
    ) | ForEach-Object { $emulatorArguments.Add($_) }
    if ($ColdBoot) {
        $emulatorArguments.Add("-no-snapshot-load")
    }

    $logDeadline = (Get-Date).AddSeconds(15)
    do {
        try {
            Set-Content -LiteralPath $Config.EmulatorStdoutLog -Value ""
            Set-Content -LiteralPath $Config.EmulatorStderrLog -Value ""
            $logsReady = $true
        } catch [System.IO.IOException] {
            $logsReady = $false
            Start-Sleep -Milliseconds 500
        }
    } while (-not $logsReady -and (Get-Date) -lt $logDeadline)
    if (-not $logsReady) {
        throw "Previous emulator process did not release its review log files in time."
    }
    $emulatorProcess = Start-Process -FilePath $Config.Emulator `
        -ArgumentList $emulatorArguments `
        -RedirectStandardOutput $Config.EmulatorStdoutLog `
        -RedirectStandardError $Config.EmulatorStderrLog `
        -PassThru
    Set-Content -LiteralPath $Config.EmulatorPidFile -Value $emulatorProcess.Id

    $script:started = $true
    $script:offlineSince = $null
    Start-Sleep -Milliseconds 500
    Invoke-EmulatorWindowCentering
}

if (-not (Test-Path -LiteralPath $Config.Adb)) {
    throw "Cannot find adb: $($Config.Adb)"
}
if (-not (Test-Path -LiteralPath $Config.Emulator)) {
    throw "Cannot find emulator: $($Config.Emulator)"
}
if (-not (Test-Path -LiteralPath (Join-Path $Config.AndroidAvdHome "$($Config.AvdName).avd\config.ini"))) {
    throw "Sleep Pet AVD is not provisioned. Run tools/android-review/repair-workstation.ps1 first."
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
        throw "Unable to query ADB device state without restarting the shared server: $($deviceQuery.Failure)"
    }
    $state = $deviceQuery.State

    if ($started -and (($attempt % 2) -eq 0)) {
        Invoke-EmulatorWindowCentering
    }

    if ($state -eq "device") {
        $avdNameResult = Invoke-SleepPetAdb `
            -Config $Config `
            -ArgumentList @("-s", $Config.Serial, "emu", "avd", "name") `
            -TimeoutSeconds 5
        if (-not (Test-SleepPetAdbSuccess -Result $avdNameResult)) {
            $failure = Get-SleepPetAdbFailureSummary -Result $avdNameResult
            # ADB can still list a device while its emulator-console channel is
            # hung. Only restart a process we have already verified as this
            # project's AVD, and give it the same one-time cold-boot recovery
            # used for an offline device.
            if ((Test-EmulatorProcessRunning) -and $emulatorRestartCount -lt 1) {
                $emulatorRestartCount++
                Write-SleepPetReviewLog `
                    -Config $Config `
                    -Message "Configured emulator console did not respond ($failure); retrying once with a cold boot."
                Stop-ConfiguredEmulator
                $started = $false
                $offlineSince = $null
                $forceColdBootOnNextStart = $true
                $attempt = -1
                continue
            }
            throw "Cannot verify the AVD behind $($Config.Serial): $failure"
        }
        $connectedAvdName = ($avdNameResult.Output -split "`r?`n" |
            Where-Object { $_.Trim() -and $_.Trim() -ne "OK" } |
            Select-Object -First 1).Trim()
        if ($connectedAvdName -ne $Config.AvdName) {
            throw "$($Config.Serial) is attached to '$connectedAvdName', not Sleep Pet AVD '$($Config.AvdName)'. Refusing to use or stop it."
        }

        $bootQuery = Test-BootCompleted
        if (-not $bootQuery.QuerySucceeded) {
            if (($attempt % 5) -eq 0) {
                Write-SleepPetReviewLog -Config $Config -Message "Waiting for configured emulator boot state: $($bootQuery.Failure)"
            }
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
            # A first boot of a newly provisioned AVD can take several minutes.
            # Give the dedicated cold boot its own full bounded wait window.
            $attempt = -1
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
