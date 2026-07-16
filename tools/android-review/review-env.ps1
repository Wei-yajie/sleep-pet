$toolsRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot ".."))
. (Join-Path $toolsRoot "android-toolchain.ps1")

function Get-SleepPetReviewConfig {
    $projectDir = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot "..\.."))
    $toolchain = Get-SleepPetAndroidToolchain -ProjectDir $projectDir
    $androidSdkRoot = $toolchain.AndroidSdkRoot
    $avdName = "SleepPet_Pixel_6_API_35"
    $androidReviewRoot = Join-Path $projectDir ".android-review"
    $androidAvdHome = Join-Path $androidReviewRoot "avd"
    $androidUserHome = Join-Path $androidReviewRoot "android-user-home"

    [pscustomobject]@{
        ProjectDir = $projectDir
        TmpDir = $toolchain.TmpDir
        JavaHome = $toolchain.JavaHome
        GradleUserHome = $toolchain.GradleUserHome
        AndroidAvdHome = $androidAvdHome
        AndroidUserHome = $androidUserHome
        AndroidSdkRoot = $androidSdkRoot
        Emulator = Join-Path $androidSdkRoot "emulator\emulator.exe"
        Adb = Join-Path $androidSdkRoot "platform-tools\adb.exe"
        AvdManager = Join-Path $androidSdkRoot "cmdline-tools\latest\bin\avdmanager.bat"
        SystemImagePackage = "system-images;android-35;google_apis;x86_64"
        SystemImageDirectory = Join-Path $androidSdkRoot "system-images\android-35\google_apis\x86_64"
        DeviceProfile = "pixel_6"
        AvdName = $avdName
        Serial = "emulator-5556"
        EmulatorPort = "5556"
        Package = "com.sleeppet.debug"
        DebugApk = Join-Path $projectDir "app\build\outputs\apk\debug\app-debug.apk"
        MainActivity = "com.sleeppet.MainActivity"
        ComponentGalleryActivity = "com.sleeppet.ComponentGalleryActivity"
        Log = Join-Path $projectDir ".tmp\android-review.log"
        EmulatorStdoutLog = Join-Path $projectDir ".tmp\emulator-stdout.log"
        EmulatorStderrLog = Join-Path $projectDir ".tmp\emulator-stderr.log"
        EmulatorPidFile = Join-Path $projectDir ".tmp\android-review-emulator.pid"
    }
}

function Initialize-SleepPetReviewEnvironment {
    param(
        [Parameter(Mandatory = $true)]
        $Config
    )

    Initialize-SleepPetAndroidEnvironment -Toolchain $Config
    New-Item -ItemType Directory -Force -Path $Config.AndroidAvdHome, $Config.AndroidUserHome | Out-Null
    $env:ANDROID_AVD_HOME = $Config.AndroidAvdHome
    $env:ANDROID_USER_HOME = $Config.AndroidUserHome
    $env:ANDROID_SERIAL = $Config.Serial
}

function Invoke-SleepPetAdb {
    param(
        [Parameter(Mandatory = $true)]
        $Config,
        [Parameter(Mandatory = $true)]
        [string[]] $ArgumentList,
        [int] $TimeoutSeconds = 10
    )

    $hostOnlyCommands = @("devices", "start-server", "version")
    $hasExplicitSerial = $ArgumentList.Count -ge 2 -and
        $ArgumentList[0] -eq "-s" -and
        $ArgumentList[1] -eq $Config.Serial
    if ($ArgumentList.Count -gt 0 -and $ArgumentList[0] -notin $hostOnlyCommands -and -not $hasExplicitSerial) {
        throw "Sleep Pet device ADB commands must target -s $($Config.Serial)."
    }

    $startInfo = [System.Diagnostics.ProcessStartInfo]::new()
    $startInfo.FileName = $Config.Adb
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    foreach ($argument in $ArgumentList) {
        $startInfo.ArgumentList.Add($argument)
    }

    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo = $startInfo
    try {
        [void]$process.Start()
        $standardOutput = $process.StandardOutput.ReadToEndAsync()
        $standardError = $process.StandardError.ReadToEndAsync()
        $completed = $process.WaitForExit($TimeoutSeconds * 1000)
        if (-not $completed) {
            try {
                $process.Kill($true)
            } catch {
                # The process may have exited between the timeout and the kill.
            }
        }
        $process.WaitForExit()

        [pscustomobject]@{
            Completed = $completed
            ExitCode = $process.ExitCode
            Output = $standardOutput.GetAwaiter().GetResult()
            ErrorOutput = $standardError.GetAwaiter().GetResult()
            Arguments = @($ArgumentList)
        }
    } finally {
        $process.Dispose()
    }
}

function Test-SleepPetAdbSuccess {
    param(
        [Parameter(Mandatory = $true)]
        $Result
    )

    $Result.Completed -and ($Result.ExitCode -eq 0)
}

function Get-SleepPetAdbFailureSummary {
    param(
        [Parameter(Mandatory = $true)]
        $Result
    )

    if (-not $Result.Completed) {
        return "timed out after the configured limit"
    }

    $message = ("$($Result.ErrorOutput)`n$($Result.Output)").Trim()
    if (-not $message) {
        return "exited with code $($Result.ExitCode)"
    }

    $singleLine = ($message -replace "\s+", " ").Trim()
    if ($singleLine.Length -gt 240) {
        $singleLine = $singleLine.Substring(0, 240) + "..."
    }
    "exited with code $($Result.ExitCode): $singleLine"
}

