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
- GUI click sound toggle.
- Three instant presets: Default, Particles and Performance.
- Reduced-motion mode and low-performance mode.
- Settings persist in `.minecraft/config/liquidvisuals.properties`.

## Build
Requirements: JDK 21 and Gradle 9.2.1.

```bash
gradle build
```
The remapped mod JAR is produced in `build/libs/`. GitHub Actions also builds the project and uploads the JAR artifact.

## Install
1. Install Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API for Minecraft 1.21.11.
3. Put `LiquidVisuals-1.1.0.jar` from `build/libs/` into `.minecraft/mods`.
4. Launch the Fabric 1.21.11 profile and press **Right Shift**.

## Status
Source project uploaded. The first GitHub Actions run will verify compilation and produce the JAR artifact.
