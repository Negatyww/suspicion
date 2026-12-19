# Suspicion

A minimalist (black-and-white) Fabric mod for Minecraft 1.20.1 – a testing tool
for checking anti-cheat detectability and having fun in singleplayer.

## Tech Stack

- Minecraft 1.20.1, Fabric Loader 0.16.9, Fabric API 0.92.2+1.20.1
- Yarn mappings 1.20.1+build.10
- Gradle 8.10.2 (wrapper), Loom 1.7.4, Java 17

## Building

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
.\gradlew.bat build
```

The compiled mod will be available at: `build/libs/suspicion-1.0.0.jar`

## Controls

- `Right Shift` – open/close the menu
- Left Click (LMB) on a module – enable/disable
- Right Click (RMB) on a module – expand settings
- Slider – drag with the mouse

## Feature Roadmap

### Combat
- [x] KillAura (Range, Players Only)
- [x] AimAssist (Range, Speed)
- [x] AutoClicker (CPS)
- [x] TriggerBot (Delay)
- [x] Criticals (auto-jump before attacking)
- [x] HitSelect
- [x] AutoBlock
- [x] TargetStrafe (Radius)
- [x] Reach (Extra Range – mixin)
- [x] Velocity (Reduction – mixin)
- [x] AntiKnockback (mixin)

### Visuals
- [x] PlayerESP (Range)
- [x] 2D ESP (Range – on-screen projected bounding boxes)
- [x] 3D ESP (Range – boxes around all mobs)
- [x] Tracers (Range – lines from the camera to targets)
- [x] Chams (Range – filled boxes visible through walls)
- [x] NameTags (Range – names displayed above mobs/players)
- [x] ChinaHat (Range – cone above the player's head)

### Miscellaneous
- [x] Timer (Speed – mixin)
- [x] Menu / HUD (minimalist black-and-white design, columns + expandable settings)

## Out of Scope

Features designed exclusively to evade detection (Disabler, Packet Manipulation,
Blink, Backtrack) are not implemented.
