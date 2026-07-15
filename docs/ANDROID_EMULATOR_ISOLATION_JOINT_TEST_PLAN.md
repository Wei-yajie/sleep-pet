# Tarot × Sleep Pet Android 模拟器联合验收计划

> 资源契约版本：`SP-TAROT-EMU-ISO-v1`  
> 角色：独立、默认只读的联合验收任务  
> Tarot 实施计划：`D:\codex\work\tarot\docs\ANDROID_EMULATOR_ISOLATION_TAROT_PLAN.md`  
> Sleep Pet 实施计划：`D:\personal\competition\sleep_pet\docs\ANDROID_EMULATOR_ISOLATION_PET_PLAN.md`

## 1. 是否需要第三个项目

不需要创建第三个 App 项目，也不需要复制任何代码到新的 D 盘目录。

推荐在两个实施任务都完成后，新开一个 Codex 对话，仍选择现有的 Sleep Pet 项目 `D:\personal\competition\sleep_pet`，要求它阅读本文件并执行“只读联合验收”。该对话可以按本文件明确授权读取 `D:\codex\work\tarot` 和运行两个项目已有的验证脚本，但不得修改任一仓库。

也可以由当前 Sleep Pet 对话继续验收；新开独立对话的优势是上下文更干净、不会把实施假设当成验收证据。第三个项目反而会引入第三套路径、缓存和配置所有权，因此不建议。

## 2. 资源契约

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

允许共享 Android SDK、JDK、system image 和 ADB server；两个项目的自动流程都不得调用全局 `adb kill-server`。

## 3. 验收任务权限与停止条件

验收任务可以：

- 读取两个仓库、配置、日志和进程命令行。
- 运行两个项目已有的 doctor、build、test、launcher 和 repair 命令。
- 启动、停止各自已明确归属的 AVD。
- 使用带明确 `-s` 的 ADB 命令读取状态。

验收任务不得：

- 修改任一仓库文件。
- 自动修复失败项。
- 执行 `Wipe Data`、`git reset` 或全局 `adb kill-server`。
- 改变用户级或系统级环境变量。
- 在归属不清时停止进程、卸载应用或清除数据。

遇到失败时记录证据并按第 9 节路由回对应项目。只有双方修复后才能重新执行完整验收。

## 4. 前置条件

开始联合验收前确认：

1. Tarot 实施任务已报告完成，并提供命令结果。
2. Sleep Pet 实施任务已报告完成，并提供命令结果。
3. 两个仓库的未提交改动已识别，不把用户现有改动当作隔离任务产物。
4. 两个 AVD 均已创建，但当前可以先保持关闭。
5. 不存在尚未确认归属的 emulator/qemu 进程。

任一前置条件不满足时，不进入破坏性或恢复测试。

## 5. 静态配置审计

### T1. 三份资源契约一致

逐项比较三份计划中的 AVD 名、AVD Home、端口、serial、包名和所有权。任何差异均判定失败，不能自行选择其中一个值。

### T2. Tarot 脚本审计

检查 `D:\codex\work\tarot\scripts`：

- 配置只有一个权威来源；本机值在未提交的 local config 中。
- 启动命令明确包含 `-avd Tarot_Pixel_6_API_35 -port 5554`。
- 所有设备 ADB 操作限定 `emulator-5554`。
- Expo 进程环境限定 `ANDROID_SERIAL=emulator-5554`。
- 自动路径不调用 `adb kill-server`。
- 停止逻辑不按 SDK/BaseDir 或“唯一模拟器”批量认领。
- PID 使用前验证 AVD 与端口。

### T3. Sleep Pet 脚本审计

检查 `D:\personal\competition\sleep_pet\tools\android-review`：

- AVD Home 从 Sleep Pet 项目根推导。
- 不读取或回退到 Tarot AVD Home。
- 启动命令明确包含 `-avd SleepPet_Pixel_6_API_35 -port 5556`。
- 所有设备 ADB 操作限定 `emulator-5556`。
- 自动路径不调用 `adb kill-server`。
- 已删除单一 emulator/qemu 的兜底认领。
- PID 使用前验证 AVD 与端口。

### T4. 环境与数据目录

确认：

- Tarot 与 Sleep Pet 的 AVD Home 是不同绝对路径。
- Sleep Pet `.android-review/` 已被 Git 忽略。
- 两边 PID、日志和临时文件不写入对方仓库。
- `ANDROID_AVD_HOME` 与 `ANDROID_SERIAL` 没有被隔离任务写入用户级或系统级环境。

如果机器原本就存在这些全局变量，只报告，不自动删除；由用户确认后另行处理。

## 6. 运行时身份验证

以下示例使用共享 SDK 的 ADB；如本机配置给出另一合法 SDK，使用项目实际解析出的同一个 `adb.exe`。

```powershell
$Adb = "D:\codex\work\android\sdk\platform-tools\adb.exe"
& $Adb devices -l
& $Adb -s emulator-5554 emu avd name
& $Adb -s emulator-5556 emu avd name
```

预期：

```text
emulator-5554 -> Tarot_Pixel_6_API_35
emulator-5556 -> SleepPet_Pixel_6_API_35
```

记录两个设备的 boot id，作为后续“未被重启”的证据：

