# App 角色动画组件实施方案

## 1. 目标

将现有角色设定图中的狗、猫、水母形象用于 App，并满足以下要求：

- 角色不是静态图片，后续需要持续增加动作。
- 同一角色和动作可以在多个页面复用。
- 业务页面不直接依赖具体动画技术。
- 资源可以独立替换和升级。
- 组件需要兼顾性能、可访问性和降级方案。
- 使用 Codex 开发时尽量减少重复上下文和 Token 消耗。

---

## 2. 当前素材分析

现有图片包含：

- 3 个角色：
  - Dog
  - Cat
  - Jellyfish
- 8 个状态：
  - `normal`
  - `yawning`
  - `waiting_sitting`
  - `waiting_with_pillow`
  - `waiting_with_blanket`
  - `waiting_at_screen_edge`
  - `sleeping_curled`
  - `sleeping_with_flower`

当前图片适合作为：

- 角色视觉参考。
- 关键姿势参考。
- MVP 阶段的静态占位图。
- 动画制作前的状态定义图。

当前图片不适合作为最终动画资源，原因包括：

- 背景、标题和分隔线已经合并在整张图片中。
- 角色身体、表情和道具没有分层。
- 被毯子、枕头遮挡的身体部分不存在。
- 每个状态的位置、留白和锚点不统一。
- 无法直接制作自然的眨眼、呼吸、摆尾、打哈欠和姿势过渡。

---

## 3. 推荐技术方案

推荐使用以下结构：

```text
角色设定图
    ↓
拆分或重绘可动部件
    ↓
Rive 动画与状态机
    ↓
CharacterAvatar 统一组件
    ↓
业务页面只传角色和状态
```

推荐组合：

```text
Rive 动画资源
+
静态 WebP fallback
+
统一 CharacterAvatar 组件
+
动画接口协议文档
```

### 3.1 为什么优先使用 Rive

Rive 适合 App 内的交互式角色动画，优势包括：

- 支持骨骼、关键帧和状态机。
- 可以封装多个动作和状态。
- 业务代码只需要传入状态。
- 适合点击、等待、睡眠、唤醒等交互。
- 资源更新时不需要修改所有业务页面。
- 支持常见 Web、移动端和跨平台运行时。

### 3.2 其他可选方案

| 方案 | 适用场景 | 扩展性 | 实施成本 |
|---|---|---:|---:|
| PNG/WebP 状态切换 | 快速 MVP、静态占位 | 低 | 低 |
| Rive | App 角色、状态动画、交互组件 | 高 | 中 |
| Spine | 游戏角色、复杂骨骼和换装 | 高 | 中高 |
| 逐帧动画 | 固定高质量动画 | 中 | 高 |
| Lottie | 固定矢量动画、弱交互 | 中 | 中 |

---

## 4. 美术资源拆分规则

## 4.1 狗和猫

建议至少拆分为：

```text
body
head
left_ear
right_ear
left_eye
right_eye
eyelids
nose
mouth_closed
mouth_open
tongue
left_cheek
right_cheek
front_paw_left
front_paw_right
back_leg
tail
collar
bell
ribbon
```

## 4.2 水母

建议至少拆分为：

```text
head_dome
face
left_eye
right_eye
mouth
cheeks
tentacle_01
tentacle_02
tentacle_03
tentacle_04
tentacle_05
tentacle_06
tentacle_07
tentacle_08
ribbon
```

## 4.3 道具

道具需要单独拆分：

```text
pillow
blanket_front
blanket_back
sleep_hat
flower
screen_edge
zzz
```

毯子建议使用三层关系：

```text
blanket_back
character
blanket_front
```

这样角色可以自然表现为“钻进毯子”。

---

## 5. 统一画板与坐标规范

建议三个角色使用相同规范：

```text
画板尺寸：512 × 512
角色中心锚点：x = 256
角色脚底基线：y = 440
默认朝向：正面
安全边距：32px
导出比例：1x
```

要求：

- 不同状态必须共享相同画板尺寸。
- 不允许通过增加透明留白改变角色位置。
- 角色位移通过动画实现。
- 枕头、毯子、花朵等道具也使用固定锚点。
- 所有角色状态使用一致的命名方式。

---

## 6. 需要补画的内容

原图中不存在但动画必须使用的内容，需要单独补画：

