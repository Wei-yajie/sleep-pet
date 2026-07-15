# Sleep Pet Android — Codex 开发任务清单

这是本仓库固定的 Codex 开发计划入口。新开的 Codex 对话应先遵循根目录 `AGENTS.md`，再按本文件的阶段、Issue 边界、验收标准和验证命令推进，不需要用户在每个对话中重复说明开发顺序。

这份清单分成两个阶段：

- **Phase A：Submission Demo** — 先完成一个可安装、可提交、可完整体验的作品 Demo。
- **Phase B：Production MVP** — 在同一架构上逐步替换真实 Android 系统能力，并继续细化产品。

所有任务都必须遵循仓库根目录的 `AGENTS.md`。

---

# 总体产品闭环

```text
选择宠物
→ 设置睡眠守护时间
→ 设置提醒阈值
→ 选择 Watch App
→ 使用 Watch App
→ 宠物提醒
→ 宠物安静等待
→ 睡前聊天
→ 声音选择
→ 暗屏睡眠
→ 第二天小红花
→ 解锁宠物装扮或陪伴姿态
→ 周/月/年回顾
```

Demo 的 UI、交互、数据和领域逻辑必须真实。

Phase A 仅允许在底层隐藏模拟：

- 当前时间；
- 当前前台 App；
- 连续使用时长；
- 第二天到来；
- 跨其他真实 App 的系统悬浮窗。

这些模拟必须通过可替换接口实现，后续 Phase B 不得重写核心 UI 和 Domain。

---

# Phase A — Submission Demo

## 推荐开发顺序

```text
D00 Project bootstrap and build verification
D01 Design system and reusable pet components
D02 Local data foundation and app container
D03 Sleep guard setup flow
D04 Simulated watched-app scene and domain engine
D05 Pet reminder and quiet waiting states
D06 Rule-based chat, audio selection, and sleep mode
D07 Morning flower and pet reward unlocks
D08 Weekly, monthly, and yearly review
D09 Pet screen, settings, and demo reset
D10 End-to-end polish, accessibility, and submission QA
```

---

# D00 — 初始化可构建 Android 项目

**Title:** Bootstrap the Android submission demo  
**Labels:** `demo`, `setup`, `android`, `compose`  
**Depends on:** none

## Goal

建立稳定的 Android 项目和验证基线，确保之后每个 Issue 都在可构建项目上增量开发。

## Scope

- Kotlin Android App。
- Jetpack Compose。
- Compose Navigation。
- 基础暗色主题。
- Debug 和 Release build type。
- 初始包结构。
- 单元测试目录。
- 根目录 `README.md` 简述产品和构建方法。

## Out of Scope

- 业务页面。
- UsageStats。
- Overlay Service。
- 后台监测。

## Acceptance Criteria

- [ ] 项目可在 Android Studio 打开。
- [ ] App 启动后显示一个非空的基础界面。
- [ ] Compose Navigation 可运行。
- [ ] 包结构符合 `AGENTS.md`。
- [ ] 没有不必要的大型依赖。
- [ ] Debug APK 构建成功。
- [ ] 基础单元测试任务可运行。

## Required Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

## Manual QA

1. 安装 Debug APK。
2. 打开 App。
3. 确认无崩溃、无白屏。
4. 确认系统返回键行为正常。

## Codex Prompt

```text
Read AGENTS.md first.

Bootstrap a Kotlin Android Jetpack Compose project for Sleep Pet.

Requirements:
- Use Compose and Compose Navigation.
- Add a dark sleep-friendly theme.
- Create the package structure defined in AGENTS.md.
- Add debug and release build types.
- Add a small non-empty launch screen.
- Add README build instructions.
- Do not implement product features yet.

Run:
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest

Report exact command results and changed files.
```

---

# D01 — 建立视觉系统和宠物组件

**Title:** Build the Sleep Pet visual system and pet components  
**Labels:** `demo`, `ui`, `design-system`, `pet`  
**Depends on:** D00

## Goal

建立可以贯穿整个作品的真实视觉基础，避免后续页面各自临时拼接。

## Scope

创建：

- 颜色、排版、圆角、间距规范。
- Primary / Secondary / Text button。
- 睡前卡片。
- 选择卡片。
- 聊天气泡。
- 日历方格。
- 分段切换控件。
- `PetAvatar`。
- `PetAppearance`。

支持宠物：

- CAT
- DOG
- JELLYFISH

支持视觉状态：

- NORMAL
- YAWNING
- WAITING_SITTING
- WAITING_WITH_PILLOW
- WAITING_WITH_BLANKET
- WAITING_AT_SCREEN_EDGE
- SLEEPING_CURLED
- SLEEPING_WITH_FLOWER

