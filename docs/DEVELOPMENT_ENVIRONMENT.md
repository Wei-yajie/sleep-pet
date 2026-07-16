# Sleep Pet development environment

## Stable Windows entry points

Use PowerShell 7 for all repository scripts.

```powershell
.\gradlew.ps1 :app:assembleDebug
.\gradlew.ps1 :app:testDebugUnitTest
.\gradlew.ps1 :app:lintDebug
.\gradlew.ps1 :app:assembleRelease
```

Use this idempotent command to persist the detected user-level Java/Android SDK paths and recreate the desktop component-gallery shortcut:

```powershell
.\tools\android-review\repair-workstation.ps1
```

## Why `gradlew.ps1` exists

The Windows Gradle wrapper normally depends on environment inherited by its parent process. A Codex desktop update can start a process with valid user-level configuration omitted from the process environment. In the observed failure, the JDK remained installed and the registry still contained `JAVA_HOME`, while the Codex process had empty `JAVA_HOME`, `ComSpec`, `LOCALAPPDATA`, and `ProgramFiles` values. Direct `gradlew.bat` calls therefore either reported no Java or could not start the batch file at all.

`gradlew.ps1` makes the build independent from that inherited state. It:

- Resolves JDK 17+ from process state, user-level state, or the configured Android toolchain.
- Resolves the Android SDK from process/user state, `local.properties`, or the configured toolchain.
- Validates `java.exe` before Gradle starts.
- Restores the Windows variables needed to execute batch/native tools.
- Sets `GRADLE_USER_HOME`, `TEMP`, and `TMP` to repository-local directories.

Do not replace this with a session-only `$env:JAVA_HOME = ...` workaround.

## Component gallery shortcut

`Sleep Pet Component Gallery` launches `tools/android-review/open-component-gallery.ps1`. The launcher:

1. Uses the same toolchain bootstrap as Gradle.
2. Runs every device ADB command with a fixed timeout and the explicit target `emulator-5556`.
3. Starts or reconnects only the dedicated `SleepPet_Pixel_6_API_35` emulator on port `5556`.
4. Detects a persistent offline or orphaned emulator and retries once with `-no-snapshot-load`.
5. Builds and installs the latest Debug APK.
6. Force-stops the old app process and opens `ComponentGalleryActivity`.

The cold-boot retry does not wipe emulator data. It only bypasses a stale Quick Boot snapshot for that launch.
The AVD and Android user data are stored under `.android-review/` in this repository. The launcher never adopts another project's emulator and never terminates or replaces the shared ADB server. If shared ADB is unresponsive, the command fails with an explicit maintenance error.

`tools/android-review/open-main-flow.ps1` builds and installs the Debug APK, then opens `MainActivity`, which is the product's normal onboarding and demo flow. It does not add a component launcher to the emulator. Use the Windows desktop `Sleep Pet Component Gallery` shortcut only for the D01 visual component review; it intentionally opens the debug-only `ComponentGalleryActivity`.

## Diagnostics

- Orchestration and Gradle/install output: `.tmp/android-review.log`
- Emulator stdout: `.tmp/emulator-stdout.log`
- Emulator stderr: `.tmp/emulator-stderr.log`

If tool locations genuinely move, update `local.properties` and rerun `repair-workstation.ps1`. Do not hard-code a new path into the desktop shortcut.
