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
    public static float particleDensity = 0.65f;
    public static int hudX = 8;
    public static int hudY = 8;

    private VisualsConfig() {}

    public static void load() {
        if (Files.exists(FILE)) {
            try (InputStream input = Files.newInputStream(FILE)) {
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
                particleDensity = Math.max(0.1f, Math.min(1.0f, Float.parseFloat(VALUES.getProperty("particleDensity", "0.65"))));
                hudX = Integer.parseInt(VALUES.getProperty("hudX", "8"));
                hudY = Integer.parseInt(VALUES.getProperty("hudY", "8"));
            } catch (IOException | NumberFormatException ignored) {
                // Keep safe defaults if the config is malformed.
            }
        }
    }

    private static boolean bool(String key, boolean fallback) {
        return Boolean.parseBoolean(VALUES.getProperty(key, Boolean.toString(fallback)));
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
        VALUES.setProperty("particleDensity", Float.toString(particleDensity));
        VALUES.setProperty("hudX", Integer.toString(hudX));
        VALUES.setProperty("hudY", Integer.toString(hudY));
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