本阶段不实现运行时装扮叠加层。后续奖励形象（例如戴睡帽的宠物）应使用完整绘制、透视一致的新形象资源，而不是在现有姿态上叠加 Canvas 睡帽或星星。

## Out of Scope

- 复杂骨骼动画。
- 无限循环动画。
- 完整美术资产包。
- 商店和换装商城。

## Acceptance Criteria

- [ ] 三种宠物使用统一视觉风格。
- [ ] 宠物组件不在现有姿态上叠加睡帽或星星；后续奖励可直接切换完整的新形象资源。
- [ ] 等待和睡眠姿态可由状态驱动切换。
- [ ] 轻微动画不会循环吸引注意力。
- [ ] 日历方格支持右下角花朵槽位。
- [ ] 所有组件在 Preview 或组件展示页可查看。
- [ ] 组件有基本无障碍描述。

## Required Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

## Manual QA

1. 查看三种宠物。
2. 切换普通、等待、睡眠状态。
3. 确认不同屏幕尺寸下不裁切。

## Codex Prompt

```text
Read AGENTS.md first.

Build the reusable visual system for Sleep Pet.

Create Compose components for:
- buttons
- cards
- selectable rows
- chat bubbles
- segmented review tabs
- calendar cells with a bottom-right flower slot
- PetAvatar/PetAppearance

Support CAT, DOG, and JELLYFISH.
Support normal, one-time yawn, waiting, and sleeping poses listed in AGENTS.md.
Do not add runtime sleep-hat or star overlays. Future rewards should switch to complete authored appearances.

Do not add complex or attention-seeking animation.
Do not add a shop or currency UI.

Add previews and run build, tests, and lint.
```

---

# D02 — 建立本地数据层和可替换运行模式

**Title:** Add local persistence and replaceable demo adapters  
**Labels:** `demo`, `data`, `architecture`, `room`, `datastore`  
**Depends on:** D00

## Goal

建立不会被 Demo 模拟逻辑污染的数据与依赖架构，使 Phase B 可以直接替换真实 Android 适配层。

## Scope

### DataStore

保存：

- selectedPetType
- sleepStartMinute
- sleepEndMinute
- reminderThresholdMinutes
- setupCompleted
- `SleepGuardRuntimeState`
- Demo progression state when required

### Room

创建实体和 DAO：

- `WatchedAppEntity`
- `NightSessionEntity`
- `FlowerDayEntity`
- `PetRewardUnlockEntity`

### Domain interfaces

- `SettingsRepository`
- `WatchedAppRepository`
- `NightSessionRepository`
- `FlowerRepository`
- `PetRewardRepository`
- `AppClock`
- `ForegroundAppReader`
- `InstalledAppReader`
- `PetReminderPresenter`
- `SleepAudioPlayer`

### Implementations

- Demo adapters。
- Local repositories。
- `AppExperienceMode`。
- `AppContainer` 或等价依赖容器。

## Data Rules

- `FlowerDay.date` 唯一。
- `PetRewardUnlock.rewardType` 唯一。
- 不创建 `FlowerStatus.NONE` 行。
- 不持久化聊天自由文本。
- Domain model 与 Room entity 分离。

## Acceptance Criteria

- [ ] DataStore 设置可保存和观察。
- [ ] Room schema 可创建。
- [ ] Entity 与 Domain model 有明确 mapper。
- [ ] Demo 适配器通过 Domain 接口接入。
- [ ] UI/Domain 不直接判断 DEMO/PRODUCTION。
- [ ] Converter 和 Repository 有基础测试。
- [ ] 重启 App 后持久数据存在。

## Required Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

## Codex Prompt

```text
Read AGENTS.md first.

Implement the local data foundation and replaceable platform architecture.

Use DataStore for lightweight settings/runtime state.
Use Room for watched apps, night sessions, flower days, and pet reward unlocks.
Keep Room entities separate from domain models.

Create the repository and platform interfaces required by AGENTS.md.
Create DEMO implementations, selected through AppContainer or an equivalent dependency graph.

Do not persist raw chat text.
Do not add production UsageStats or WindowManager code yet.

Add deterministic repository and converter tests.
```

---

# D03 — 实现睡眠守护设置场景

**Title:** Implement the real sleep guard setup flow  
**Labels:** `demo`, `ui`, `setup`, `settings`, `watched-apps`  
**Depends on:** D01, D02

## Goal

让用户真实完成宠物、守护时间、提醒阈值和 Watch App 设置。

## Flow

1. 选择宠物。
2. 设置开始时间。
3. 设置结束时间。
4. 设置提醒阈值。
5. 选择 Watch App。
6. 开启睡眠守护。

## Copy

睡眠时间：

> 你希望我在什么时间陪你少刷一会儿？

提醒阈值：

> 连续刷多久后，需要我来找你？

Watch App：

> 哪些 App 容易让你睡前停不下来？

补充：

