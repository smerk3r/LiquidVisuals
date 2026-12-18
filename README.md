# LiquidVisuals 1.1.0

Client-side visual effects mod for **Minecraft 1.21.11 + Fabric**. Opens with **Right Shift**.

## Owners / credits
- smerk3r
- ItzRealJudelow
- ItzRealJudeloww

## Features
- Dark purple glass-inspired settings screen with ON/OFF controls.
- Ambient sky particles, jump burst rings and landing rings.
- Walking trail, sprint sparks, water bubbles and crouch dust.
- Orbiting magical runes and player aura.
- Three instant presets: Default, Particles and Performance.
- Reduced-motion mode and low-performance mode.
- Settings persist in `.minecraft/config/liquidvisuals.properties`.

## Build
Requirements: JDK 21 and Gradle 9.2.1.

```bash
gradle --no-daemon clean build
```

The installable remapped JAR is named **LiquidVisuals-1.21.11.jar** and is produced in `build/libs/`.

## Download from GitHub Actions
1. Open the [Actions page](https://github.com/smerk3r/LiquidVisuals/actions).
2. Open the latest successful **Build LiquidVisuals** run.
3. In **Artifacts**, download **LiquidVisuals-1.21.11**.
4. Extract the downloaded ZIP and place `LiquidVisuals-1.21.11.jar` into `.minecraft/mods`.

## Install
1. Install Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API for Minecraft 1.21.11.
3. Put `LiquidVisuals-1.21.11.jar` into `.minecraft/mods`.
4. Launch the Fabric 1.21.11 profile and press **Right Shift**.

FPS gains depend on hardware, shaders, world and other mods; no fixed +100 FPS increase is guaranteed.
