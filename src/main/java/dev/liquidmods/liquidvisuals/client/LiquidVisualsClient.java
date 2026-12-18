package dev.liquidmods.liquidvisuals.client;

import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import dev.liquidmods.liquidvisuals.sound.LiquidSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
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
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("liquidvisuals", "status_hud"),
                (graphics, deltaTracker) -> renderStatusHud(graphics));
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

    private static void renderStatusHud(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (!VisualsConfig.showHud || client.player == null || client.level == null) return;

        var player = client.player;
        int x = 7;
        int y = 7;
        int width = 174;
        int height = 37;
        graphics.fill(x, y, x + width, y + height, 0xA9101220);
        graphics.fill(x, y, x + 2, y + height, 0xFF9B70E8);
        graphics.fill(x + 7, y + 7, x + 25, y + 25, 0xFF6D48A8);
        graphics.drawCenteredString(client.font, "L", x + 16, y + 12, 0xFFFFFFFF);

        int textX = x + 31;
        graphics.drawString(client.font, "LIQUID VISUALS", textX, y + 5, 0xFFE6D9FF, false);
        int nextX = textX;
        if (VisualsConfig.showFps) {
            String fps = Minecraft.getInstance().getFps() + " FPS";
            graphics.drawString(client.font, fps, nextX, y + 19, 0xFF8FE3B0, false);
            nextX += client.font.width(fps) + 10;
        }
        if (VisualsConfig.showPing && client.getConnection() != null) {
            var info = client.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) {
                String ping = info.getLatency() + " ms";
                graphics.drawString(client.font, ping, nextX, y + 19, 0xFFB7C9FF, false);
            }
        }

        int lineY = y + height + 5;
        if (VisualsConfig.showCoords) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    player.getX(), player.getY(), player.getZ());
            graphics.fill(x, lineY, x + width, lineY + 13, 0x90101220);
            graphics.drawString(client.font, coords, x + 5, lineY + 3, 0xFFE2E2EA, false);
            lineY += 17;
        }

        if (VisualsConfig.showArmor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int slotX = x;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = player.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                int max = stack.getMaxDamage();
                int remaining = max > 0 ? Math.max(0, 100 - (stack.getDamageValue() * 100 / max)) : 100;
                int color = remaining <= 20 ? 0xFFFF7777 : remaining <= 50 ? 0xFFFFD27A : 0xFF91E5B0;
                graphics.fill(slotX, lineY, slotX + 40, lineY + 18, 0xA9101220);
                graphics.renderItem(stack, slotX + 2, lineY + 1);
                graphics.drawString(client.font, remaining + "%", slotX + 20, lineY + 5, color, false);
                slotX += 43;
            }
        }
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