> 只在你设置的睡眠守护时间内，我才会轻轻来找你。

## Demo App List

- 抖音
- 小红书
- 哔哩哔哩
- YouTube
- Instagram
- 游戏

## Validation

- 开始和结束时间不能相同。
- 支持跨午夜。
- 提醒阈值只允许 5 / 10 / 15 分钟。
- 至少选择一个 Watch App。

## Navigation

点击“开启睡眠守护”后，直接进入用户选择的一个 Watch App 场景。

不要添加：

- 中间 Home 状态页。
- “体验睡眠守护”按钮。
- 模拟说明页。

## Acceptance Criteria

- [ ] 所有设置真实保存。
- [ ] 返回修改后仍能读取原值。
- [ ] 宠物选择在后续页面保持一致。
- [ ] Watch App 支持多选。
- [ ] 错误状态文案温和清楚。
- [ ] 完成设置后直接进入模拟使用场景。

## Manual QA

1. 选择每一种宠物并重启验证。
2. 设置 23:00–07:00。
3. 设置非跨午夜时间。
4. 尝试相同开始和结束时间。
5. 选择多个 Watch App。
6. 不选择 App 时确认不能继续。

## Codex Prompt

```text
Read AGENTS.md first.

Implement the complete sleep guard setup flow:
- choose CAT, DOG, or JELLYFISH
- configure start and end time
- configure 5/10/15-minute threshold
- multi-select demo watched apps
- persist all values

Validate equal start/end and empty app selection.
Support cross-midnight windows.

After the user taps “开启睡眠守护”, navigate directly to a selected simulated watched-app scene.
Do not add a redundant home status page or demo-start button.
```

---

# D04 — 实现真实守护领域逻辑和 Watch App 场景

**Title:** Implement sleep guard domain logic and the immersive watched-app scene  
**Labels:** `demo`, `domain`, `sleepguard`, `time`, `simulated-app`  
**Depends on:** D02, D03

## Goal

使用真实 Domain 逻辑决定何时提醒，同时让用户看到一个自然的 Watch App 使用场景，不暴露模拟机制。

## Domain Scope

实现：

- `SleepWindowCalculator`
- `NightDateCalculator`
- `SleepGuardEngine`
- `SleepGuardDecision`
- `SleepGuardDecisionReason`
- `SleepGuardRuntimeState`
- Demo clock and foreground app reader
- Invisible accelerated usage progression

## Exact Rules

- 时间区间为 `[start, end)`。
- 支持跨午夜。
- watched → watched 切换继续累计。
- watched → non-watched 重置累计。
- 达到用户选择的阈值后触发。
- Snooze、disable tonight、max reminders 参与判断。
- Domain 不调用系统时间。

## Simulated Watched-App UI

建立一个通用、可滚动的娱乐内容界面：

- 内容卡片。
- 图片占位或项目自有素材。
- 标题和简短描述。
- 静态互动图标。

禁止显示：

- “模拟 App”。
- “演示模式”。
- 使用时长计时器。
- 提醒倒计时。
- 调试值。
- 手动触发按钮。

## Acceptance Criteria

- [ ] 提醒由 `SleepGuardEngine` 决定，不是 UI 直接跳转。
- [ ] 用户设置的时间和阈值真实进入判断。
- [ ] Demo 仅加速输入时间，不绕过领域规则。
- [ ] 浏览页面可自然滚动。
- [ ] 页面无可见模拟信息。
- [ ] 所有关键时间边界有单元测试。

## Required Tests

- Cross-midnight window。
- Non-cross-midnight window。
- Exact start。
- Exact end。
- Invalid equal start/end。
- Watched below threshold。
- Watched reaches threshold。
- Watched-to-watched switch。
- Watched-to-non-watched switch。
- Snooze active/expired。
- Disable tonight current/next night。
- Max reminders。

## Codex Prompt

```text
Read AGENTS.md first.

Implement SleepWindowCalculator, NightDateCalculator, SleepGuardEngine, typed decision reasons, and runtime state.
Use AppClock and ForegroundAppReader abstractions.

Build a realistic generic entertainment browsing screen.
The demo adapters should invisibly accelerate the selected threshold, but the real engine must still evaluate the configured window, selected app, threshold, snooze, disabled-night, and reminder count.

Do not expose debug labels, countdowns, or manual trigger buttons.
Add comprehensive deterministic unit tests.
```

---

# D05 — 实现宠物提醒和安静等待表现

**Title:** Implement the pet reminder and quiet waiting behavior  
**Labels:** `demo`, `overlay`, `pet`, `state-machine`  
**Depends on:** D01, D04

## Goal

完成产品最关键的宠物提醒体验，并确保它不会变成新的注意力刺激。

## UI States

```kotlin
Hidden
Expanded
Minimized
```

运行条件 `snoozed` 和 `disabledTonight` 不属于 UI State。

