# Sleep Pet Android 模拟器隔离实施计划

> 资源契约版本：`SP-TAROT-EMU-ISO-v1`  
> 适用仓库：`D:\personal\competition\sleep_pet`  
> 联合验收计划：`D:\personal\competition\sleep_pet\docs\ANDROID_EMULATOR_ISOLATION_JOINT_TEST_PLAN.md`

## 1. 任务目标与边界

为 Sleep Pet 建立独立的 Android Virtual Device、进程身份、ADB 目标和运行数据目录，使 Sleep Pet 的启动、安装、恢复、冷启动、停止和清理不会改变 Tarot 的模拟器或应用状态。

本任务只允许修改 Sleep Pet 仓库。不得修改 `D:\codex\work\tarot`，不得清除或迁移 Tarot 的 AVD 数据，不得改变 Sleep Pet 的产品功能、applicationId 或现有用户文案。

开始前必须阅读：

1. `D:\personal\competition\sleep_pet\AGENTS.md`
2. `D:\personal\competition\sleep_pet\sleep_pet_codex_issues.md`
3. `D:\personal\competition\sleep_pet\docs\DEVELOPMENT_ENVIRONMENT.md`
4. 本文件和联合验收计划

## 2. 资源契约

三个计划文件中的下表必须保持一致。任何一方不得单独改变名称、路径或端口；需要修改时，先更新三份计划并重新确认。

| 资源 | Tarot 所有 | Sleep Pet 所有 |
|---|---|---|
| 项目根目录 | `D:\codex\work\tarot` | `D:\personal\competition\sleep_pet` |
| AVD 名称 | `Tarot_Pixel_6_API_35` | `SleepPet_Pixel_6_API_35` |
| AVD Home | `D:\codex\work\android\avd` | `D:\personal\competition\sleep_pet\.android-review\avd` |
| Android User Home | `D:\codex\work\android\android-user-home` | `D:\personal\competition\sleep_pet\.android-review\android-user-home` |
| Emulator 端口 | `5554` | `5556` |
| ADB serial | `emulator-5554` | `emulator-5556` |
| 应用包 | Expo Go：`host.exp.exponent`；standalone：`com.tarotjournal.prototype` | Debug：`com.sleeppet.debug`；Release：`com.sleeppet` |
| PID、日志、临时文件 | Tarot 仓库或 Tarot Android Home | Sleep Pet 仓库 `.tmp` |
| Metro | `8081` | 不使用 |

允许共享的只读工具：

- Android SDK：`D:\codex\work\android\sdk`
- JDK 和已安装的 Android system image
- ADB server 进程，但任何自动脚本都不得执行全局 `adb kill-server`

以下变量只能在 Sleep Pet 启动脚本的当前进程内设置，禁止写入 Windows 用户级或系统级环境：

```text
ANDROID_AVD_HOME=D:\personal\competition\sleep_pet\.android-review\avd
ANDROID_USER_HOME=D:\personal\competition\sleep_pet\.android-review\android-user-home
ANDROID_SERIAL=emulator-5556
TEMP/TMP=D:\personal\competition\sleep_pet\.tmp\...
```

## 3. 当前需要消除的耦合

当前 `tools/android-review/review-env.ps1` 使用 `Tarot_Pixel_6_API_35`，并可从进程、用户环境或共享目录选择 AVD Home。Sleep Pet 因此可能进入 Tarot 的 AVD 数据目录。

当前 `tools/android-review/ensure-emulator.ps1` 在无法精确识别目标进程时，会把系统中唯一的 emulator/qemu 进程作为 Sleep Pet 进程。双项目隔离后禁止这种兜底，否则 Sleep Pet 可能停止或接管 Tarot。

## 4. 实施步骤

### P1. 检查工作区并保护用户改动

1. 读取 Git 状态和相关脚本，不覆盖当前未提交的功能开发。
2. 本任务仅修改 Android review 环境脚本、相关测试/文档和 `.gitignore`。
3. 不执行 `git reset --hard`、AVD `Wipe Data` 或跨项目删除。

### P2. 创建 Sleep Pet 专属 AVD 数据根

