param(
    [string] $TitlePattern = "Android Emulator - SleepPet_Pixel_6_API_35*",
    [int] $Attempts = 20,
    [int] $RetryDelayMilliseconds = 500,
    [int] $PreferredWidth = 600
)

$ErrorActionPreference = "Stop"

Add-Type -AssemblyName System.Windows.Forms

if (-not ("SleepPetReviewWindowTools" -as [type])) {
    Add-Type @"
using System;
using System.Text;
using System.Runtime.InteropServices;

public static class SleepPetReviewWindowTools {
    public delegate bool EnumWindowsProc(IntPtr hWnd, IntPtr lParam);

    [DllImport("user32.dll")]
    public static extern bool EnumWindows(EnumWindowsProc lpEnumFunc, IntPtr lParam);

    [DllImport("user32.dll")]
    public static extern bool IsWindowVisible(IntPtr hWnd);

    [DllImport("user32.dll")]
    public static extern int GetWindowText(IntPtr hWnd, StringBuilder lpString, int nMaxCount);

    [DllImport("user32.dll")]
    public static extern int GetWindowTextLength(IntPtr hWnd);

    [StructLayout(LayoutKind.Sequential)]
    public struct RECT {
        public int Left;
        public int Top;
        public int Right;
        public int Bottom;
    }

    [DllImport("user32.dll")]
    public static extern bool GetWindowRect(IntPtr hWnd, out RECT lpRect);

    [DllImport("user32.dll")]
    public static extern bool SetWindowPos(IntPtr hWnd, IntPtr hWndInsertAfter, int X, int Y, int cx, int cy, uint uFlags);
}
"@
}

$attemptCount = [Math]::Max(1, $Attempts)
$retryDelay = [Math]::Max(0, $RetryDelayMilliseconds)
$target = [IntPtr]::Zero

for ($attempt = 0; $attempt -lt $attemptCount -and $target -eq [IntPtr]::Zero; $attempt++) {
    [SleepPetReviewWindowTools]::EnumWindows({
        param($hWnd, $lParam)

        if (-not [SleepPetReviewWindowTools]::IsWindowVisible($hWnd)) {
            return $true
        }

        $length = [SleepPetReviewWindowTools]::GetWindowTextLength($hWnd)
        if ($length -le 0) {
            return $true
        }

        $title = New-Object System.Text.StringBuilder ($length + 1)
        [void][SleepPetReviewWindowTools]::GetWindowText($hWnd, $title, $title.Capacity)

        if ($title.ToString() -like $TitlePattern) {
            $script:target = $hWnd
            return $false
        }

        return $true
    }, [IntPtr]::Zero) | Out-Null

    if ($target -eq [IntPtr]::Zero -and $retryDelay -gt 0) {
        Start-Sleep -Milliseconds $retryDelay
    }
}

if ($target -eq [IntPtr]::Zero) {
    Write-Output "Emulator window was not found."
    return
}

$rect = New-Object SleepPetReviewWindowTools+RECT
[void][SleepPetReviewWindowTools]::GetWindowRect($target, [ref]$rect)

$currentWidth = [Math]::Max(360, $rect.Right - $rect.Left)
$currentHeight = [Math]::Max(720, $rect.Bottom - $rect.Top)
$workArea = [System.Windows.Forms.Screen]::PrimaryScreen.WorkingArea

$maxWidth = [Math]::Max(1, [Math]::Min(620, $workArea.Width - 40))
$maxHeight = [Math]::Max(1, $workArea.Height - 80)
$targetWidth = [Math]::Max(1, [Math]::Min($PreferredWidth, $maxWidth))
$fitScale = [Math]::Min($maxWidth / [double]$currentWidth, $maxHeight / [double]$currentHeight)
$targetScale = [Math]::Max(1.0, $targetWidth / [double]$currentWidth)
$scale = [Math]::Min($fitScale, $targetScale)

$newWidth = [Math]::Max(1, [int]($currentWidth * $scale))
$newHeight = [Math]::Max(1, [int]($currentHeight * $scale))
$x = $workArea.Left + [int](($workArea.Width - $newWidth) / 2)
$y = $workArea.Top + [int](($workArea.Height - $newHeight) / 2)

$SWP_NOZORDER = 0x0004
$SWP_SHOWWINDOW = 0x0040
[void][SleepPetReviewWindowTools]::SetWindowPos($target, [IntPtr]::Zero, $x, $y, $newWidth, $newHeight, $SWP_NOZORDER -bor $SWP_SHOWWINDOW)

Write-Output "Centered emulator window at x=$x y=$y width=$newWidth height=$newHeight."