## Expanded Copy

> 已经很晚啦。  
> 要不要和我聊两句就睡？

Buttons:

- 和我聊聊
- 5分钟后提醒
- 今晚不提醒

## Behavior

- 首次出现时可以播放一次轻微哈欠。
- 五秒无操作缩小。
- 缩小后当晚保持一个等待姿态。
- 点击缩小宠物重新展开。
- 用户点击不增加自动提醒次数。
- 下一次自动展开增加提醒次数。
- 离开 Watch App 后隐藏。

## Waiting Poses

- 坐着等你。
- 靠着枕头。
- 盖着毯子等你。
- 靠在屏幕边安静陪伴。

当前仅使用已经解锁的姿态。

## Prohibited Behavior

- 姿态轮播。
- 文案轮播。
- 强烈呼吸或弹跳。
- 循环打哈欠。
- 变得伤心、哭泣、失望。
- 因用户刷得更久而越来越可怜。

## Presenter

Phase A 使用 `InAppPetReminderPresenter`。

UI 和 Domain 不依赖它未来是否替换成真实 WindowManager overlay。

## Acceptance Criteria

- [ ] 自动触发显示 Expanded。
- [ ] 五秒后切换 Minimized。
- [ ] 用户点击恢复 Expanded。
- [ ] Snooze 保存并生效。
- [ ] Disable tonight 当前 nightDate 生效。
- [ ] 离开 watched app 后隐藏。
- [ ] 当晚等待姿态不轮播。
- [ ] 状态机有确定性测试。

## Codex Prompt

```text
Read AGENTS.md first.

Implement the pet reminder using a replaceable PetReminderPresenter.
For Phase A, use an in-app presenter over the simulated watched-app screen.

Implement Hidden, Expanded, and Minimized UI states.
Keep snooze and disabled-night in SleepGuardRuntimeState rather than the overlay state.

Add the three actions and the exact behavior defined in AGENTS.md.
A one-time gentle yawn is allowed; looping attention-seeking animation is not.

Add state transition and reminder-count tests.
```

---

# D06 — 实现五条聊天、声音选择和睡眠模式

**Title:** Complete bedtime chat, sound selection, and sleep mode  
**Labels:** `demo`, `chat`, `audio`, `sleep-mode`  
**Depends on:** D01, D02, D05

## Goal

把宠物提醒自然带到结束刷手机和进入休息状态，形成完整夜间闭环。

## Chat Entry

> 你现在不想睡，是因为什么呢？

Choices:

1. 我有点焦虑
2. 我想逃避明天
3. 今天太累了
4. 想聊点开心的
5. 我只是停不下来

## Chat Rules

- 每条 3–5 轮。
- 所有路径都可完成。
- 需要时允许输入一句话。
- 不无限续聊。
- 不持久化自由文本。
- 保存 path 和 completion。
- 结尾进入声音选择。

## Required Flow Content

### 焦虑

- 询问最放不下的事。
- 帮用户放到明天。
- 写一个最小下一步。
- 温柔结束。

### 逃避明天

- 承认想到明天的压力。
- 只写醒来后第一件小事。
- 温柔结束。

### 今天太累

- 允许用户说今天最辛苦的一刻。
- 承认熬夜可能是在找自己的时间。
- 温柔结束。

### 想开心一点

- 记录今天一件小开心。
- 温柔结束。

### 停不下来

- 询问是想继续看还是手停不下来。
- 引导把手机放远。
- 10 秒倒计时。
- 温柔结束。

## Audio Selection

Options:

- 雨声
- 白噪音
- 海浪
- 宠物晚安
- 安静模式

Phase A：

- 安静模式必须真实可用。
- 有合法本地素材时至少一种声音真实播放。
- 没有素材时保留播放器接口，不下载不明来源文件。

## Sleep Mode

显示：

> 现在闭眼就好，  
> 我们明天见。

要求：

- 约十秒淡出。
- 深色低刺激。
- 可有低强调“停止声音”。
- 不显示奖励、日历、推荐、继续聊天。
- 使用已解锁的睡眠姿态。
- 进入时将 NightSession 标记为 COMPLETED。

## Acceptance Criteria

- [ ] 五条路径都能从入口走到结束。
- [ ] 没有无限聊天入口。
- [ ] 用户输入不会写入数据库。
- [ ] Chat 直接进入音频选择。
- [ ] Silent mode 可完成流程。
- [ ] Sleep Mode 文案淡出。
- [ ] NightSession 正确更新。
- [ ] 返回键不会进入错误或循环页面。

## Required Tests

- 每条 chat path 终止。
- 每条 path 的合法/非法 event。
- 10 秒倒计时使用可测试时间源或 UI timer abstraction。
- NightSession 状态转换。

## Codex Prompt

