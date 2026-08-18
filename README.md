# Sleep Pet（睡眠宠物）

Sleep Pet 是一款 Android 优先的睡前陪伴应用。它不以打卡、惩罚或强制限制为目标，而是在用户容易睡前刷娱乐 App 的时段，用一只安静的宠物陪用户结束当天的浏览、聊几句、进入低刺激的睡眠界面，并在次日留下小红花和陪伴回忆。

当前仓库包含可复现、可离线体验的提交 Demo 基线，以及在同一架构上继续推进的生产版适配代码。Demo 不需要网络、Usage Access 或悬浮窗权限；真实系统能力会在后续生产阶段替换对应的 Demo 适配器。

## 产品定位

### 目标用户

Sleep Pet 面向有睡前刷短视频、社交媒体、视频或游戏习惯的成年人和学生。尤其适合知道“该睡了”，却常常因为焦虑、疲惫、逃避明天或一时停不下来而继续刷屏的人。

它也适合不喜欢严厉管控类工具的用户：用户不需要完成打卡、维持连续天数或接受失败提示，而是可以按自己的节奏接受一次轻声提醒。

### 要解决的主要问题

睡前刷屏的难点通常不是不知道睡眠重要，而是从“再看一会儿”切换到“现在去休息”的那一步缺少一个温和、低压力的出口。Sleep Pet 通过宠物陪伴把这一步拆小：提醒用户注意时间、给出短暂缓冲、允许说出当下感受、再把注意力带入安静的睡眠环境。

项目不会试图强制锁住手机，也不会评价用户是否“失败”。小红花仅记录一次完成睡前流程的陪伴时刻，不是货币，也不会形成排名或压力。

## 主要功能与应用场景

应用共分为 **7 个功能板块**，形成从“发现自己仍在刷屏”到“安静结束一天”的完整闭环。

| 板块 | 有什么用 | 典型应用场景 |
| --- | --- | --- |
| 1. 睡眠守护设置 | 让用户选择猫、狗或水母宠物，设置守护起止时间、提醒阈值，并选出容易让自己停不下来的娱乐 App。设置会保存在本机。 | 用户希望在 23:00–07:00 之间少刷短视频，设置连续使用 10 分钟后由宠物提醒，并只关注抖音、小红书等 App。 |
| 2. 娱乐 App 使用场景 | 提供一个自然的模拟娱乐内容界面，并由睡眠守护规则（用户计划几点睡，隔多久弹窗一次）判断是否应提醒：处理跨午夜时间窗、连续使用、切换 App、暂停提醒、当晚关闭和单晚提醒上限。 | 用户在守护时段持续浏览已选 App；Demo 会在底层模拟时间和前台 App 状态，让评审无需等待真实时间或授权系统权限。 |
| 3. 宠物温和提醒 | 当条件满足时，宠物用简短、非指责的方式出现。用户可立即聊天、延后 5 分钟，或仅在当晚不再提醒；无操作后提醒会收起为安静等待的宠物。 | 用户已经刷了一段时间，但不希望被突然打断或责备；可以先让宠物静静陪在屏幕边缘，准备好时再点开。 |
| 4. 短时睡前陪聊 | 用有限回合的规则式聊天帮助用户从刷屏切换到休息。包含焦虑、逃避明天、今天太累、想聊点开心的和停不下来五条路径；不保存用户输入原文。 | 用户点开宠物后说“我有点焦虑”或“我只是停不下来”，获得几句简短回应，再自然进入睡眠选择，而不是陷入无限聊天。 |
| 5. 声音选择与睡眠模式 | 提供雨声、白噪音、海浪、宠物晚安和安静模式，随后进入深色、低刺激的睡眠页面；安静模式无需任何音频资源也可完成流程。- 这里考虑直接进入手机锁屏模式 | 用户完成聊天后，选择安静模式直接闭眼，或播放轻柔背景音；页面不会继续推送内容、日历或新的互动。 |
| 6. 次日小红花与宠物成长 | 完成一次早睡计划，可以奖励一朵小红花；累计花朵可解锁睡帽、枕头等待姿态或抱花睡姿。 | 用户昨晚完成了睡前流程，第二天打开应用时看见“今天的小红花已经种下”，感受到被记录的是陪伴，而非考核。 |
| 7. 周、月、年回顾 | 用真实日期的周历、月历和年度宠物记忆展示花朵与宠物变化；重点是回看安静的夜晚，不显示失败日、完成率或排名。 | 用户想回顾这个月哪些夜晚完成了休息流程，或在年视图中看到宠物在不同月份留下的陪伴记忆。 |