- 毯子下方的身体。
- 枕头后方的前腿。
- 睡觉时被压住的尾巴。
- 张嘴状态下的口腔和舌头。
- 闭眼状态下的眼皮。
- 屏幕边缘状态下被裁掉的另一半身体。
- 坐姿到睡姿之间的过渡姿势。
- 各部件连接区域的隐藏部分。

自动抠图只能用于初步拆分，不能代替补画和清理。

---

## 7. 动画资源组织

推荐每个角色一个独立文件：

```text
assets/
  characters/
    dog.riv
    cat.riv
    jellyfish.riv
```

三个文件必须使用相同状态机名称：

```text
CharacterStateMachine
```

统一动作名称：

```text
idle
yawn
waiting_sitting
waiting_pillow
waiting_blanket
waiting_screen_edge
sleeping_curled
sleeping_flower
blink
breathing
look_left
look_right
tap_reaction
enter
exit
```

---

## 8. 状态机设计

## 8.1 持续状态

建议使用 `stateId` 控制持续状态：

```text
0 normal
1 yawning
2 waiting_sitting
3 waiting_with_pillow
4 waiting_with_blanket
5 waiting_at_screen_edge
6 sleeping_curled
7 sleeping_with_flower
```

## 8.2 Trigger

瞬时动作使用 Trigger：

```text
triggerTap
triggerYawn
triggerWakeUp
triggerEnter
triggerExit
```

## 8.3 Boolean

辅助控制可以使用 Boolean：

```text
isSleeping
isReducedMotion
isPaused
```

## 8.4 推荐状态关系

```text
idle
 ├── yawn
 ├── waiting_sitting
 ├── waiting_pillow
 ├── waiting_blanket
 ├── waiting_screen_edge
 ├── sleeping_curled
 └── sleeping_flower
```

基础循环动作可以与主状态并行：

```text
breathing
blink
tail_motion
tentacle_motion
```

---

## 9. App 组件设计

业务页面只允许使用统一组件：

```tsx
<CharacterAvatar
  character="cat"
  state="waiting_with_pillow"
  size={160}
/>
```

业务页面不应该：

- 直接导入 `.riv` 文件。
- 直接使用 Rive Runtime API。
- 直接操作状态机名称。
- 在页面中维护 `stateId` 映射。
- 在多个页面重复资源加载逻辑。

---

## 10. TypeScript 接口建议

```ts
export type CharacterKind =
  | 'dog'
  | 'cat'
  | 'jellyfish';

export type CharacterState =
  | 'normal'
  | 'yawning'
  | 'waiting_sitting'
  | 'waiting_with_pillow'
  | 'waiting_with_blanket'
  | 'waiting_at_screen_edge'
  | 'sleeping_curled'
  | 'sleeping_with_flower';

export interface CharacterAvatarProps {
  character: CharacterKind;
  state: CharacterState;
  size?: number;
  loop?: boolean;
  paused?: boolean;
  reducedMotion?: boolean;
  onAnimationEnd?: () => void;
  onPress?: () => void;
}
```

---

## 11. 状态映射

状态映射只能集中维护：

```ts
export const stateIds = {
  normal: 0,
  yawning: 1,
  waiting_sitting: 2,
  waiting_with_pillow: 3,
  waiting_with_blanket: 4,
  waiting_at_screen_edge: 5,
  sleeping_curled: 6,
  sleeping_with_flower: 7,
} as const;
```

角色资源映射：

```ts
export const characterAssets = {
  dog: require('../../../assets/characters/dog.riv'),
  cat: require('../../../assets/characters/cat.riv'),
  jellyfish: require('../../../assets/characters/jellyfish.riv'),
} as const;
```

静态降级资源：

```ts
export const fallbackAssets = {
  dog: require('../../../assets/characters/fallback/dog.webp'),
  cat: require('../../../assets/characters/fallback/cat.webp'),
  jellyfish: require('../../../assets/characters/fallback/jellyfish.webp'),
} as const;
```

---

## 12. 推荐目录结构

```text
src/
  components/
    character-avatar/
      CharacterAvatar.tsx
      CharacterAvatar.types.ts
      CharacterAvatar.assets.ts
      CharacterAvatar.controller.ts
      CharacterAvatar.fallback.tsx
      CharacterAvatar.test.tsx
      index.ts
      README.md

assets/
  characters/
    dog.riv
    cat.riv
    jellyfish.riv
    fallback/
      dog.webp
      cat.webp
      jellyfish.webp

docs/
  character-animation-contract.md

AGENTS.md
```

---

## 13. 组件内部职责

