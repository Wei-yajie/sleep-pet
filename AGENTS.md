# AGENTS.md

## Project

This repository is for **Sleep Pet**, an Android-first bedtime companion app.

Sleep Pet helps users reduce bedtime scrolling. During a user-configured sleep guard window, continued use of selected entertainment apps may trigger a gentle pet reminder. The pet can wait quietly, guide the user through a short bedtime conversation, help the user enter a low-stimulation sleep screen, and leave a small flower in the calendar the next morning.

This file defines the working rules for AI coding agents such as Codex.

Before implementing feature work, also read `sleep_pet_codex_issues.md` in the repository root. That file is the staged development roadmap for the Sleep Pet demo and production MVP, and its issue boundaries should guide implementation order and acceptance criteria.

---

## Persistent Project Context

These instructions are the persistent project rules for new Codex conversations opened in this repository. Treat them as active by default; the user should not need to repeat them in each new thread.

The canonical instruction file is `AGENTS.md`, and the canonical development plan is `sleep_pet_codex_issues.md`. Similarly named backup copies such as `AGENTS(2).md` or `sleep_pet_codex_issues(2).md` are not authoritative unless the user explicitly asks to inspect or restore them. Before feature work, identify the current staged issue from the canonical plan, stay inside its scope, and follow its acceptance criteria and required verification commands. If an issue touches character animation or character assets, also read `docs/character-animation-contract.md`.

The active workspace is:

```text
D:\personal\competition\sleep_pet
```