### 完整体验链路

```text
选择宠物与睡眠守护设置
→ 在容易停不下来的娱乐 App 中浏览
→ 宠物轻声提醒或安静等待
→ 用几句短聊收拢注意力
→ 选择声音或安静模式
→ 进入低刺激睡眠界面
→ 次日种下一朵小红花
→ 在周/月/年回顾中看到陪伴记录和宠物成长
```

Demo 中的时间、前台 App 和“次日到来”是可替换的底层模拟，因此可在数分钟内完整体验上述链路；后续生产版会将这些适配器替换为真实 Android 系统能力。

> 小红花代表一次完成睡前流程的陪伴记录，不是货币；项目不提供商店、花朵消费、排行榜或惩罚机制。

## 快速打开 Demo

从 GitHub 克隆或下载项目后，双击根目录的 [打开 Demo.cmd](</D:/personal/competition/sleep_pet/打开 Demo.cmd>)。这个可提交、可移植的启动文件会自动以自身所在目录为项目根目录，调用内置 Android 审阅启动器：检查工具链、启动或恢复隔离模拟器、构建最新 Debug APK、安装并打开主应用。它不包含任何个人电脑的绝对路径，因此无需修改文件就可随仓库移动。

也可以在 PowerShell 7 中运行：

```powershell
.\tools\android-review\open-main-flow.ps1
```

首次运行会稍长；启动日志位于 `.tmp/android-review.log`，模拟器日志位于 `.tmp/emulator-stdout.log` 和 `.tmp/emulator-stderr.log`。

### GitHub 使用者首次运行

在 Windows 上使用此 Demo 前，请准备以下本地环境（这些工具不随仓库上传）：

1. 安装 **PowerShell 7**，并确保命令 `pwsh.exe` 可在终端中运行。
2. 安装 **JDK 17 或更高版本**。
3. 安装 Android SDK（包含 API 35、Platform Tools、Emulator、Command-line Tools 和 `system-images;android-35;google_apis;x86_64`）。
4. 通过 `ANDROID_SDK_ROOT`/`ANDROID_HOME` 环境变量指定 SDK 路径，或在项目根目录新建未提交的 `local.properties`：

   ```properties
   sdk.dir=C\:\\Android\\Sdk
   ```

完成后双击 `打开 Demo.cmd` 即可。启动器会把 Gradle 缓存、模拟器配置和日志保留在项目目录的 `.gradle/`、`.android-review/` 和 `.tmp/` 中。

## 环境与构建

需要 JDK 17+、Android SDK（API 35）和 PowerShell 7。Windows 环境请始终使用项目的自举脚本，而不是直接调用 `gradlew.bat`：

```powershell
.\gradlew.ps1 :app:assembleDebug
.\gradlew.ps1 :app:testDebugUnitTest
.\gradlew.ps1 :app:lintDebug
.\gradlew.ps1 :app:assembleRelease
```

如工作站的 JDK、SDK 或桌面审阅快捷方式失效，使用：

```powershell
.\tools\android-review\repair-workstation.ps1
```

详细的 Windows 环境说明见 [docs/DEVELOPMENT_ENVIRONMENT.md](docs/DEVELOPMENT_ENVIRONMENT.md)。

## 文件夹说明

