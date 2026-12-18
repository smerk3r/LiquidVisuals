package dev.liquidmods.liquidvisuals.client;

import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import dev.liquidmods.liquidvisuals.sound.LiquidSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class LiquidVisualsClient implements ClientModInitializer {
    private static KeyMapping openGui;
    private boolean wasOnGround = true;
    private int trailTicks;
    private int skyTicks;
    private double previousX;
    private double previousZ;
    private boolean hasPreviousPosition;

    @Override
    public void onInitializeClient() {
        VisualsConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("liquidvisuals", "visuals")
        );
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.liquidvisuals.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.player != null) client.setScreen(new LiquidVisualsScreen());
            }
            tickEffects(client);
        });
    }

    private void tickEffects(Minecraft client) {
        if (client.level == null || client.player == null || client.isPaused()) return;
        var player = client.player;
        var level = client.level;
        RandomSource random = level.random;
        boolean onGround = player.onGround();
        Vec3 pos = player.position();
        boolean movedHorizontally = hasPreviousPosition
                && (Math.abs(pos.x - previousX) + Math.abs(pos.z - previousZ)) > 0.001;
        previousX = pos.x;
        previousZ = pos.z;
        hasPreviousPosition = true;

        int skyInterval = VisualsConfig.lowPerformance ? 8 : 3;
        if (VisualsConfig.skyParticles && ++skyTicks >= skyInterval) {
            skyTicks = 0;
            float density = VisualsConfig.lowPerformance ? Math.min(0.2f, VisualsConfig.particleDensity) : VisualsConfig.particleDensity;
            if (random.nextFloat() < density) {
                ParticleOptions particle = random.nextBoolean() ? ParticleTypes.END_ROD : ParticleTypes.WITCH;
                level.addParticle(particle, pos.x + (random.nextDouble() - 0.5) * 18.0,
                        pos.y + 5.0 + random.nextDouble() * 9.0,
                        pos.z + (random.nextDouble() - 0.5) * 18.0, 0.0, -0.015, 0.0);
            }
        }
        if (VisualsConfig.jumpBurst && wasOnGround && !onGround && player.getDeltaMovement().y > 0.12)
            ring(level, pos.x, pos.y + 0.08, pos.z, ParticleTypes.PORTAL, 14);
        if (VisualsConfig.landingRing && !wasOnGround && onGround)
            ring(level, pos.x, pos.y + 0.08, pos.z, ParticleTypes.CLOUD, 20);
        if (VisualsConfig.walkingTrail && onGround && movedHorizontally && ++trailTicks % 3 == 0)
            level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y + 0.08, pos.z, 0, 0.025, 0);
        if (VisualsConfig.sprintTrail && player.isSprinting() && onGround && player.tickCount % (VisualsConfig.lowPerformance ? 8 : 3) == 0)
            level.addParticle(ParticleTypes.CRIT, pos.x + (random.nextDouble() - .5) * .45, pos.y + .12,
                    pos.z + (random.nextDouble() - .5) * .45, 0, .025, 0);
        if (VisualsConfig.waterBubbles && player.isInWater() && player.tickCount % 5 == 0)
            level.addParticle(ParticleTypes.BUBBLE, pos.x + (random.nextDouble() - .5) * .6,
                    pos.y + .35 + random.nextDouble() * .8, pos.z + (random.nextDouble() - .5) * .6, 0, .025, 0);
        if (VisualsConfig.sneakDust && player.isCrouching() && onGround && player.tickCount % 8 == 0)
            level.addParticle(ParticleTypes.CLOUD, pos.x, pos.y + .06, pos.z, 0, .008, 0);
        if (VisualsConfig.orbitingRunes && !VisualsConfig.lowPerformance && !VisualsConfig.reducedMotion && player.tickCount % 4 == 0) {
            double angle = player.tickCount * .11;
            for (int i = 0; i < 3; i++) {
                double a = angle + i * (Math.PI * 2.0 / 3.0);
                level.addParticle(ParticleTypes.ENCHANT, pos.x + Math.cos(a) * .85,
                        pos.y + .55 + Math.sin(angle * 1.4 + i) * .25, pos.z + Math.sin(a) * .85, 0, .012, 0);
            }
        }
        if (VisualsConfig.playerAura && ++trailTicks % 5 == 0) {
            double angle = player.tickCount * 0.16;
            level.addParticle(ParticleTypes.WITCH, pos.x + Math.cos(angle) * .72,
                    pos.y + 0.8 + random.nextDouble() * 1.2, pos.z + Math.sin(angle) * .72, 0, 0.015, 0);
        }
        wasOnGround = onGround;
    }

    private static void ring(net.minecraft.client.multiplayer.ClientLevel level, double x, double y, double z,
                             ParticleOptions type, int count) {
        if (VisualsConfig.reducedMotion) count = Math.max(6, count / 2);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0 * i / count;
            double radius = 0.45 + (i % 3) * 0.08;
            level.addParticle(type, x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius,
                    Math.cos(angle) * 0.035, 0.035, Math.sin(angle) * 0.035);
        }
    }

    public static void playClick() {
        Minecraft client = Minecraft.getInstance();
        if (VisualsConfig.guiSounds && client.player != null && client.level != null) {
            client.level.playLocalSound(client.player.getX(), client.player.getY(), client.player.getZ(),
                    LiquidSounds.UI_CLICK, SoundSource.MASTER, 0.45f, 1.15f, false);
        }
    }
}