Use this repository as the first and primary search root. Prefer `rg`/`rg --files` from this directory before looking elsewhere. Do not perform broad searches of `C:\`, the user profile, or system directories unless the user explicitly asks, the task names a path outside the repository, or a required installed tool/SDK/configuration cannot be located from project-local evidence.

Downloads, generated files, build caches, temporary files, and tool outputs should stay inside this repository whenever the tool supports it. Prefer project-local locations such as `.gradle/`, `.tmp/`, `build/`, or other repository-contained paths. If a tool must read from or write to a non-project location, explain why and keep the access narrowly scoped.

---

## Current Delivery Target — Submission Demo

The current delivery target is a **presentation-ready Android demo** that shows the complete product value through a real, polished UI.

The demo must be installable, replayable, and understandable without external explanation. It must also be built on an architecture that can later replace demo platform adapters with real Android implementations.

### Required Demo Flow

```text
Choose a pet
→ Configure sleep guard start and end time
→ Configure reminder threshold
→ Select watched entertainment apps
→ Open a selected watched-app scene
→ Pet reminder appears automatically
→ Reminder minimizes into a quiet waiting pet
→ User opens bedtime chat
→ User completes a short chat path
→ User selects a sleep sound or silent mode
→ App enters dark sleep mode
→ On the next app open, a flower reward appears
→ Flower is visible in weekly and monthly calendars
→ Unlocked pet rewards are visible in the pet and yearly review
```

### What Must Be Real in the Demo

The following must be implemented as real product behavior, not placeholder screens:

- All user-facing UI and navigation.
- Pet selection.
- Sleep start and end time settings.
- Reminder threshold settings.
- Watched-app multi-selection.
- Local persistence of settings.
- Sleep window and night-date domain logic.
- Sleep guard decision logic.
- Pet reminder expanded, minimized, snoozed, and disabled-tonight behavior.
- All five local bedtime chat paths.
- Sleep audio selection UI and silent mode.
- Dark sleep mode.
- Night session persistence.
- Morning flower creation and duplicate prevention.
- Pet reward unlock rules.
- Weekly, monthly, and yearly review UI.
- Local persistence across app restart.

### What May Be Simulated Invisibly

Only platform-dependent conditions may be simulated in the submission demo:

- Current time being inside the configured sleep window.
- The current foreground app being a selected watched app.
- Continuous watched-app usage reaching the selected threshold.
- The next morning arriving.
- Cross-application system overlay behavior.

Simulation must remain invisible in the primary user flow.

Do not show prominent controls or labels such as:

- “体验睡眠守护”
- “开始模拟”
- “触发提醒”
- “模拟使用十分钟”
- “模拟第二天”
- Debug countdowns or accelerated timers

A reset or presentation-control entry may exist only in a low-emphasis developer section at the bottom of Settings.

### Demo Reliability Rules

The submission demo must:

- Work without waiting for the real clock time.
- Work without waiting 5, 10, or 15 real minutes.
- Work without Usage Access permission.
- Work without overlay permission.
- Work without network access.
- Work without a backend.
- Work after a clean install.
- Preserve generated settings and rewards after normal app restart.
- Allow demo data to be reset for repeated presentations.

The demo must not be implemented as a disposable prototype. Domain logic, repositories, UI state, and persisted models must remain usable when real Android platform integrations are added later.

---

## Product Scope

### Submission Demo Scope

Build the three complete product scenes:

1. **Configure sleep guard**
   - Choose pet.
   - Set sleep guard time.
   - Set reminder threshold.
   - Select watched apps.

2. **Bedtime reminder and companionship**
   - Simulated watched-app browsing.
   - Automatic pet reminder.
   - Quiet minimized waiting pet.
   - Snooze and disable tonight.
   - Short rule-based chat.
   - Audio selection.
   - Dark sleep mode.

3. **Morning reward and review**
   - Morning flower reward.
   - Automatic pet reward unlocks.
   - Pet screen.
   - Weekly, monthly, and yearly review.

### Future Production MVP Scope

After the submission demo is complete, replace demo platform adapters with:

- Real installed-app discovery.
- Usage Access permission flow.
- `UsageStatsManager` foreground-app detection.
- Real continuous-use tracking.
- Real `WindowManager` overlay.
- Foreground service orchestration.
- Notification fallback.
- Media3 production audio playback.
- Process and reboot recovery.
- Device and manufacturer compatibility work.

### Explicitly Out of Scope Unless a Future Issue Requests It

- iOS support.
- Generic bad-habit tracking.
- Community features.
- Social login.
- Cloud sync.
- Remote backend.
- AI chat API.
- Payments.
- Shop or virtual-goods economy.
- Spending or consuming flowers.
- Complex pet animation system.
- Full desktop-pet behavior.
- Analytics SDK.
- Advertising SDK.
- Medical, therapy, or diagnosis features.
- Strict lock-screen enforcement.
- Streak punishment.
- Scores, rankings, leaderboards, or failure rates.

---

## Product Principles

The app should feel like a gentle companion, not a supervisor.

Use warm, short, non-judgmental language.

Preferred tone:

- Gentle.
- Calm.
- Companion-like.
- Encouraging.
- Sleep-friendly.
- Non-punitive.

Avoid:

- Shame.
- Guilt.
- Threats.
- Punishment.
- Aggressive streak pressure.
- “You failed” language.
- Making the pet sad because the user kept scrolling.
- Infinite engagement loops at night.

Avoid user-facing phrases such as:

- “失败”
- “破戒”
- “你又……”
- “你怎么还……”
- “你输了”
- “坚持失败”
- “领取奖励”
- “还差几次” when used as pressure

Preferred phrases:

- “我陪你”
- “我们聊两句就睡”
- “今晚不用变完美，先休息就好”
- “现在闭眼就好，我们明天见”
- “做到啦。今天的小红花已经种下。”
- “陪你度过这些夜晚后，小猫戴上了新的睡帽。”
- “这个月，宠物也留下了一些安静的回忆。”

---

## Privacy Principles

Privacy is a core product requirement.

- Keep settings, app selections, sessions, rewards, and usage state local.
- Do not upload package usage data.
- Do not add analytics or advertising SDKs.
- Do not log package usage sequences.
- Do not collect more data than needed.
- Do not request permissions before explaining their purpose.
- Do not use scary or vague permission copy.
- Do not persist raw personal bedtime-chat input in the submission demo.

The demo may persist:

- Selected chat path.
- Chat flow completion state.
- Session timestamps.

The demo must not persist:

- Free-text worries.
- Personal reflections.
- Full conversation transcripts.

Future Usage Access explanation:

> 我只会在你设置的睡眠守护时间内，检查你是否正在使用你选择的 App。这些数据只用于判断是否触发睡前提醒，并保存在本机。你可以随时关闭。

Future overlay explanation:

> 为了让宠物在你睡前刷娱乐 App 时轻轻出现提醒，需要开启悬浮窗权限。它只会在你设置的睡眠守护时间内出现。

---

## Technical Stack

Use:

- Kotlin.
- Jetpack Compose.
- Compose Navigation.
- Room.
- DataStore.
- Coroutines and Flow.
- Media3 when real local audio playback is implemented.
- Repository pattern.
- Domain logic independent from Android APIs.
- Unit tests for domain rules.

Do not introduce new frameworks or major dependencies without a clear reason.

If a dependency is needed:

1. Explain why it is needed.
2. Prefer stable, widely used Android libraries.
3. Keep it small and focused.
4. Avoid adding dependencies for trivial utilities.

Do not download or commit audio, font, illustration, or icon assets with unclear licenses.

All tool downloads and generated cache files must default to the project folder, not a global user directory or system drive. For Gradle and Android work, prefer project-local or project-scoped locations such as `.gradle/`, `.tmp/`, or another repository-contained cache directory unless a specific tool cannot function that way. If a command would download files outside the project folder, explicitly set the relevant cache/output environment variables first or explain why an exception is required.

On this Windows machine, default to PowerShell 7 (`C:\Program Files\PowerShell\7\pwsh.exe`) for project scripts and local verification. Avoid Windows PowerShell 5 unless a tool explicitly requires it.

### Persistent Windows Build and Review Environment

Codex desktop updates may launch a process without inherited Windows variables, including `JAVA_HOME`, `ComSpec`, `LOCALAPPDATA`, or `ProgramFiles`. Do not treat the missing process variables as proof that Java is uninstalled, do not repeatedly search the whole system drive, and do not patch a single shell session as the final fix.

For every Windows Gradle build in this repository, use the checked-in PowerShell bootstrap instead of invoking `gradlew.bat` directly:

```powershell
.\gradlew.ps1 :app:assembleDebug
.\gradlew.ps1 :app:testDebugUnitTest
.\gradlew.ps1 :app:lintDebug
.\gradlew.ps1 :app:assembleRelease
```

`gradlew.ps1` must remain the canonical Windows build entry. It discovers JDK/SDK configuration from the current process, user-level environment, `local.properties`, and the configured project toolchain; validates JDK 17 or newer; restores required Windows process variables; and keeps Gradle/temp data project-local.

The desktop `Sleep Pet Component Gallery` shortcut must be created or repaired through:

```powershell
.\tools\android-review\repair-workstation.ps1
```

Do not hand-edit the shortcut or duplicate its JDK/SDK configuration. The component launcher must use the same toolchain bootstrap, rebuild the current Debug APK, and retain its offline-emulator cold-boot recovery. Every ADB call in the review launcher must use the shared bounded-time wrapper; a hung ADB command must never block the cold-boot recovery loop. When it fails, inspect `.tmp/android-review.log`, `.tmp/emulator-stdout.log`, and `.tmp/emulator-stderr.log` before changing code.

---

## Architecture Principles

### Recommended Package Layout

```text
app/src/main/java/com/sleeppet/
  app/
    AppContainer.kt
    AppExperienceMode.kt
    navigation/
  core/
    time/
    common/
    audio/
  domain/
    model/
    repository/
    platform/
    sleepguard/
    overlay/
    chat/
    flower/
    pet/
  data/
    db/
    dao/
    entity/
    mapper/
    repository/
    datastore/
  demo/
    time/
    apps/
    reminder/
    audio/
    seed/
  platform/
    usage/
    apps/
    overlay/
    permissions/
    audio/
  services/
    sleepguard/
  ui/
    setup/
    watchedapps/
    simulatedapp/
    reminder/
    chat/
    audio/
    sleepmode/
    pet/
    review/
    settings/
    components/