### `CharacterAvatar.tsx`

负责：

- 接收公开属性。
- 渲染动画或静态 fallback。
- 控制加载状态。
- 暴露统一交互事件。

### `CharacterAvatar.types.ts`

负责：

- 角色类型。
- 状态类型。
- 组件公开接口。
- 禁止业务层使用的内部类型。

### `CharacterAvatar.assets.ts`

负责：

- 动画资源映射。
- fallback 资源映射。
- 资源缓存键。

### `CharacterAvatar.controller.ts`

负责：

- 状态转换。
- `stateId` 映射。
- Trigger 触发。
- 暂停和恢复。
- Reduced Motion 处理。

### `CharacterAvatar.fallback.tsx`

负责：

- 动画加载失败时显示静态资源。
- Reduced Motion 模式下显示静态资源。
- 列表快速滚动时显示低成本资源。

---

## 14. 性能规则

角色动画组件至少需要满足：

1. 滚动出屏幕后暂停。
2. App 进入后台后暂停。
3. 同一动画资源只加载一次。
4. 列表页先展示静态 fallback。
5. 进入可视区域后再加载动画。
6. 避免同时播放大量角色动画。
7. 动画加载失败时显示静态 WebP。
8. 遵守系统 Reduced Motion 设置。
9. 页面卸载后释放监听器。
10. 不在 React render 中重复创建控制器。
11. 不在业务页面重复初始化动画运行时。
12. 尺寸由容器控制，不导出多套重复资源。

---

## 15. 无障碍规则

需要支持：

- Reduced Motion。
- 图片替代文本或语义标签。
- 角色点击区域不小于项目最小触控尺寸。
- 纯装饰角色不进入无障碍焦点。
- 重要状态不能只通过动画表达。
- 动画不能阻挡业务操作。
- 睡眠、错误、等待等状态需要有文字或 UI 辅助表达。

---

## 16. MVP 实施方案

在 Rive 动画完成前，可以先完成静态版本。

### 阶段 1

从原图裁出每个状态：

```text
dog/
  normal.webp
  yawning.webp
  waiting_sitting.webp
  waiting_with_pillow.webp
  waiting_with_blanket.webp
  waiting_at_screen_edge.webp
  sleeping_curled.webp
  sleeping_with_flower.webp
```

猫和水母使用相同结构。

用途：

- 先实现组件 API。
- 验证页面布局。
- 作为 fallback。
- 等待动画制作时不阻塞开发。

### 阶段 2

先只制作一个角色，例如猫：

```text
normal
yawning
waiting_sitting
sleeping_curled
```

先验证完整链路：

```text
Rive 文件
→ App 加载
→ 状态切换
→ 点击交互
→ 页面暂停
→ fallback
→ Reduced Motion
```

### 阶段 3

补全其他状态和角色：

```text
dog.riv
cat.riv
jellyfish.riv
```

三个文件保持完全相同的：

- 状态机名称。
- 输入名称。
- Trigger 名称。
- 状态编号。
- 动作语义。

---

## 17. `character-animation-contract.md` 示例

```md
# Character Animation Contract

## State machine

CharacterStateMachine

## Number input

- stateId

## Trigger inputs

- triggerTap
- triggerYawn
- triggerWakeUp
- triggerEnter
- triggerExit

## Boolean inputs

- isSleeping
- isReducedMotion
- isPaused

## State IDs

- 0 normal
- 1 yawning
- 2 waiting_sitting
- 3 waiting_with_pillow
- 4 waiting_with_blanket
- 5 waiting_at_screen_edge
- 6 sleeping_curled
- 7 sleeping_with_flower

## Assets

- dog.riv
- cat.riv
- jellyfish.riv
```

---

## 18. `AGENTS.md` 建议内容

将稳定规则放进仓库根目录的 `AGENTS.md`，避免每次向 Codex 重复描述。

```md
# Character component rules

- Follow the existing project architecture and design tokens.
- Character animations must only be accessed through CharacterAvatar.
- Do not import .riv files directly from screens or feature modules.
- Public states are defined in CharacterAvatar.types.ts.
- Runtime-specific state names belong in CharacterAvatar.controller.ts.
- Always provide a static fallback.
- Pause animations while off-screen or while the app is inactive.
- Respect reduced-motion accessibility settings.
- Do not add dependencies without explaining why.
- Make the smallest possible change.
- Run the existing lint, typecheck, and relevant tests.
- Do not modify unrelated files.
```