```text
Read AGENTS.md first.

Implement all five finite local bedtime chat paths.
Do not call an AI API and do not persist raw user text.

Build the Compose chat UI, audio selection UI, and minimal dark Sleep Mode.
Silent mode must complete the flow even when no audio asset exists.
Use SleepAudioPlayer behind an interface.

Mark the NightSession complete when Sleep Mode starts.
Add deterministic chat-engine and session-state tests.
```

---

# D07 — 实现晨间小红花和宠物自动成长

**Title:** Implement morning flowers and automatic pet reward unlocks  
**Labels:** `demo`, `reward`, `flower`, `pet-growth`, `room`  
**Depends on:** D02, D06

## Goal

完成次日正向反馈，并把小红花和宠物陪伴体验连接起来。

## Morning Behavior

完成 Sleep Mode 后，下一次打开 App 进入次日晨间状态。

自动显示一次：

> 做到啦。  
> 今天的小红花已经种下。

不需要用户点击“领取”。

## Flower Rules

- FlowerDay 使用对应 `nightDate`。
- 每个日期最多一条。
- 不完整 Session 不生成。
- 重复调用保持幂等。
- 重启后保留。

## Reward Rules

小红花不消耗、不兑换。

累计后自动解锁：

| 累计花 | 解锁 |
|---:|---|
| 0 | 坐着等你 |
| 3 | 睡帽 |
| 5 | 靠着枕头等待 |
| 7 | 抱着小花睡觉 |

Demo 可在首次安装后注入 2 条隔离的历史演示 FlowerDay，使本次第 3 朵花解锁睡帽。

Seed 数据要求：

- 只在 Demo build 使用。
- 通过 Repository 写入。
- 不在 UI 写死日期。
- Reset 后可以重新生成。

## Unlock Copy

> 陪你度过这些夜晚后，  
> 小猫戴上了新的睡帽。

宠物类型要动态适配，不得硬编码只有小猫。

## Acceptance Criteria

- [ ] 次日首次打开自动创建花。
- [ ] Reward card 只显示一次。
- [ ] 花朵去重。
- [ ] 第 3 朵花自动解锁睡帽。
- [ ] 宠物主要界面立即使用新装扮。
- [ ] 不出现商店、价格、兑换或消耗。
- [ ] Seed 和用户数据使用同一 Repository。

## Required Tests

- Completed session creates flower。
- Incomplete session does not create flower。
- Duplicate prevention。
- Correct nightDate attribution。
- Unlock at exactly 3/5/7。
- No unlock below threshold。
- Unlock idempotency。

## Codex Prompt

```text
Read AGENTS.md first.

Implement the morning flower reward and cumulative pet reward system.
Flowers are permanent completion records, not currency.
Do not add a shop, prices, or exchange behavior.

Create one FlowerDay per completed nightDate and prevent duplicates.
Automatically unlock the configured pet rewards at 3, 5, and 7 flowers.

For the demo build only, seed two historical FlowerDay records through the repository so the new flow unlocks the sleep hat.
Keep seed logic isolated and resettable.

Add comprehensive reward and idempotency tests.
```

---

# D08 — 实现周回顾、月回顾和年回顾

**Title:** Build weekly, monthly, and yearly companionship reviews  
**Labels:** `demo`, `calendar`, `review`, `ui`  
**Depends on:** D01, D02, D07

## Goal

真实展示用户获得的小红花和宠物成长，不做分数或失败统计。

## Top Control

```text
[周回顾] [月回顾] [年回顾]
```

## Weekly Review

- 7 个真实日期方格。
- 显示星期和日期。
- 有 FlowerDay 的日期右下角显示一朵小红花。
- 支持上一周、下一周、回到本周。
- 当前日期轻微强调。

## Monthly Review

- 标准七列日历。
- 日期在左上区域。
- 小红花固定在右下角。
- 每个日期最多一朵。
- 支持上一月、下一月、回到本月。
- 非本月日期弱化。
- 新花通过 Flow 立即出现。

月视图顶部显示当月代表性宠物变化或陪伴文案，例如：

> 这个月，小猫戴上了睡帽。  
> 它已经陪你度过了一些安静的夜晚。

## Yearly Review

- 12 个月方格。
- 显示月份名称。
- 显示该月解锁的代表性宠物奖励或宠物形象。
- 不显示小红花数量。
- 不显示完成次数、百分比或缺失天数。
- 点击月份进入相应月视图。
- 没有新奖励的月份使用中性宠物记忆，不显示失败或锁。

## Calendar Engine

建立可测试的日期范围和网格生成逻辑：

- Week range。
- Month grid including leading/trailing cells。
- Year month list。
- Previous/next/current navigation。

## Acceptance Criteria