1. 在项目内使用 `.android-review/avd` 和 `.android-review/android-user-home`。
2. 将 `.android-review/` 加入 `.gitignore`，不得提交 AVD 镜像和本机状态。
3. 新建幂等的 AVD provision/validation 脚本，或在现有权威 repair 流程中加入同等职责：
   - 目标为 Pixel 6、API 35。
   - AVD 不存在时才创建 `SleepPet_Pixel_6_API_35`。
   - 已存在时只验证，不重建、不清数据。
   - 复用现有 SDK/system image，不复制 Tarot AVD，不下载不明资源。
4. `repair-workstation.ps1` 仍是修复桌面评审入口的唯一权威入口。

### P3. 固定 Sleep Pet 配置

修改 `tools/android-review/review-env.ps1`：

1. AVD 名改为 `SleepPet_Pixel_6_API_35`。
2. serial 固定为 `emulator-5556`，端口固定为 `5556`。
3. AVD Home 必须从 Sleep Pet 项目根派生，不得读取用户级 `ANDROID_AVD_HOME`，不得回退到 `D:\codex\work\android\avd`。
4. Android User Home、PID、日志和临时文件必须归 Sleep Pet 所有。
5. 不在桌面快捷方式中复制 JDK、SDK、AVD 或端口配置；快捷方式继续调用项目权威 launcher。

### P4. 让进程识别严格匹配 AVD 和端口

修改 `tools/android-review/ensure-emulator.ps1`：

1. 只有同时匹配 `-avd SleepPet_Pixel_6_API_35` 与 `-port 5556` 的父进程才属于 Sleep Pet。
2. PID 文件命中后，必须重新验证可执行路径、完整 AVD 名和端口，不能只因 PID 存在就认领。
3. 只可停止已验证父进程及其子进程。
4. 删除“当前只有一个 emulator/qemu 就视为目标”的兜底。
5. 找不到自己的进程时，启动自己的 AVD；不得等待、停止或接管其他 AVD。
6. 恢复流程只能冷启动 Sleep Pet 的 AVD，禁止全局停止 emulator/qemu，禁止 `adb kill-server`。

### P5. 审计所有 ADB 调用

检查 `tools/android-review/` 内所有 ADB 操作。除 `adb devices` 这种枚举外，每条设备命令都必须通过共享有界超时 wrapper，并明确带：

```text
-s emulator-5556
```

重点包括安装 APK、force-stop、启动 Activity、唤醒、解锁、读取 boot 状态、恢复和日志诊断。

### P6. 修复桌面快捷入口

隔离配置完成后运行：

```powershell
.\tools\android-review\repair-workstation.ps1
```

确认 `Sleep Pet Component Gallery` 只启动 `SleepPet_Pixel_6_API_35`，且从当前源码重建并安装 `com.sleeppet.debug`。

### P7. 项目内验证

至少执行：

```powershell
.\gradlew.ps1 :app:assembleDebug
.\gradlew.ps1 :app:testDebugUnitTest
.\tools\android-review\repair-workstation.ps1
```

对所有修改过的 PowerShell 脚本做语法解析检查。运行组件入口并确认 `.tmp/android-review.log`、emulator stdout/stderr 中使用的 AVD、端口和 serial 与资源契约一致。

## 5. 本任务不得执行

- 不得启动、停止、修复或清理 `Tarot_Pixel_6_API_35`。
- 不得在 Tarot AVD 中卸载 Sleep Pet；这由 Tarot 项目在双方独立运行后处理。
- 不得克隆现有 Tarot AVD。
- 不得修改用户级 `ANDROID_AVD_HOME`、`ANDROID_SERIAL`。
- 不得使用未指定 `-s emulator-5556` 的设备命令。
- 不得自动执行 `adb kill-server`。
- 不得按 SDK 根路径或“唯一模拟器”认领进程。

## 6. 完成条件与交接

Sleep Pet 单项目阶段完成时必须报告：

1. 修改文件及每个文件的职责。
2. 实际 AVD Home、AVD 名、端口和 serial。
3. ADB 调用审计结果。
4. PowerShell 语法检查结果。
5. Gradle 命令和精确结果。
6. 桌面快捷入口结果。
7. 启动前后是否观察到任何 Tarot 进程变化。

本阶段通过不等于联合验收通过。Tarot 和 Sleep Pet 两个实施阶段均完成后，必须由独立验收任务按联合验收计划执行；验收任务只报告问题，不跨仓库修复。
