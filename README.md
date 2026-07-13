# Sleep Pet

Sleep Pet is an Android-first bedtime companion app. The current target is a submission demo that will guide a user from sleep guard setup through bedtime companionship, sleep mode, morning flowers, and calendar reviews.

This repository currently contains the D00 Android baseline: Kotlin, Jetpack Compose, Compose Navigation, a dark sleep-friendly theme, and a non-empty launch screen. Product features begin in the later roadmap issues in `sleep_pet_codex_issues.md`.

## Build Requirements

- JDK 17.
- Android SDK with API 35.
- PowerShell 7 on Windows. This workspace uses `C:\Program Files\PowerShell\7\pwsh.exe` for local Android review scripts.
- Network access for the first Gradle/Maven dependency download.

For this workspace, the Android SDK is available at:

```text
D:\codex\work\android\sdk
```

Create a local, untracked `local.properties` when building outside Android Studio:

```properties
sdk.dir=D\:\\codex\\work\\android\\sdk
```

## Windows environment bootstrap

Codex desktop updates may start a process without inherited Windows variables such as `JAVA_HOME`, `ComSpec`, or `LOCALAPPDATA`. Do not repair that condition manually for each build. Use the repository PowerShell wrapper, which discovers and validates JDK 17 and the Android SDK, restores the required process environment, and keeps Gradle caches inside the repository:

```powershell
.\gradlew.ps1 :app:assembleDebug
```

To persist the user-level Java/SDK variables and recreate the desktop component-gallery shortcut, run the idempotent repair command once whenever the workstation paths actually change:

```powershell
.\tools\android-review\repair-workstation.ps1
```

See `docs/DEVELOPMENT_ENVIRONMENT.md` for the failure model and diagnostics.

## Verification

Run:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

On Windows, use PowerShell 7 and the self-bootstrapping wrapper:

```powershell
.\gradlew.ps1 :app:assembleDebug
.\gradlew.ps1 :app:testDebugUnitTest
.\gradlew.ps1 :app:lintDebug
.\gradlew.ps1 :app:assembleRelease
```

The desktop shortcut `Sleep Pet Component Gallery` should launch through PowerShell 7 and runs:

```powershell
tools\android-review\open-component-gallery.ps1
```

That script validates the toolchain, bounds every ADB call, restarts an unresponsive ADB bridge, recovers an offline emulator with one non-destructive cold boot, rebuilds the debug APK, installs it over the emulator copy, force-stops the old app process, and opens the component gallery so the shortcut shows the latest local changes. Its log is `.tmp/android-review.log`; emulator output is captured in `.tmp/emulator-stdout.log` and `.tmp/emulator-stderr.log`.

## Manual QA

1. Install the Debug APK on an emulator or Android device.
2. Open Sleep Pet.
3. Confirm the launch screen is visible and uses the dark, low-stimulation visual style.
4. Confirm there is no crash or blank screen.
5. Confirm the system back button exits normally.