- [ ] 三种模式可真实切换。
- [ ] 日期和月份使用真实计算，不硬编码。
- [ ] 花朵统一位于日期格右下角。
- [ ] 年视图显示宠物奖励，不显示花朵数量。
- [ ] 点击年份中的月份进入对应月历。
- [ ] 空白日期没有失败标记。
- [ ] 屏幕旋转或状态恢复后尽量保留当前选择。

## Required Tests

- Week around month boundary。
- Week around year boundary。
- Leap year February。
- Month starting each weekday。
- Previous/next month and year。
- Month tap navigation target。
- Flower placement mapping。
- Representative reward mapping by unlock month。

## Codex Prompt

```text
Read AGENTS.md first.

Build a real review screen with weekly, monthly, and yearly modes.
Use deterministic calendar range generators and repository Flows.

Weekly/monthly date cells must place one flower in the bottom-right when a FlowerDay exists.
Yearly month cells must display the representative pet reward or appearance unlocked that month, not flower counts.

Support previous, next, and current navigation.
Tapping a year-view month must open that month.
Do not add streaks, scores, failure marks, or percentages.

Add calendar-engine unit tests, including leap years and boundaries.
```

---

# D09 — 实现宠物主界面、设置和 Demo 重置

**Title:** Build the pet home, editable settings, and isolated demo reset  
**Labels:** `demo`, `home`, `settings`, `pet`  
**Depends on:** D03, D07, D08

## Goal

为后续日常打开提供真实主界面，并允许用户修改设置和重复演示。

## Pet Home

显示：

- 当前宠物。
- 当前装扮。
- 当前已解锁等待姿态。
- 当前已解锁睡眠姿态。
- 一句温柔陪伴文案。

主要入口：

- 回顾
- 设置

不显示无意义的状态卡堆叠。

禁止：

- 商店。
- 金币。
- 喂食。
- 等级。
- 每日任务列表。
- 无限点击互动。

## Settings

真实可修改并保存：

- 宠物。
- 睡眠开始时间。
- 睡眠结束时间。
- 提醒阈值。
- Watch App。
- 查看已解锁装扮和姿态。

## Demo Reset

放在 Settings 最底部低强调区域：

- 重置所有 Demo 设置与数据。
- 清除 session、flower、unlock 和 runtime state。
- 重新注入 Demo seed 数据的行为必须明确、一致。
- 需要确认对话框，避免误触。

不要在主流程显示 Demo 控制。

## Acceptance Criteria

- [ ] 后续打开 App 默认进入 Pet Home。
- [ ] 新解锁装扮立即显示。
- [ ] Settings 修改后下一次流程使用新值。
- [ ] 重置后返回首次设置。
- [ ] 重置不会留下重复 seed 数据。
- [ ] 不出现经济系统或任务商城。

## Codex Prompt

```text
Read AGENTS.md first.

Build the normal post-onboarding pet home screen and editable Settings.
Show the selected pet, current appearance, unlocked waiting/sleep poses, and gentle companion copy.

Allow editing all setup values and watched apps.
Add a low-emphasis reset action at the bottom of Settings for repeatable presentations.
Reset all durable and runtime demo state safely and avoid duplicate seed records.

Do not add a shop, feeding system, coins, levels, or daily task list.
```

---

# D10 — 整体打磨、无障碍和提交验收

**Title:** Polish and validate the complete submission demo  
**Labels:** `demo`, `qa`, `polish`, `release`  
**Depends on:** D00–D09

## Goal

让作品在干净安装后可以稳定、连续、无解释地展示完整价值。

## Copy Review

检查所有用户文案，删除：

- 失败。
- 破戒。
- 你又……
- 你怎么还……
- 领取奖励。
- 还差几次才……
- 任何宠物失望或责怪表达。

## Visual Review

- 夜间界面低刺激。
- 宠物状态一致。
- 日期格对齐。
- 花朵统一位于右下角。
- 年视图不显示花数。
- 没有空页面和死按钮。
- 没有 Debug 文案。

## Accessibility

- 合理的触摸区域。
- 文字对比度。
- 关键图标 content description。
- 大字体下不严重溢出。
- TalkBack 下关键流程可理解。

## Required End-to-End QA

```text
Clean install
→ Choose pet
→ Configure 23:00–07:00
→ Select threshold
→ Select watched apps
→ Open selected watched-app scene
→ Scroll normally
→ Pet appears automatically
→ Wait five seconds
→ Pet minimizes quietly
→ Tap pet
→ Complete each chat path in separate runs
→ Choose silent mode / available audio
→ Enter Sleep Mode
→ Close and reopen app
→ Receive flower
→ Unlock sleep hat at third flower
→ Open weekly review
→ Open monthly review
→ Open yearly review
→ Tap a month
→ Edit settings
→ Restart app
→ Reset demo
→ Repeat main flow
```

## Acceptance Criteria

