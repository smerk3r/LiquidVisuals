package dev.liquidmods.liquidvisuals.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class VisualsConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("liquidvisuals.properties");
    private static final Properties VALUES = new Properties();

    public static boolean skyParticles = true;
    public static boolean jumpBurst = true;
    public static boolean landingRing = true;
    public static boolean walkingTrail = false;
    public static boolean playerAura = false;
    public static boolean guiSounds = true;
    public static boolean reducedMotion = false;
    public static boolean sprintTrail = true;
    public static boolean waterBubbles = true;
    public static boolean sneakDust = false;
    public static boolean orbitingRunes = false;
    public static boolean lowPerformance = false;
    public static boolean showHud = true;
    public static boolean showArmor = true;
    public static boolean showCoords = true;
    public static boolean showPing = true;
    public static boolean showFps = true;
    public static boolean showBrand = true;
    public static boolean autoSprint = false;
    public static boolean guiAnimations = true;
    public static boolean showKeystrokes = false;
    public static boolean showClock = false;
    public static boolean showDirection = false;
    public static boolean showTotems = false;
    public static boolean showActiveModules = false;
    public static float particleDensity = 0.65f;

    // Each HUD widget has its own saved position.
    public static int brandX = 8, brandY = 8;
    public static int fpsX = 8, fpsY = 32;
    public static int pingX = 64, pingY = 32;
    public static int coordsX = 8, coordsY = 56;
    public static int armorX = 8, armorY = 80;

    private VisualsConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (InputStream input = Files.newInputStream(FILE)) {
            VALUES.clear();
            VALUES.load(input);
            skyParticles = bool("skyParticles", skyParticles);
            jumpBurst = bool("jumpBurst", jumpBurst);
            landingRing = bool("landingRing", landingRing);
            walkingTrail = bool("walkingTrail", walkingTrail);
            playerAura = bool("playerAura", playerAura);
            guiSounds = bool("guiSounds", guiSounds);
            reducedMotion = bool("reducedMotion", reducedMotion);
            sprintTrail = bool("sprintTrail", sprintTrail);
            waterBubbles = bool("waterBubbles", waterBubbles);
            sneakDust = bool("sneakDust", sneakDust);
            orbitingRunes = bool("orbitingRunes", orbitingRunes);
            lowPerformance = bool("lowPerformance", lowPerformance);
            showHud = bool("showHud", showHud);
            showArmor = bool("showArmor", showArmor);
            showCoords = bool("showCoords", showCoords);
            showPing = bool("showPing", showPing);
            showFps = bool("showFps", showFps);
            showBrand = bool("showBrand", showBrand);
            autoSprint = bool("autoSprint", autoSprint);
            guiAnimations = bool("guiAnimations", guiAnimations);
            showKeystrokes = bool("showKeystrokes", showKeystrokes);
            showClock = bool("showClock", showClock);
            showDirection = bool("showDirection", showDirection);
            showTotems = bool("showTotems", showTotems);
            showActiveModules = bool("showActiveModules", showActiveModules);
            particleDensity = Math.max(0.1f, Math.min(1.0f, number("particleDensity", 0.65f)));
            brandX = integer("brandX", 8); brandY = integer("brandY", 8);
            fpsX = integer("fpsX", 8); fpsY = integer("fpsY", 32);
            pingX = integer("pingX", 64); pingY = integer("pingY", 32);
            coordsX = integer("coordsX", 8); coordsY = integer("coordsY", 56);
            armorX = integer("armorX", 8); armorY = integer("armorY", 80);
        } catch (IOException | NumberFormatException ignored) {
            // Keep safe defaults if the config is malformed.
        }
    }

    private static boolean bool(String key, boolean fallback) {
        return Boolean.parseBoolean(VALUES.getProperty(key, Boolean.toString(fallback)));
    }

    private static int integer(String key, int fallback) {
        return Integer.parseInt(VALUES.getProperty(key, Integer.toString(fallback)));
    }

    private static float number(String key, float fallback) {
        return Float.parseFloat(VALUES.getProperty(key, Float.toString(fallback)));
    }

    public static void resetHudPositions() {
        brandX = 8; brandY = 8;
        fpsX = 8; fpsY = 32;
        pingX = 64; pingY = 32;
        coordsX = 8; coordsY = 56;
        armorX = 8; armorY = 80;
        save();
    }

    public static void save() {
        VALUES.setProperty("skyParticles", Boolean.toString(skyParticles));
        VALUES.setProperty("jumpBurst", Boolean.toString(jumpBurst));
        VALUES.setProperty("landingRing", Boolean.toString(landingRing));
        VALUES.setProperty("walkingTrail", Boolean.toString(walkingTrail));
        VALUES.setProperty("playerAura", Boolean.toString(playerAura));
        VALUES.setProperty("guiSounds", Boolean.toString(guiSounds));
        VALUES.setProperty("reducedMotion", Boolean.toString(reducedMotion));
        VALUES.setProperty("sprintTrail", Boolean.toString(sprintTrail));
        VALUES.setProperty("waterBubbles", Boolean.toString(waterBubbles));
        VALUES.setProperty("sneakDust", Boolean.toString(sneakDust));
        VALUES.setProperty("orbitingRunes", Boolean.toString(orbitingRunes));
        VALUES.setProperty("lowPerformance", Boolean.toString(lowPerformance));
        VALUES.setProperty("showHud", Boolean.toString(showHud));
        VALUES.setProperty("showArmor", Boolean.toString(showArmor));
        VALUES.setProperty("showCoords", Boolean.toString(showCoords));
        VALUES.setProperty("showPing", Boolean.toString(showPing));
        VALUES.setProperty("showFps", Boolean.toString(showFps));
        VALUES.setProperty("showBrand", Boolean.toString(showBrand));
        VALUES.setProperty("autoSprint", Boolean.toString(autoSprint));
        VALUES.setProperty("guiAnimations", Boolean.toString(guiAnimations));
        VALUES.setProperty("showKeystrokes", Boolean.toString(showKeystrokes));
        VALUES.setProperty("showClock", Boolean.toString(showClock));
        VALUES.setProperty("showDirection", Boolean.toString(showDirection));
        VALUES.setProperty("showTotems", Boolean.toString(showTotems));
        VALUES.setProperty("showActiveModules", Boolean.toString(showActiveModules));
        VALUES.setProperty("particleDensity", Float.toString(particleDensity));
        VALUES.setProperty("brandX", Integer.toString(brandX)); VALUES.setProperty("brandY", Integer.toString(brandY));
        VALUES.setProperty("fpsX", Integer.toString(fpsX)); VALUES.setProperty("fpsY", Integer.toString(fpsY));
        VALUES.setProperty("pingX", Integer.toString(pingX)); VALUES.setProperty("pingY", Integer.toString(pingY));
        VALUES.setProperty("coordsX", Integer.toString(coordsX)); VALUES.setProperty("coordsY", Integer.toString(coordsY));
        VALUES.setProperty("armorX", Integer.toString(armorX)); VALUES.setProperty("armorY", Integer.toString(armorY));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                VALUES.store(output, "LiquidVisuals settings");
            }
        } catch (IOException ignored) {
            // A read-only config folder should not crash the game.
        }
    }
}