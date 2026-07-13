param(
    [string] $ShortcutPath = (Join-Path ([Environment]::GetFolderPath("Desktop")) "Sleep Pet Component Gallery.lnk")
)

$ErrorActionPreference = "Stop"

. (Join-Path $PSScriptRoot "review-env.ps1")

$config = Get-SleepPetReviewConfig
Initialize-SleepPetReviewEnvironment -Config $config

$powerShell = "C:\Program Files\PowerShell\7\pwsh.exe"
if (-not (Test-Path -LiteralPath $powerShell)) {
    throw "PowerShell 7 was not found at $powerShell."
}

$launcher = Join-Path $PSScriptRoot "open-component-gallery.ps1"
$shell = New-Object -ComObject WScript.Shell
$shortcut = $shell.CreateShortcut($ShortcutPath)
$shortcut.TargetPath = $powerShell
$shortcut.Arguments = "-NoProfile -ExecutionPolicy Bypass -File `"$launcher`" -PauseOnError"
$shortcut.WorkingDirectory = $config.ProjectDir
$shortcut.IconLocation = "$($config.Emulator),0"
$shortcut.Description = "Build and open the latest Sleep Pet component gallery"
$shortcut.Save()

Write-Output "Updated desktop shortcut: $ShortcutPath"