```powershell
& $Adb -s emulator-5554 shell cat /proc/sys/kernel/random/boot_id
& $Adb -s emulator-5556 shell cat /proc/sys/kernel/random/boot_id
```

## 7. 应用与数据归属验证

执行只读检查：

```powershell
& $Adb -s emulator-5554 shell pm path host.exp.exponent
& $Adb -s emulator-5554 shell pm path com.sleeppet.debug
& $Adb -s emulator-5554 shell pm path com.sleeppet

& $Adb -s emulator-5556 shell pm path com.sleeppet.debug
& $Adb -s emulator-5556 shell pm path host.exp.exponent
& $Adb -s emulator-5556 shell pm path com.tarotjournal.prototype
```

预期：

- Tarot AVD 存在 `host.exp.exponent`；standalone Tarot 包可以存在或尚未安装。
- Tarot AVD 不存在 Sleep Pet Debug/Release 包。
- Sleep Pet AVD 存在 `com.sleeppet.debug`。
- Sleep Pet AVD 不存在 Expo Go和Tarot standalone 包。

发现历史交叉安装时联合验收判定失败，但验收任务不得自行卸载：

- Tarot AVD 中的 Sleep Pet 包交给 Tarot 任务处理。
- Sleep Pet AVD 中的 Expo/Tarot 包交给 Sleep Pet 任务处理。

## 8. 双向不干扰测试

每一步都记录两个 serial、boot id和目标 emulator 父进程 PID。

### T5. 同时运行

1. 用 Tarot 权威入口启动 Tarot。
2. 用 Sleep Pet 权威入口启动 Sleep Pet。
3. 确认两个 serial 同时为 `device`，AVD 名正确。
4. 确认 Tarot Metro/Expo 与 Sleep Pet Component Gallery 均可使用。

### T6. Tarot 操作不得影响 Sleep Pet

1. 记录 Sleep Pet boot id和PID。
2. 再次运行 Tarot 启动/快捷入口。
3. 运行 Tarot doctor、ADB检查和Expo启动。
4. 关闭并重启 Tarot 自己的 AVD，测试 Tarot 的目标恢复路径。
5. 确认 Sleep Pet始终在线、boot id不变、PID不变、组件页仍可操作。

### T7. Sleep Pet 操作不得影响 Tarot

1. 记录 Tarot boot id和PID以及Metro状态。
2. 运行 `repair-workstation.ps1` 和 Sleep Pet Component Gallery快捷入口。
3. 触发 Sleep Pet自己允许的冷启动恢复路径。
4. 确认 Tarot始终在线、boot id不变、PID不变、Expo/Metro仍可使用。

### T8. 安装与应用控制范围

1. Sleep Pet重新构建并安装 Debug APK。
2. 确认安装只发生在 `emulator-5556`。
3. Tarot执行自己的 Expo Go检查/打开流程。
4. 确认所有 `adb reverse` 和深链只发生在 `emulator-5554`。
5. 双方各自 force-stop/重开应用时，另一方的前台应用和设备状态不变。

### T9. 快捷入口与重启回归

1. 分别单独运行两个桌面快捷入口。
2. 同时运行两个快捷入口。
3. 关闭两个 AVD 后再以相反顺序启动。
4. 条件允许时重启 Windows 后重复一次。
5. 任一入口都不得依赖“系统中只有一个模拟器”。

## 9. 失败路由

| 失败类型 | 返回任务 |
|---|---|
| Tarot 端口、ADB、进程清理、Expo 目标错误 | Tarot 实施任务 |
| Sleep Pet AVD、ADB、恢复、快捷入口错误 | Sleep Pet 实施任务 |
| 三份资源契约不一致 | 两个实施任务先共同更新契约 |
| 全局 ADB server故障 | 暂停双方，作为明确的全局人工维护处理 |
| SDK/JDK 公共工具损坏 | 暂停双方，单独修复共享工具链，不混入任何 App修改 |

验收任务不得为了快速通过而直接编辑失败方文件。

## 10. 最终通过标准

只有以下条件全部满足，才可报告联合验收通过：

1. 两个 AVD 的名称、数据目录、端口和serial完全符合契约。
2. 两个 AVD可同时运行。
3. 启动、停止或恢复任一 AVD不会改变另一个 AVD的PID和boot id。
4. 两个项目的设备ADB操作始终限定自己的serial。
5. 自动流程不执行全局 `adb kill-server`。
6. 两边不存在交叉安装的项目应用。
7. 两个桌面入口单独、同时及反向启动顺序均通过。
8. Sleep Pet规定的Gradle构建和测试通过。
9. Tarot规定的doctor/typecheck及当前可用验证通过。
10. 两边应用状态在正常重启后保持，且没有使用AVD Wipe Data。

## 11. 验收报告格式

最终报告必须包含：

1. 契约值实测表。
2. 两个 serial、AVD名、PID和boot id证据。
3. 静态脚本审计结果。
4. 应用包归属结果。
5. T1-T9逐项通过/失败。
6. 所有命令及精确退出结果。
7. 未执行项目及原因。
8. 最终结论：`PASS` 或 `FAIL`。

不得用“看起来正常”“应该隔离”代替证据。
