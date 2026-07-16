param(
    [switch] $PauseOnError
)

$ErrorActionPreference = "Stop"

& (Join-Path $PSScriptRoot "open-component-gallery.ps1") `
    -OpenMainApp `
    -PauseOnError:$PauseOnError