| 路径 | 作用 |
| --- | --- |
| `app/` | Android 应用模块：Compose UI、领域逻辑、数据持久化、Demo 适配器、生产平台适配器和单元测试。 |
| `app/src/main/java/com/sleeppet/app/` | 应用依赖容器、体验模式选择和导航入口；负责在 Demo/生产实现之间装配依赖。 |
| `app/src/main/java/com/sleeppet/core/` | 与 Android UI 无关的通用时间、音频和基础工具。 |
| `app/src/main/java/com/sleeppet/domain/` | 纯 Kotlin 业务模型、规则、仓库接口和平台抽象；包括睡眠守护、聊天、宠物、花朵和设置规则。 |
| `app/src/main/java/com/sleeppet/data/` | Room 数据库、DAO、实体、映射器、仓库实现和 DataStore 编解码/设置存储。 |
| `app/src/main/java/com/sleeppet/demo/` | 提交 Demo 使用的可替换实现，例如模拟时钟、模拟前台 App、提醒协调器和本地声音播放器。 |
| `app/src/main/java/com/sleeppet/platform/` | 面向生产版 Android 系统能力的适配层，如可启动 App 读取；后续会扩展用量、悬浮窗、权限和音频实现。 |
| `app/src/main/java/com/sleeppet/services/` | 服务编排层；只协调领域用例，不承载 UI 或业务规则。 |
| `app/src/main/java/com/sleeppet/ui/` | 各产品页面与可复用 Compose 组件：设置、模拟娱乐 App、提醒、聊天、声音、睡眠、宠物、回顾和主题。 |
| `app/src/main/res/` | Android 资源，包括宠物姿态图片、启动图、颜色、字符串、样式和图标。 |
| `app/src/test/` | JVM 单元测试，覆盖睡眠窗口、提醒决策、聊天终止、持久化映射和 Demo 适配器。 |
| `docs/` | 开发环境、角色动画契约、模拟器隔离方案和阶段性存档。 |
| `tools/android-review/` | 统一的 Windows 工具链、模拟器、APK 安装和主流程/组件审阅启动脚本。 |
| `tools/character-assets/` | 宠物角色资源的相关工具与素材工作区。 |
| `gradle/` | Gradle Wrapper 及版本目录。 |
| `.android-review/` | 项目隔离的 Android 审阅环境配置与状态。 |
| `.agents/` | 本地 AI 协作辅助配置。 |
| `.tmp/` | 本地构建、模拟器和审阅日志；不属于产品源代码。 |

## 根目录的重要文件

| 文件 | 作用 |
| --- | --- |
| `AGENTS.md` | 项目的权威协作规则、产品边界、架构约束与验证要求。 |
| `sleep_pet_codex_issues.md` | 分阶段开发路线图和每个 Issue 的验收标准。 |
| `gradlew.ps1` | Windows 上唯一推荐的 Gradle 入口：恢复环境变量并将缓存保持在项目范围内。 |
| `settings.gradle.kts`、`build.gradle.kts`、`app/build.gradle.kts` | Gradle 工程与应用构建配置。 |
| `local.properties` | 本机 Android SDK 路径配置；仅供本地使用，不应提交敏感或机器专属信息。 |
| `app-character-animation-plan.md` | 宠物角色动画和资源演进计划。 |

## 项目路线

提交 Demo 的完整体验从“设置睡眠守护”开始，经过模拟娱乐 App、宠物提醒、短聊天、声音选择和睡眠模式，最终到达次日的小红花、宠物变化以及周/月/年回顾。生产版会在不改写领域层和界面的前提下，逐步接入真实的可启动 App 读取、Usage Access、前台使用检测、悬浮窗、前台服务和 Media3 音频播放。

冻结的提交 Demo 标签为 `demo.01`；生产适配起点及已验证 APK 信息见 [docs/checkpoints/production-start-demo-01.md](docs/checkpoints/production-start-demo-01.md)。

## demo打开方式
1. 打开 项目首页。
2. 点击绿色 Code → Download ZIP。
3. 解压 ZIP。
4. 双击根目录中的 打开 Demo.cmd。
注意：不能直接在 GitHub 网页上运行，必须先下载并解压；电脑也需要配置 README 中列出的 PowerShell 7、JDK 17 和 Android SDK。
