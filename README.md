# SU-35 OPT 1.0.0

A lightweight client-side optimization mod for **Minecraft 1.21.11 + Fabric**.

## What it does
- Applies a compact performance profile once when Minecraft starts.
- Caps render distance at 12 chunks and simulation distance at 8 chunks when the current values are higher.
- Reduces entity render distance scaling to 75% when it is higher.
- Disables biome blending, chunk fade-in, ambient occlusion, and entity shadows.
- Saves the changed video settings using Minecraft's normal options file.
- Shows only a small FPS counter in-game.

The mod has **no settings menu, keybinds, decorative effects, extra HUD modules, or gameplay automation**.

## Owners
- smerk3r
- ItzRealJudelow
- ItzRealJudeloww

## Build
Requirements: JDK 21 and Gradle 9.2.1.

```bash
gradle --no-daemon clean build
```

The remapped Fabric mod is produced as `build/libs/SU-35-OPT-1.21.11.jar`.

## Install
1. Install Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API for Minecraft 1.21.11.
3. Put `SU-35-OPT-1.21.11.jar` into `.minecraft/mods`.
4. Launch the Fabric 1.21.11 profile.

FPS gains depend on hardware, resolution, shaders, world, and other installed mods. No fixed FPS increase is guaranteed. The optimization profile lowers some visual settings to reduce rendering load.
