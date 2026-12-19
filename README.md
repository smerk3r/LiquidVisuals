# SU-35 OPT 1.1.0

Client-side performance mod for **Minecraft 1.21.11 + Fabric**.

## Required dependencies
- Fabric Loader 0.18.4 or newer
- Fabric API for Minecraft 1.21.11
- **Sodium 0.8.15 or newer** (required; installed separately)

## Included
- Compact performance profile applied once at client startup.
- FPS counter centered at the top of the screen.
- Liquidum surface snapshot cache, ported into SU-35 OPT. Chunks are captured only after the client receives them; compact height/block snapshots are written asynchronously to `.minecraft/config/su35opt/cache/`.
- No Liquidum second JAR, no settings menu, no keybinds, no decorative effects, and no gameplay automation.

## Important limits
The cache is local metadata only. It does not replay or render distant/phantom chunks, increase server view distance, or make a server send chunks faster. The cache currently records surface height and top-block IDs for chunks already loaded by Minecraft.

Entity/item occlusion culling and piston render caching are not enabled in this build. They need separate compatibility work and testing; piston optimization must never interfere with redstone or block updates. This release does not claim those features are implemented.

FPS depends on hardware, resolution, shaders, world, and other mods. 500 FPS cannot be guaranteed; no benchmark result is claimed without a controlled test.

## Install
1. Install Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API for Minecraft 1.21.11.
3. Install Sodium 0.8.15 or newer for Minecraft 1.21.11.
4. Put only `SU-35-OPT-1.21.11.jar` into `.minecraft/mods`.

## Build
Requires JDK 21 and Gradle 9.2.1.

```bash
gradle --no-daemon clean build
```

Output: `build/libs/SU-35-OPT-1.21.11.jar`.
