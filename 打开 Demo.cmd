@echo off
setlocal

set "PROJECT_ROOT=%~dp0"
set "LAUNCHER=%PROJECT_ROOT%tools\android-review\open-main-flow.ps1"

if not exist "%LAUNCHER%" (
    echo [Sleep Pet] Cannot find the demo launcher:
    echo %LAUNCHER%
    echo Please keep this file in the repository root.
    pause
    exit /b 1
)

where pwsh.exe >nul 2>nul
if errorlevel 1 (
    echo [Sleep Pet] PowerShell 7 ^(pwsh.exe^) was not found.
    echo Install PowerShell 7, add it to PATH, then run this file again.
    pause
    exit /b 1
)

pwsh.exe -NoProfile -ExecutionPolicy Bypass -File "%LAUNCHER%" -PauseOnError
exit /b %ERRORLEVEL%