function Write-SleepPetAdbResultToLog {
    param(
        [Parameter(Mandatory = $true)]
        $Config,
        [Parameter(Mandatory = $true)]
        $Result
    )

    foreach ($line in @($Result.Output, $Result.ErrorOutput)) {
        if ($line) {
            Add-Content -LiteralPath $Config.Log -Value $line.TrimEnd()
            Write-Host $line.TrimEnd()
        }
    }
}

function Set-SleepPetReviewIniValue {
    param(
        [Parameter(Mandatory = $true)]
        [ref] $Lines,
        [Parameter(Mandatory = $true)]
        [string] $Group,
        [Parameter(Mandatory = $true)]
        [string] $Key,
        [Parameter(Mandatory = $true)]
        [string] $Value
    )

    $items = [System.Collections.Generic.List[string]]::new()
    foreach ($line in $Lines.Value) {
        $items.Add($line)
    }

    $groupHeader = "[$Group]"
    $groupIndex = -1
    for ($index = 0; $index -lt $items.Count; $index++) {
        if ($items[$index].Trim() -eq $groupHeader) {
            $groupIndex = $index
            break
        }
    }

    if ($groupIndex -lt 0) {
        if ($items.Count -gt 0 -and $items[$items.Count - 1].Trim().Length -gt 0) {
            $items.Add("")
        }
        $items.Add($groupHeader)
        $groupIndex = $items.Count - 1
    }

    $keyPattern = "^\s*{0}\s*=" -f [regex]::Escape($Key)
    $insertIndex = $items.Count
    for ($index = $groupIndex + 1; $index -lt $items.Count; $index++) {
        if ($items[$index] -match "^\s*\[.+\]\s*$") {
            $insertIndex = $index
            break
        }
        if ($items[$index] -match $keyPattern) {
            $items[$index] = "$Key=$Value"
            $Lines.Value = $items.ToArray()
            return
        }
    }

    $items.Insert($insertIndex, "$Key=$Value")
    $Lines.Value = $items.ToArray()
}

function Remove-SleepPetReviewIniValue {
    param(
        [Parameter(Mandatory = $true)]
        [ref] $Lines,
        [Parameter(Mandatory = $true)]
        [string] $Group,
        [Parameter(Mandatory = $true)]
        [string] $Key
    )

    $items = [System.Collections.Generic.List[string]]::new()
    foreach ($line in $Lines.Value) {
        $items.Add($line)
    }

    $groupHeader = "[$Group]"
    $groupIndex = -1
    for ($index = 0; $index -lt $items.Count; $index++) {
        if ($items[$index].Trim() -eq $groupHeader) {
            $groupIndex = $index
            break
        }
    }

    if ($groupIndex -lt 0) {
        return
    }

    $keyPattern = "^\s*{0}\s*=" -f [regex]::Escape($Key)
    for ($index = $groupIndex + 1; $index -lt $items.Count; $index++) {
        if ($items[$index] -match "^\s*\[.+\]\s*$") {
            break
        }
        if ($items[$index] -match $keyPattern) {
            $items.RemoveAt($index)
            $Lines.Value = $items.ToArray()
            return
        }
    }
}

function Set-SleepPetEmulatorPreferences {
    param(
        [Parameter(Mandatory = $true)]
        $Config
    )

    $avdConfig = Join-Path $Config.AndroidAvdHome "$($Config.AvdName).avd\AVD.conf"
    if (-not (Test-Path -LiteralPath $avdConfig)) {
        Write-SleepPetReviewLog -Config $Config -Message "AVD preferences file was not found: $avdConfig"
        return
    }

    $lines = @(Get-Content -LiteralPath $avdConfig)
    $adbPath = $Config.Adb.Replace("\", "/")

    Remove-SleepPetReviewIniValue -Lines ([ref] $lines) -Group "perAvd" -Key "set\autoFindAdb"
    Remove-SleepPetReviewIniValue -Lines ([ref] $lines) -Group "perAvd" -Key "set\adbPath"
    Remove-SleepPetReviewIniValue -Lines ([ref] $lines) -Group "perAvd" -Key "showAdbWarning"

    Set-SleepPetReviewIniValue -Lines ([ref] $lines) -Group "set" -Key "autoFindAdb" -Value "false"
    Set-SleepPetReviewIniValue -Lines ([ref] $lines) -Group "set" -Key "adbPath" -Value $adbPath
    Set-SleepPetReviewIniValue -Lines ([ref] $lines) -Group "General" -Key "showAdbWarning" -Value "false"

    $current = @(Get-Content -LiteralPath $avdConfig)
    if (($current -join "`n") -ne ($lines -join "`n")) {
        Set-Content -LiteralPath $avdConfig -Value $lines
        Write-SleepPetReviewLog -Config $Config -Message "Updated emulator ADB preferences."
    }
}

function Write-SleepPetReviewLog {
    param(
        [Parameter(Mandatory = $true)]
        $Config,
        [Parameter(Mandatory = $true)]
        [string] $Message
    )

    $line = "[{0}] {1}" -f (Get-Date -Format "yyyy-MM-dd HH:mm:ss"), $Message
    Write-Host $line
    Add-Content -LiteralPath $Config.Log -Value $line
}