- [ ] Debug APK 构建成功。
- [ ] Release APK 构建成功。
- [ ] 单元测试通过。
- [ ] Lint 无阻断错误。
- [ ] 干净安装可完成全流程。
- [ ] 无网络也能完成。
- [ ] 不授予系统权限也能完成。
- [ ] 关闭和重启后数据正确。
- [ ] Reset 后可重复演示。
- [ ] 关键返回导航无崩溃。
- [ ] 所有五条聊天可结束。
- [ ] 周/月/年回顾正确。

## Required Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleRelease
```

## Deliverables

- Debug APK。
- Release APK 或项目配置允许的可安装提交包。
- `docs/DEMO_SCRIPT.md`。
- `docs/QA_CHECKLIST.md`。
- 已知限制。
- Phase B 替换点清单。

## Codex Prompt

```text
Read AGENTS.md first.

Polish and validate the full submission demo.
Review all copy, visuals, accessibility, navigation, persistence, and reset behavior.
Remove placeholder UI, dead buttons, visible debug information, and punitive language.

Create docs/DEMO_SCRIPT.md and docs/QA_CHECKLIST.md.
Run debug build, unit tests, lint, and release build.
Report exact results and known limitations.
```

---

# Phase B — Production MVP

Phase B 在 Phase A 的 UI、Domain、Repository 和数据模型上继续开发。不得为了接入 Android 系统能力重写已经稳定的产品闭环。

## 推荐顺序

```text
P00 Real installed-app reader
P01 Usage Access permission
P02 Real foreground-app detection
P03 Real overlay permission and WindowManager presenter
P04 Foreground sleep guard service
P05 Notification fallback
P06 Media3 production audio
P07 Process restart and reboot recovery
P08 Privacy and data controls
P09 Device compatibility and manual QA
P10 Production copy and release hardening
```

---

# P00 — 读取真实可见的可启动 App

**Title:** Replace demo apps with a real installed-app reader  
**Labels:** `production`, `android`, `apps`  
**Depends on:** Phase A complete

## Goal

实现 `AndroidInstalledAppReader`，替换 Demo App 列表，但保留相同 Watch App UI 和 Repository。

## Requirements

- 查询可见的 launcher apps。
- 按 package 去重。
- 排除 Sleep Pet 自身。
- 显示本地化名称和图标。
- 支持搜索。
- 图标失败显示 fallback。
- 不默认申请 `QUERY_ALL_PACKAGES`。
- 记录 Android package visibility 限制。

## Acceptance Criteria

- [ ] 现有 Watch App 页面无需重写。
- [ ] Demo reader 和 Android reader 可切换。
- [ ] 空列表和读取失败有温和状态。
- [ ] 不持久化失效 icon URI。

---

# P01 — Usage Access 权限流程

**Title:** Implement the real Usage Access permission flow  
**Labels:** `production`, `permissions`, `usage-access`  
**Depends on:** P00

## Requirements

- 声明 `PACKAGE_USAGE_STATS`。
- 使用独立 Repository 检测权限。
- 显示明确本地隐私说明。
- 打开系统 Usage Access 设置。
- `onResume` 重新检查。
- 未授权不启动真实监测。
- 从系统设置返回未授权时不崩溃。

---

# P02 — 真实前台 App 检测

**Title:** Implement Android UsageStats foreground-app detection  
**Labels:** `production`, `android`, `usage-stats`  
**Depends on:** P01

## Requirements

- 实现 `AndroidUsageStatsForegroundAppReader`。
- Android API 只在 platform 层。
- 无权限、无数据、异常返回 null。
- 不记录完整使用历史。
- 用真实 reader 替换 Demo reader 时 Domain 和 UI 不改。
- 进行实体设备手动测试。

---

# P03 — 真实悬浮窗权限和 Presenter

**Title:** Implement real overlay permission and WindowManager presenter  
**Labels:** `production`, `overlay`, `permissions`  
**Depends on:** Phase A complete

## Requirements

- 声明 `SYSTEM_ALERT_WINDOW`。
- 使用 `Settings.canDrawOverlays`。
- 打开 app-specific overlay settings。
- 实现 `AndroidOverlayPetReminderPresenter`。
- 使用 `TYPE_APPLICATION_OVERLAY`。
- 复用 Phase A 的 Expanded/Minimized UI state 和宠物组件。
- 权限缺失不崩溃。
- 不把业务规则放入 WindowManager 实现。

---

# P04 — 前台睡眠守护服务

**Title:** Connect the real readers and overlay through a foreground service  
**Labels:** `production`, `service`, `sleepguard`  
**Depends on:** P02, P03

## Goal

将真实前台 App 检测、设置、Domain Engine 和 Presenter 连接起来。

## Architecture

建议一个主要的 `SleepGuardForegroundService`，内部依赖：

- `ForegroundAppReader`
- `SleepGuardEngine`
- Repositories
- `PetReminderPresenter`
- Notification presenter

不要创建两个互相通信、职责重叠的 Service。

## Requirements

- 用户明确开启守护后启动。
- 显示合规前台通知。
- 定期读取当前 App。
- 调用真实 Domain Engine。
- 正确持久化 runtime state。
- 处理服务被杀和重新创建。
- 服务只负责编排，不承载业务规则。

---

# P05 — 通知 Fallback

**Title:** Add notification fallback when overlay is unavailable  
**Labels:** `production`, `notification`, `fallback`  
**Depends on:** P04

## Requirements

- Notification channel。
- Android 13+ 通知权限流程。
- Actions：和我聊聊、5分钟后提醒、今晚不提醒。
- 与 Overlay 使用同一 runtime state 和 action handlers。
- 权限拒绝不重复骚扰。
- 从通知进入 Chat 支持冷启动和热启动。

---

# P06 — Media3 正式音频播放

**Title:** Implement production local sleep audio with Media3  
**Labels:** `production`, `audio`, `media3`  
**Depends on:** Phase A complete

## Requirements

- 实现 `Media3SleepAudioPlayer`。
- 使用项目拥有或明确授权的音频。
- 支持播放、循环、停止和释放。
- 处理 Audio Focus。
- 播放失败仍可进入安静模式。
- 不添加推荐和下一首机制。

---

# P07 — 进程重启和开机恢复

**Title:** Harden sleep guard runtime recovery  
**Labels:** `production`, `reliability`, `state`  
**Depends on:** P04

## Requirements

- 恢复 snooze、disabled night、reminder count。
- 正确处理 nightDate 已变化。
- App 进程重启不重复提醒。
- 研究并实现适合目标 Android 版本的恢复方式。
- 不在无授权或用户关闭守护时自动启动。

---

# P08 — 隐私说明和数据控制

**Title:** Add production privacy explanations and local data controls  
**Labels:** `production`, `privacy`, `settings`  
**Depends on:** P01, P03

## Requirements

- Usage Access 说明。
- Overlay 说明。
- Notification 说明。
- 本地数据说明。
- 清除本地记录。
- 关闭睡眠守护。
- 取消 Watch App。
- 不显示误导性“我们完全不读取任何信息”。

---

# P09 — 设备兼容与人工 QA

**Title:** Validate production monitoring across Android devices  
**Labels:** `production`, `qa`, `compatibility`  
**Depends on:** P04–P08

## Required QA

- 至少两个 Android API level。
- 至少一台实体设备。
- 权限拒绝、撤销、返回未授权。
- 屏幕锁定和解锁。
- Launcher、非 watched、watched 切换。
- Overlay 展开和缩小。
- Snooze。
- Disable tonight。
- 夜间跨午夜。
- 进程被杀。
- 音频失败。
- 通知 fallback。

---

# P10 — 正式发布加固

**Title:** Harden the production MVP for release  
**Labels:** `production`, `release`, `polish`  
**Depends on:** P00–P09

## Requirements

- 移除或隔离 Demo seed 和隐藏加速。
- Release 默认使用 Production adapters。
- Demo build 可通过独立 flavor 保留。
- 审查 Manifest 和权限。
- 审查所有第三方许可证。
- 审查崩溃和错误 fallback。
- 完整测试和手动 QA。
- 更新 README、隐私说明和已知限制。

---

# 通用 Issue 完成模板

后续新增 Issue 建议使用以下结构：

````md
# Issue title

## Goal

One clear user-visible result.

## In Scope

- ...

## Out of Scope

- ...

## Architecture Constraints

- Interfaces:
- Implementations:
- State owner:
- Persistence owner:

## Acceptance Criteria

- [ ] App compiles.
- [ ] Feature is reachable.
- [ ] Empty/error states are handled.
- [ ] Relevant tests are included.
- [ ] No unrelated files are reformatted.

## Required Verification

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

## Manual QA

1. ...
2. ...

## Expected Codex Response

- Summary
- Files changed
- Decisions
- Tests
- Commands and results
- Manual QA
- Known limitations
````

---

# 最终阶段边界

Phase A 完成时，评审者应能在几分钟内理解并体验：

1. 用户可以自行设置守护时间和提醒阈值。
2. 用户可以选择需要守护的 App。
3. 宠物会在条件满足时自然出现。
4. 宠物会安静等待，而不是强制阻止或制造内疚。
5. 短聊天会把用户带向休息，而不是继续互动。
6. 第二天日期上会出现小红花。
7. 小红花累计会自动改变宠物装扮和陪伴姿态。
8. 周/月日历记录完成日期。
9. 年回顾记录宠物这一年的成长与陪伴，而不是花数或失败率。

Phase B 完成时，上述相同体验应由真实 Android 系统能力驱动，而不是 Demo 适配器。