```

### Dependency Direction

Use this direction:

```text
ui -> domain use cases and domain models
services -> domain use cases

data implementations -> domain repository interfaces
platform implementations -> domain platform interfaces
demo implementations -> domain platform interfaces

domain -> Kotlin/JDK APIs only
```

The domain layer must not depend on:

- `Context`
- `Activity`
- `Service`
- `PackageManager`
- `UsageStatsManager`
- `WindowManager`
- Compose classes
- Room annotations

Repository and platform abstraction interfaces required by domain use cases belong under `domain/`.

Android and demo implementations belong under `platform/`, `data/`, or `demo/`.

Avoid circular dependencies.

Do not let UI screens directly call Android platform APIs.

---

## Replaceable Platform Interfaces

Define stable abstractions early so the demo can evolve into the production MVP.

```kotlin
interface AppClock {
    fun now(): Instant
    fun zoneId(): ZoneId
}

interface ForegroundAppReader {
    suspend fun currentForegroundAppId(): String?
}

interface InstalledAppReader {
    suspend fun loadSelectableApps(): List<SelectableApp>
}

interface PetReminderPresenter {
    fun showExpanded(model: PetReminderModel)
    fun showMinimized(model: MinimizedPetModel)
    fun hide()
}

interface SleepAudioPlayer {
    suspend fun play(sound: SleepSound)
    suspend fun stop()
}
```

Expected implementations:

```text
DemoAppClock
AndroidAppClock

