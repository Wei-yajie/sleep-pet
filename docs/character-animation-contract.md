# Character Animation Contract

This document is the stable contract between Sleep Pet product code and future
character animation assets. Business screens describe which character is shown
and which public state it is in; the character component decides whether to use
static fallback art or an animation runtime.

## Current Phase

The app currently uses static PNG fallback assets cropped from the character
reference sheet. Do not add Rive, Lottie, Spine, or another animation runtime
until the animation files are available and a separate issue requests it.

## Public Component

Business UI should render characters through `CharacterAvatar`.

Existing `PetAvatar` and `PetAppearance` are compatibility wrappers around
`CharacterAvatar` so older call sites do not duplicate asset-loading logic.

Screens must not:

- Import `.riv` files directly.
- Reference state-machine names directly.
- Maintain their own state-id mapping.
- Load character image resources directly.
- Branch on the animation runtime.

## Characters

- `DOG`
- `CAT`
- `JELLYFISH`

## Public States

| State | State ID |
|---|---:|
| `NORMAL` | 0 |
| `YAWNING` | 1 |
| `WAITING_SITTING` | 2 |
| `WAITING_WITH_PILLOW` | 3 |
| `WAITING_WITH_BLANKET` | 4 |
| `WAITING_AT_SCREEN_EDGE` | 5 |
| `SLEEPING_CURLED` | 6 |
| `SLEEPING_WITH_FLOWER` | 7 |

## Rive Contract

Future Rive assets should keep this contract:

- State machine: `CharacterStateMachine`
- Number input: `stateId`
- Trigger inputs:
  - `triggerTap`
  - `triggerYawn`
  - `triggerWakeUp`
  - `triggerEnter`
  - `triggerExit`
- Boolean inputs:
  - `isSleeping`
  - `isReducedMotion`
  - `isPaused`

Each character should have one file:

- `dog.riv`
- `cat.riv`
- `jellyfish.riv`

The three files must expose the same state machine and input names.

## Static Fallback Rules

Static fallback assets stay centralized in `CharacterAvatarAssets`.

Fallbacks must:

- Cover every public character and state pair.
- Use the same public state names as the animation contract.
- Avoid business-page-specific resource references.
- Render when reduced motion is requested or animation loading fails.

## Accessibility Rules

- Important character states need semantic text or supporting UI copy.
- Decorative characters can opt out of accessibility semantics.
- Reduced motion must fall back to static art.
- Character animation must not block business actions.
