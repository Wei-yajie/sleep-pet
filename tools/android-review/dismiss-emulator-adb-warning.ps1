param(
    [int] $Attempts = 10,
    [int] $RetryDelayMilliseconds = 250
)

$ErrorActionPreference = "Stop"

if (-not ("SleepPetReviewAdbWarningTools" -as [type])) {
    Add-Type @"
using System;
using System.Text;
using System.Runtime.InteropServices;

public static class SleepPetReviewAdbWarningTools {
    public delegate bool EnumWindowsProc(IntPtr hWnd, IntPtr lParam);

    [DllImport("user32.dll")]
    public static extern bool EnumWindows(EnumWindowsProc lpEnumFunc, IntPtr lParam);

    [DllImport("user32.dll")]
    public static extern bool IsWindowVisible(IntPtr hWnd);

    [DllImport("user32.dll")]
    public static extern int GetWindowText(IntPtr hWnd, StringBuilder lpString, int nMaxCount);

    [DllImport("user32.dll")]
    public static extern int GetWindowTextLength(IntPtr hWnd);

    [DllImport("user32.dll")]
    public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
}
"@
}

$attemptCount = [Math]::Max(1, $Attempts)
$retryDelay = [Math]::Max(0, $RetryDelayMilliseconds)
$WM_CLOSE = 0x0010

for ($attempt = 0; $attempt -lt $attemptCount; $attempt++) {
    $target = [IntPtr]::Zero

    [SleepPetReviewAdbWarningTools]::EnumWindows({
        param($hWnd, $lParam)

        if (-not [SleepPetReviewAdbWarningTools]::IsWindowVisible($hWnd)) {
            return $true
        }

        $length = [SleepPetReviewAdbWarningTools]::GetWindowTextLength($hWnd)
        if ($length -le 0) {
            return $true
        }

        $title = New-Object System.Text.StringBuilder ($length + 1)
        [void][SleepPetReviewAdbWarningTools]::GetWindowText($hWnd, $title, $title.Capacity)

        if ($title.ToString() -eq "Detected ADB") {
            $script:target = $hWnd
            return $false
        }

        return $true
    }, [IntPtr]::Zero) | Out-Null

    if ($target -ne [IntPtr]::Zero) {
        [void][SleepPetReviewAdbWarningTools]::PostMessage($target, $WM_CLOSE, [IntPtr]::Zero, [IntPtr]::Zero)
        Write-Output "Closed emulator ADB warning."
        return
    }

    if ($retryDelay -gt 0) {
        Start-Sleep -Milliseconds $retryDelay
    }
}
