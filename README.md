# VisualCraft 0.1.0

Client-side Minecraft Java mod for Fabric 1.21.1. VisualCraft is focused on smooth interface animations while preserving the vanilla visual style.

## Current foundation
- Fabric client entrypoint and Right Shift settings keybind.
- Persistent JSON configuration (`config/visualcraft.json`).
- Time-based animation primitive with Linear, Ease Out Cubic, Ease In-Out Cubic and Smooth Step easing.
- Vanilla-styled settings screen with animated entrance and live preview.
- Toggles for chat, interface and inventory animation systems, plus animation speed setting.

## Build
Requirements: JDK 21 and Gradle 8.10.x (Fabric Loom 1.9).

```bash
gradle build
```

The mod JAR will be in `build/libs/`.

## Install
Install Fabric Loader for Minecraft 1.21.1, then place `visualcraft-1.0.0.jar` in the `.minecraft/mods` folder. Fabric API is required.

Open settings in-game with **Right Shift**.

## Development roadmap
This is the first source foundation, not the finished animation feature set. Next implementation stages:
1. Chat message insertion/removal and scroll interpolation.
2. Chat input and command suggestion transitions.
3. Screen open/close and button hover/press transitions.
4. Inventory slot/item movement interpolation and stack merge/split feedback.
5. Compatibility testing with other HUD and UI mods.
