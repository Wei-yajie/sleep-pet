param(
    [string] $ShortcutPath = (Join-Path ([Environment]::GetFolderPath("Desktop")) "Sleep Pet Component Gallery.lnk"),
    [switch] $OpenMainApp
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
$launcherArguments = if ($OpenMainApp) {
    "-NoProfile -ExecutionPolicy Bypass -File `"$launcher`" -OpenMainApp -PauseOnError"
} else {
    "-NoProfile -ExecutionPolicy Bypass -File `"$launcher`" -PauseOnError"
}
$shell = New-Object -ComObject WScript.Shell
$shortcut = $shell.CreateShortcut($ShortcutPath)
$shortcut.TargetPath = $powerShell
$shortcut.Arguments = $launcherArguments
$shortcut.WorkingDirectory = $config.ProjectDir
$shortcut.IconLocation = "$($config.Emulator),0"
$shortcut.Description = if ($OpenMainApp) { "Build and open the Sleep Pet app" } else { "Build and open the Sleep Pet component gallery" }
$shortcut.Save()

Write-Output "Updated desktop shortcut: $ShortcutPath"
