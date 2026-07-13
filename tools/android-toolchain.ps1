$ErrorActionPreference = "Stop"

function Get-SleepPetProjectDir {
    [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot ".."))
}

function Get-SleepPetUserEnvironmentValue {
    param(
        [Parameter(Mandatory = $true)]
        [string] $Name
    )

    [Environment]::GetEnvironmentVariable($Name, "User")
}

function ConvertFrom-GradlePropertyPath {
    param(
        [Parameter(Mandatory = $true)]
        [string] $Value
    )

    $Value.Trim().Replace("\:", ":").Replace("\\", "\")
}

function Get-SleepPetLocalSdkPath {
    param(
        [Parameter(Mandatory = $true)]
        [string] $ProjectDir
    )

    $localProperties = Join-Path $ProjectDir "local.properties"
    if (-not (Test-Path -LiteralPath $localProperties)) {
        return $null
    }

    foreach ($line in Get-Content -LiteralPath $localProperties) {
        if ($line -match "^\s*sdk\.dir\s*=\s*(.+?)\s*$") {
            return ConvertFrom-GradlePropertyPath -Value $Matches[1]
        }
    }

    $null
}

function Select-SleepPetExistingDirectory {
    param(
        [Parameter(Mandatory = $true)]
        [AllowEmptyCollection()]
        [object[]] $Candidates,
        [Parameter(Mandatory = $true)]
        [string] $RequiredRelativePath,
        [Parameter(Mandatory = $true)]
        [string] $Description
    )

    $seen = [System.Collections.Generic.HashSet[string]]::new(
        [System.StringComparer]::OrdinalIgnoreCase
    )

    foreach ($candidate in $Candidates) {
        if ([string]::IsNullOrWhiteSpace([string] $candidate)) {
            continue
        }

        $expanded = [Environment]::ExpandEnvironmentVariables([string] $candidate).Trim('"')
        try {
            $fullPath = [System.IO.Path]::GetFullPath($expanded)
        } catch {
            continue
        }

        if (-not $seen.Add($fullPath)) {
            continue
        }

        if (Test-Path -LiteralPath (Join-Path $fullPath $RequiredRelativePath)) {
            return $fullPath
        }
    }

    throw "Cannot locate $Description. Checked: $($seen -join ', ')"
}

function Select-SleepPetJavaHome {
    param(
        [Parameter(Mandatory = $true)]
        [object[]] $Candidates
    )

    $seen = [System.Collections.Generic.HashSet[string]]::new(
        [System.StringComparer]::OrdinalIgnoreCase
    )
    foreach ($candidate in $Candidates) {
        if ([string]::IsNullOrWhiteSpace([string] $candidate)) {
            continue
        }

        try {
            $javaHome = [System.IO.Path]::GetFullPath(
                [Environment]::ExpandEnvironmentVariables([string] $candidate).Trim('"')
            )
        } catch {
            continue
        }
        if (-not $seen.Add($javaHome)) {
            continue
        }

        $java = Join-Path $javaHome "bin\java.exe"
        if (-not (Test-Path -LiteralPath $java)) {
            continue
        }

        $versionOutput = & $java -version 2>&1 | Out-String
        if ($LASTEXITCODE -eq 0 -and $versionOutput -match 'version\s+"(?<major>\d+)' -and [int] $Matches.major -ge 17) {
            return $javaHome
        }
    }

    throw "Cannot locate a working JDK 17 or newer. Checked: $($seen -join ', ')"
}

function Get-SleepPetAndroidToolchain {
    param(
        [string] $ProjectDir = (Get-SleepPetProjectDir)
    )

    $projectDir = [System.IO.Path]::GetFullPath($ProjectDir)
    $managedJdkRoot = "D:\codex\work\android\jdk"
    $managedJdks = if (Test-Path -LiteralPath $managedJdkRoot) {
        @(Get-ChildItem -LiteralPath $managedJdkRoot -Directory -ErrorAction SilentlyContinue |
            Sort-Object Name -Descending |
            Select-Object -ExpandProperty FullName)
    } else {
        @()
    }
    $javaCandidates = @(
        $env:JAVA_HOME,
        (Get-SleepPetUserEnvironmentValue -Name "JAVA_HOME"),
        $managedJdks,
        "C:\Program Files\Android\Android Studio\jbr"
    ) | Where-Object { -not [string]::IsNullOrWhiteSpace([string] $_) }
    $javaHome = Select-SleepPetJavaHome -Candidates $javaCandidates

    $sdkCandidates = @(
        $env:ANDROID_SDK_ROOT,
        $env:ANDROID_HOME,
        (Get-SleepPetUserEnvironmentValue -Name "ANDROID_SDK_ROOT"),
        (Get-SleepPetUserEnvironmentValue -Name "ANDROID_HOME"),
        (Get-SleepPetLocalSdkPath -ProjectDir $projectDir),
        "D:\codex\work\android\sdk"
    ) | Where-Object { -not [string]::IsNullOrWhiteSpace([string] $_) }
    $androidSdkRoot = Select-SleepPetExistingDirectory -Description "the Android SDK" -RequiredRelativePath "platform-tools\adb.exe" -Candidates $sdkCandidates

    [pscustomobject]@{
        ProjectDir = $projectDir
        JavaHome = $javaHome
        AndroidSdkRoot = $androidSdkRoot
        GradleUserHome = Join-Path $projectDir ".gradle"
        TmpDir = Join-Path $projectDir ".tmp"
    }
}

function Initialize-SleepPetAndroidEnvironment {
    param(
        [Parameter(Mandatory = $true)]
        $Toolchain
    )

    $machineSystemRoot = [Environment]::GetEnvironmentVariable("SystemRoot", "Machine")
    if (-not $env:SystemRoot) { $env:SystemRoot = if ($machineSystemRoot) { $machineSystemRoot } else { "C:\Windows" } }
    if (-not $env:WINDIR) { $env:WINDIR = $env:SystemRoot }
    if (-not $env:ComSpec) { $env:ComSpec = Join-Path $env:SystemRoot "System32\cmd.exe" }
    if (-not $env:USERPROFILE) { $env:USERPROFILE = [Environment]::GetFolderPath("UserProfile") }
    if (-not $env:LOCALAPPDATA) { $env:LOCALAPPDATA = Join-Path $env:USERPROFILE "AppData\Local" }
    if (-not $env:APPDATA) { $env:APPDATA = Join-Path $env:USERPROFILE "AppData\Roaming" }
    if (-not $env:ProgramFiles) { $env:ProgramFiles = "C:\Program Files" }
    if (-not (Test-Path -LiteralPath "Env:ProgramFiles(x86)")) {
        Set-Item -LiteralPath "Env:ProgramFiles(x86)" -Value "C:\Program Files (x86)"
    }

    New-Item -ItemType Directory -Force -Path $Toolchain.TmpDir | Out-Null
    New-Item -ItemType Directory -Force -Path $Toolchain.GradleUserHome | Out-Null

    $env:JAVA_HOME = $Toolchain.JavaHome
    $env:GRADLE_USER_HOME = $Toolchain.GradleUserHome
    $env:ANDROID_HOME = $Toolchain.AndroidSdkRoot
    $env:ANDROID_SDK_ROOT = $Toolchain.AndroidSdkRoot
    $env:TEMP = $Toolchain.TmpDir
    $env:TMP = $Toolchain.TmpDir

    $requiredPathEntries = @(
        (Join-Path $Toolchain.JavaHome "bin"),
        (Join-Path $Toolchain.AndroidSdkRoot "platform-tools"),
        (Join-Path $Toolchain.AndroidSdkRoot "emulator"),
        (Join-Path $env:SystemRoot "System32"),
        $env:SystemRoot
    )
    $existingPathEntries = @($env:PATH -split ";" | Where-Object { $_ })
    $env:PATH = (@($requiredPathEntries) + $existingPathEntries | Select-Object -Unique) -join ";"
}
