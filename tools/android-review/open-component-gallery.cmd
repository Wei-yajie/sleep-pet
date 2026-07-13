@echo off
setlocal

set "PWSH=C:\Program Files\PowerShell\7\pwsh.exe"
set "SCRIPT=%~dp0open-component-gallery.ps1"

if not exist "%PWSH%" (
  echo Cannot find PowerShell 7:
  echo %PWSH%
  pause
  exit /b 1
)

"%PWSH%" -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -PauseOnError
exit /b %ERRORLEVEL%
