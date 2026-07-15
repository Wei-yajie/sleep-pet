param(
    [Parameter(Mandatory = $true)]
    $Config
)

$ErrorActionPreference = "Stop"

function Get-SleepPetAvdPaths {
    [pscustomobject]@{
        Ini = Join-Path $Config.AndroidAvdHome "$($Config.AvdName).ini"
        Directory = Join-Path $Config.AndroidAvdHome "$($Config.AvdName).avd"
        Config = Join-Path $Config.AndroidAvdHome "$($Config.AvdName).avd\config.ini"
    }
}

function Assert-SleepPetAvdConfiguration {
    $paths = Get-SleepPetAvdPaths
    foreach ($path in @($paths.Ini, $paths.Config)) {
        if (-not (Test-Path -LiteralPath $path)) {
            throw "Sleep Pet AVD is not provisioned: $path. Run repair-workstation.ps1."
        }
    }

    $configText = Get-Content -LiteralPath $paths.Config -Raw
    if ($configText -notmatch "(?m)^image\.sysdir\.1=.*android-35.*google_apis.*x86_64") {
        throw "Sleep Pet AVD has an unexpected system image; expected $($Config.SystemImagePackage)."
    }
    if ($configText -notmatch "(?m)^hw\.device\.name\s*=\s*$([regex]::Escape($Config.DeviceProfile))\s*$") {
        throw "Sleep Pet AVD has an unexpected device profile; expected $($Config.DeviceProfile)."
    }
}

function New-SleepPetAvd {
    if (-not (Test-Path -LiteralPath $Config.AvdManager)) {
        throw "Cannot find avdmanager: $($Config.AvdManager)"
    }
    if (-not (Test-Path -LiteralPath $Config.SystemImageDirectory)) {
        throw "Cannot find installed Android system image: $($Config.SystemImagePackage)"
    }

    Write-SleepPetReviewLog -Config $Config -Message "Creating dedicated AVD $($Config.AvdName) in $($Config.AndroidAvdHome)."
    $startInfo = [System.Diagnostics.ProcessStartInfo]::new()
    $startInfo.FileName = $Config.AvdManager
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardInput = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    @(
        "create", "avd",
        "--name", $Config.AvdName,
        "--package", $Config.SystemImagePackage,
        "--device", $Config.DeviceProfile
    ) | ForEach-Object { [void]$startInfo.ArgumentList.Add($_) }

    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo = $startInfo
    try {
        [void]$process.Start()
        $process.StandardInput.WriteLine("no")
        $process.StandardInput.Close()
        $completed = $process.WaitForExit(120000)
        if (-not $completed) {
            try { $process.Kill($true) } catch { }
            throw "avdmanager did not finish creating $($Config.AvdName) within 120 seconds."
        }
        $output = "$($process.StandardOutput.ReadToEnd())`n$($process.StandardError.ReadToEnd())".Trim()
        if ($output) {
            Add-Content -LiteralPath $Config.Log -Value $output
        }
        if ($process.ExitCode -ne 0) {
            throw "avdmanager failed with exit code $($process.ExitCode): $output"
        }
    } finally {
        $process.Dispose()
    }
}

New-Item -ItemType Directory -Force -Path $Config.AndroidAvdHome, $Config.AndroidUserHome | Out-Null
$paths = Get-SleepPetAvdPaths
$iniExists = Test-Path -LiteralPath $paths.Ini
$configExists = Test-Path -LiteralPath $paths.Config
if ($iniExists -xor $configExists) {
    throw "Sleep Pet AVD provisioning is incomplete. Refusing to rebuild or clear existing data."
}
if (-not $iniExists) {
    New-SleepPetAvd
}
Assert-SleepPetAvdConfiguration
Write-SleepPetReviewLog -Config $Config -Message "Dedicated AVD validated: $($Config.AvdName), port $($Config.EmulatorPort), serial $($Config.Serial)."