---

## 19. Codex 低 Token 工作流

原则：

- 将永久规则写入 `AGENTS.md`。
- 将动画接口写入独立协议文件。
- 每次只让 Codex 完成一个小阶段。
- 不让 Codex反复读取整套设计文档。
- 不一次性要求完成所有动画、组件和页面迁移。
- 提示词只描述变化，不重复稳定规则。
- 限制修改范围。
- 要求先读取指定文件。
- 要求输出实际修改和测试结果，不重复解释背景。

---

## 20. Codex Prompt：第一阶段

只实现公开接口和静态 fallback：

```text
Read AGENTS.md and docs/character-animation-contract.md.

Implement the CharacterAvatar public component using the existing project
patterns. For now render only the static fallback assets.

Requirements:
- Do not add the animation dependency yet.
- Add public types.
- Add centralized asset mapping.
- Add focused tests.
- Do not modify unrelated files.
- Run the relevant checks.
```

---

## 21. Codex Prompt：第二阶段

接入 Rive：

```text
Read AGENTS.md and docs/character-animation-contract.md.

Replace the internals of CharacterAvatar with the Rive runtime.

Requirements:
- Preserve the existing public API.
- Preserve static fallback behavior.
- Add asset caching.
- Pause while off-screen.
- Pause while the app is inactive.
- Respect reduced-motion settings.
- Do not modify existing callers.
- Run focused tests and typecheck.
```

---

## 22. Codex Prompt：第三阶段

迁移业务页面：

```text
Read AGENTS.md and docs/character-animation-contract.md.

Find screens that directly render character images.

Replace them with CharacterAvatar one screen at a time.

Requirements:
- Do not change layout.
- Do not change business logic.
- Use the closest matching public state.
- Do not import .riv files from screens.
- Run the relevant tests.
```

---

## 23. Codex Prompt：新增角色

```text
Read AGENTS.md and docs/character-animation-contract.md.

Add the new character asset to CharacterAvatar.

Requirements:
- Reuse the existing public state contract.
- Only update centralized asset mappings and related tests.
- Do not add character-specific logic to screens.
- Do not modify unrelated files.
```

---

## 24. Codex Prompt：新增动作

```text
Read AGENTS.md and docs/character-animation-contract.md.

Add the new public character state.

Requirements:
- Update the shared CharacterState type.
- Update the centralized state mapping.
- Update fallback mapping if required.
- Add focused tests.
- Preserve backward compatibility.
- Do not modify unrelated screens unless the task explicitly requires it.
```

---

## 25. 验收清单

### 资源

- [ ] 三个角色使用相同状态命名。
- [ ] 所有角色使用统一画板和锚点。
- [ ] 毯子、枕头、花朵等道具独立分层。
- [ ] 被遮挡身体部分已补画。
- [ ] 每个角色有静态 fallback。
- [ ] `.riv` 文件命名统一。

### 组件

- [ ] 业务页面只使用 `CharacterAvatar`。
- [ ] 页面不直接导入 `.riv`。
- [ ] 状态映射集中维护。
- [ ] 动画加载失败时不显示空白。
- [ ] App 后台时暂停。
- [ ] 组件不可见时暂停。
- [ ] 支持 Reduced Motion。
- [ ] 支持点击触发。
- [ ] 支持卸载和资源释放。

### 工程

- [ ] `AGENTS.md` 已加入项目规则。
- [ ] `character-animation-contract.md` 已固定接口。
- [ ] 类型检查通过。
- [ ] 相关测试通过。
- [ ] 未修改无关文件。
- [ ] 新动作不要求业务页面了解运行时细节。

---

## 26. 最终架构

```text
CharacterAvatar
    ├── Public Types
    ├── State Controller
    ├── Rive Runtime Adapter
    ├── Static WebP Fallback
    ├── Visibility Control
    ├── App Lifecycle Control
    └── Reduced Motion Control

Animation Assets
    ├── dog.riv
    ├── cat.riv
    └── jellyfish.riv

Documentation
    ├── AGENTS.md
    └── character-animation-contract.md
```

最终原则：

```text
业务层描述“角色是谁、处于什么状态”
动画层决定“角色具体怎样动”
```

这样可以确保：

- 角色可以持续增加动作。
- 角色可以在多个页面复用。
- 动画技术可以替换。
- App 代码不会与素材强耦合。
- Codex 每次只需读取少量稳定规则。
- 后续维护成本和 Token 消耗更低。