DemoForegroundAppReader
AndroidUsageStatsForegroundAppReader

DemoInstalledAppReader
AndroidInstalledAppReader

InAppPetReminderPresenter
AndroidOverlayPetReminderPresenter

DemoSleepAudioPlayer
Media3SleepAudioPlayer
```

Use an application-level mode or dependency configuration:

```kotlin
enum class AppExperienceMode {
    DEMO,
    PRODUCTION
}
```

Domain and screen code must not branch repeatedly on `AppExperienceMode`. Select implementations in the application container or dependency graph.

---

## UI Authenticity Rules

The submission demo UI must look and behave like the product, not a developer test harness.

Do not create a prominent intermediate Home status card that merely repeats configuration such as:

- Sleep guard starts at 23:00.
- Reminder threshold is 10 minutes.
- Four apps are selected.

These values belong in setup and Settings. The primary demo should move directly from completed setup into the watched-app scenario.

Do not create empty placeholder screens that describe future functionality.

Use:

- Dark, low-stimulation backgrounds.
- Clear hierarchy.
- Large touch targets.
- Short copy.
- Gentle spacing.
- Consistent pet artwork.
- Real weekly, monthly, and yearly calendar layouts.

Avoid:

- Debug labels.
- Strong alert colors at night.
- Confetti.
- Infinite feeds inside Sleep Pet itself.
- Recommendation carousels.
- Video content in Sleep Pet.
- Attention-seeking pet animation.

---

## Core Domain Semantics

### Sleep Window

Sleep guard start and end times are minutes from midnight.

Use a start-inclusive, end-exclusive interval:

```text
[start, end)
```

For 23:00–07:00:

- 23:00 is inside.
- 06:59 is inside.
- 07:00 is outside.

Sleep windows may cross midnight.

Start and end values must not be equal in the submission demo.

Use the device or configured `ZoneId` for local date calculations. Store event timestamps as `Instant`.

### Night Date

For a 23:00–07:00 window:

- 2026-07-09 23:30 belongs to `nightDate` 2026-07-09.
- 2026-07-10 01:30 belongs to `nightDate` 2026-07-09.
- 2026-07-10 08:00 is outside the window.

### Continuous Watched-App Usage

The trigger condition is:

```text
inside sleep window
AND foreground app is selected
AND continuous watched-app usage reaches threshold
AND not snoozed
AND not disabled for current nightDate
AND automatic reminder count is below nightly maximum
```

Switching directly from one selected watched app to another selected watched app continues the same watched-app session.

Switching to a non-watched app resets continuous watched usage.

For the demo, an unknown foreground state may reset usage to keep behavior deterministic.

Use typed decision reasons, not arbitrary strings.

```kotlin
enum class SleepGuardDecisionReason {
    OUTSIDE_WINDOW,
    NO_FOREGROUND_APP,
    APP_NOT_WATCHED,
    BELOW_THRESHOLD,
    SNOOZED,
    DISABLED_TONIGHT,
    MAX_REMINDERS_REACHED,
    TRIGGER
}
```

### Overlay UI State vs Runtime State

Do not mix visual overlay state with sleep guard runtime state.

```kotlin
sealed interface OverlayUiState {
    data object Hidden : OverlayUiState
    data object Expanded : OverlayUiState
    data object Minimized : OverlayUiState
}
```

```kotlin
data class SleepGuardRuntimeState(
    val nightDate: LocalDate?,
    val watchedUsageStartedAt: Instant?,
    val snoozedUntil: Instant?,
    val disabledNightDate: LocalDate?,
    val automaticReminderCount: Int,
    val lastAutomaticReminderAt: Instant?
)
```

Snoozed and disabled-tonight are runtime conditions. Their visible overlay state is normally `Hidden`.

---

## Scene 1 — Configure Sleep Guard

### Pet Selection

Support:

- CAT
- DOG
- JELLYFISH

The selected pet must remain consistent across reminder, chat, sleep mode, morning reward, pet screen, and reviews.

### Sleep Time

Use:

> 你希望我在什么时间陪你少刷一会儿？

Fields:

- Start time.
- End time.

### Reminder Threshold

Use:

> 连续刷多久后，需要我来找你？

Options:

- 5 minutes.
- 10 minutes.
- 15 minutes.

### Watched Apps

Use:

> 哪些 App 容易让你睡前停不下来？

Demo examples may include:

- 抖音
- 小红书
- 哔哩哔哩
- YouTube
- Instagram
- 游戏

Requirements:

- Multi-select.
- No default select-all.
- At least one selected app before continuing.
- Selection persisted locally.
- Completion action: “开启睡眠守护”.

After setup, enter a selected simulated watched-app scene directly. Do not insert a redundant “experience sleep guard” page.

---

## Scene 2 — Reminder, Waiting, Chat, and Sleep

### Simulated Watched-App Scene

The scene should look like a plausible, generic entertainment app with scrollable content cards.

It must not display simulation or debug information.

The reminder must be triggered by the real sleep guard domain engine using demo adapters, not by direct screen navigation.

### Expanded Reminder

Copy:

> 已经很晚啦。  
> 要不要和我聊两句就睡？

Actions:

- 和我聊聊
- 5分钟后提醒
- 今晚不提醒

A single gentle yawn may play when the expanded reminder first appears. Do not loop it.

### Minimized Waiting Pet

After five seconds without interaction:

- Collapse to a quiet pet.
- Keep one waiting pose for the night.
- Do not rotate copy.
- Do not rotate poses.
- Do not blink aggressively.
- Do not pulse strongly.
- Do not repeatedly speak.
- Do not become sad because the user kept scrolling.

Eligible waiting poses:

- Sitting and waiting.
- Leaning on a pillow.
- Waiting under a blanket.
- Resting quietly at the edge of the screen.

Tapping the minimized pet expands it without increasing the automatic reminder count.

Leaving the watched app hides the minimized pet.

### Snooze

“5分钟后提醒” must:

- Hide the reminder.
- Save `snoozedUntil`.
- Re-evaluate all trigger conditions after snooze expiration.

The demo may accelerate snooze time invisibly.

### Disable Tonight

“今晚不提醒” must:

- Hide the reminder.
- Disable automatic reminders for the current `nightDate`.
- Reset automatically for the next sleep night.

### Rule-Based Chat

Entry question:

> 你现在不想睡，是因为什么呢？

Choices:

- 我有点焦虑
- 我想逃避明天
- 今天太累了
- 想聊点开心的
- 我只是停不下来

Rules:

- Implement all five paths.
- End each path within 3–5 turns.
- Allow one short user input where relevant.
- Do not allow infinite continuation.
- Always lead toward audio selection and sleep.
- Do not persist raw free text.

The “停不下来” path may contain a ten-second countdown.

### Sleep Audio

Display:

- 雨声
- 白噪音
- 海浪
- 宠物晚安
- 安静模式

For the submission demo:

- Silent mode must work.
- At least one licensed or project-owned local sound should work if an asset is available.
- Do not download unapproved third-party audio.

### Sleep Mode

Display only:

> 现在闭眼就好，  
> 我们明天见。

Requirements:

- Dark background.
- Text fades after about ten seconds.
- Optional low-emphasis “停止声音” action.
- No calendar.
- No flower reward.
- No recommendations.
- No further chat.
- No new engagement loop.

Use a sleeping pet pose such as:

- Curled up sleeping.
- Sleeping with a flower.
- Sleeping against a pillow.

Entering Sleep Mode marks the bedtime flow as completed. It does not claim the user actually slept.

---

## Scene 3 — Morning Flower, Pet Growth, and Review

### Morning Reward

On the next eligible app open after a completed session, show once:

> 做到啦。  
> 今天的小红花已经种下。

Create one `FlowerDay` for the session `nightDate`.

Requirements:

- One flower maximum per date.
- Duplicate sessions must not duplicate flowers.
- Reward card shown once.
- Flower remains after app restart.

### Flower Meaning

A flower is a completion record and companionship milestone.

Flowers are not currency.

Do not:

- Spend flowers.
- Exchange flowers.
- Price rewards in flowers.
- Add a shop.
- Remove flowers.

### Pet Reward Unlocks

Use cumulative flowers to automatically unlock pet changes.

Submission demo milestones:

| Flower count | Unlock | Primary use |
|---:|---|---|
| 0 | Sitting and waiting | Watched-app waiting state |
| 3 | Sleep hat | Main pet appearance |
| 5 | Pillow waiting pose | Watched-app waiting state |
| 7 | Sleeping with a flower | Sleep Mode |

The demo may seed two historical flowers so the newly earned third flower unlocks the sleep hat during the presentation.

Unlock copy should describe relationship growth, for example:

> 陪你度过这些夜晚后，小猫戴上了新的睡帽。

Do not use claim-button or shop language.

### Reward Categories for Future Expansion

- Pet clothing: sleep hat, star pajamas, blanket, moon hairpin.
- Waiting poses: pillow, blanket, screen-edge resting.
- One-time reminder gestures: gentle yawn, slow blink.
- Sleeping poses: curled, flower hug, blanket sleep.
- Pet room details: night light, pillow, flower vase, small bed.
- New short bedtime lines.

Do not unlock loops that encourage continued nighttime interaction.

---

## Review UI Rules

Use a review screen with:

```text
[周回顾] [月回顾] [年回顾]
```

### Weekly Review

- Display seven real date cells.
- Show weekday and date.
- Place one small flower at the bottom-right when a `FlowerDay` exists.
- Support previous week, next week, and current week.
- Use a subtle current-date indicator.
- Leave empty dates neutral.

### Monthly Review

- Use a standard seven-column calendar grid.
- Put the day number near the top-left.
- Put one small flower at the bottom-right when completed.
- Support previous month, next month, and current month.
- Dates outside the selected month may be visually reduced.
- Newly created flowers must appear immediately.

The monthly header may show the representative pet change for that month, for example:

> 这个月，小猫戴上了睡帽。  
> 它已经陪你度过了一些安静的夜晚。

Do not present the flower count as a score.

### Yearly Review

- Display twelve month cells.
- Each month cell shows the month name.
- Show the representative pet reward or pet appearance unlocked during that month.
- Do not show flower totals.
- Do not show completion percentages.
- Do not show missed days.
- Do not show failure or lock icons.
- Tapping a month opens that month in monthly review.

If no new reward was unlocked in a month, show a neutral pet memory or ordinary pet appearance rather than a negative empty state.

The yearly review should communicate:

> 这一年，宠物怎样一步步陪我度过夜晚。

---

## Data Model Principles

Use domain models separate from Room entities.

Suggested domain models:

```kotlin
data class UserSettings(
    val petType: PetType,
    val sleepStartMinute: Int,
    val sleepEndMinute: Int,
    val reminderThresholdMinutes: Int,
    val setupCompleted: Boolean
)
```

```kotlin
data class WatchedApp(
    val id: String,
    val displayName: String,
    val iconKey: String,
    val isSelected: Boolean
)
```

```kotlin
data class NightSession(
    val id: String,
    val nightDate: LocalDate,
    val startedAt: Instant,
    val completedAt: Instant?,
    val chatPath: ChatPath?,
    val status: NightSessionStatus
)
```

```kotlin
data class FlowerDay(
    val date: LocalDate,
    val sessionId: String
)
```

```kotlin
enum class PetRewardType {
    SLEEP_HAT,
    PILLOW_WAITING_POSE,
    BLANKET_WAITING_POSE,
    CURLED_SLEEPING_POSE,
    FLOWER_SLEEPING_POSE,
    NIGHT_LIGHT
}
```

```kotlin
data class PetRewardUnlock(
    val rewardType: PetRewardType,
    val requiredFlowerCount: Int,
    val unlockedAt: Instant?
)
```

Use unique constraints for:

- Watched app ID.
- Night session ID.
- Flower date.
- Pet reward type.

Do not store a `NONE` flower row. No database row means no flower.

Do not store app icon URIs for installed apps as long-lived truth. Future Android implementations should load icons by package name and use a fallback icon.

---

## Persistence Responsibilities

Use DataStore for lightweight settings and runtime state:

- Selected pet.
- Sleep start and end time.
- Reminder threshold.
- Setup completed.
- Current demo progression if needed.
- Sleep guard runtime state.

Use Room for durable records:

- Selected watched apps when appropriate.
- Night sessions.
- Flower days.
- Pet reward unlocks.
- Optional review memories.

The UI must observe repository state through `Flow` where practical.

---

## Compose UI Guidelines

- Keep Composables focused on presentation and event wiring.
- Put business rules in domain classes or use cases.
- Use state holders or ViewModels for screen state.
- Use stable keys in lists and calendar grids.
- Avoid calculating calendar ranges repeatedly inside item Composables.
- Keep calendar cell dimensions consistent.
- Ensure flowers are always aligned to the bottom-right.
- Provide content descriptions for pet and flower visuals where useful.
- Respect back navigation and process recreation where practical.

---

## Testing Principles

Testing is required for domain logic.

At minimum, cover:

- Sleep window crossing midnight.
- Exact start boundary.
- Exact end boundary.
- Invalid equal start and end.
- Night-date attribution.
- Watched app below threshold.
- Watched app reaches threshold.
- Switching between watched apps.
- Switching to non-watched app.
- Snooze active and expired.
- Disable tonight current night and next night reset.
- Maximum automatic reminders.
- Minimized pet tap not increasing automatic reminder count.
- Automatic re-expansion increasing reminder count.
- Flower creation.
- Duplicate flower prevention.
- Incomplete session not creating a flower.
- Pet reward unlock thresholds.
- Reward unlock idempotency.
- Weekly, monthly, and yearly date-range generation.
- Month-to-month and year boundary navigation.
- All five chat paths terminating.

Use:

- Fake clock.
- Fake foreground-app reader.
- Fake repositories.
- Deterministic coroutine test dispatchers.

Do not use real sleeps or real timers in unit tests.

---

## Code Organization and Change Rules

### Keep Files Focused

- UI files: composition and event wiring.
- Domain files: business rules.
- Repositories: data access.
- Demo/platform files: external behavior adapters.
- Services: orchestration only.

Avoid God classes.

### Prefer Small, Reviewable Changes

- Change only files relevant to the issue.
- Do not reformat the whole project.
- Do not perform unrelated architecture rewrites.
- Do not mix large refactors with small features.
- Preserve working behavior unless the issue explicitly changes it.

### Before Editing

1. Read this file.
2. Read the current issue.
3. Inspect existing project patterns.
4. Identify the smallest set of files needed.
5. Reuse existing abstractions where appropriate.

### After Editing

1. Run relevant build and tests.
2. Add or update domain tests.
3. Check user-facing copy.
4. Check the primary demo flow remains reachable.
5. Report exact verification results.

### UI Change Acceptance

If a change adds, edits, or generates any user-facing UI, navigation, layout,
Compose component, visual state, animation, or UI asset, the task is not
complete after compilation alone. After the relevant build and test commands:

1. Open the current app build with the checked-in Android review launcher.
2. Manually inspect the changed screen and the primary flow around it.
3. Keep the app available for user acceptance and report the exact launcher
   command and manual QA result.

Use the existing launchers instead of creating ad-hoc commands:

```powershell
.\tools\android-review\open-main-flow.ps1
.\tools\android-review\open-component-gallery.ps1
```

Use `open-main-flow.ps1` for product-flow changes and
`open-component-gallery.ps1` for reusable component changes. If the launcher
cannot open the app, inspect the documented `.tmp/` logs and report the
environment blocker; do not claim UI work is complete based only on build
success.

---

## Required Verification Commands

Before reporting a code issue as complete, run the relevant commands:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

When resources, Manifest, permissions, or significant Compose UI change, also run:

```bash
./gradlew :app:lintDebug
```

Before submission, also run the release build configured by the project, for example:

```bash
./gradlew :app:assembleRelease
```

If a command cannot run:

- Do not claim it passed.
- Report the exact command attempted.
- Report the relevant error summary.
- Distinguish environment failures from code failures.

An implementation issue is not complete if the project does not compile, unless the issue is documentation-only and explicitly says so.

---

## Codex Final Response Format

For each completed issue, report:

1. Summary.
2. Files changed.
3. Important implementation decisions.
4. Tests added or updated.
5. Commands run and exact results.
6. Manual QA steps.
7. Known limitations.
8. Which future production adapter remains to be implemented, if relevant.

Do not say “done” without verification details.

---

## Submission Demo Success Criteria

The submission demo is successful when a new user can complete this flow in a few minutes:

1. Choose a pet.
2. Set sleep guard start and end times.
3. Choose a reminder threshold.
4. Select watched apps.
5. Enter a selected watched-app scene.
6. Receive an automatic pet reminder without visible demo controls.
7. See the reminder minimize into a quiet waiting pet.
8. Reopen the pet and start chat.
9. Complete any of the five chat paths.
10. Choose a sound or silent mode.
11. Enter dark sleep mode.
12. Reopen the app in the next-morning state.
13. Receive one flower for the correct `nightDate`.
14. Unlock the sleep hat when the seeded milestone is reached.
15. See the flower in weekly and monthly review.
16. See the representative pet reward in yearly review.
17. Change settings and run the flow again.
18. Restart the app without losing durable state.

The experience must show that Sleep Pet is about gentle companionship, not supervision, punishment, or reward shopping.
