package dev.liquidmods.liquidvisuals.client;

import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import dev.liquidmods.liquidvisuals.sound.LiquidSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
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
    private boolean draggingHud;
    private double hudDragOffsetX;
    private double hudDragOffsetY;
    private boolean wasLeftMouseDown;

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
            tickHudDrag(client);
            tickEffects(client);
        });
    }

    private static void renderStatusHud(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (!VisualsConfig.showHud || client.player == null || client.level == null) return;

        var player = client.player;
        int width = 190;
        int height = 39 + (VisualsConfig.showCoords ? 18 : 0) + (VisualsConfig.showArmor ? 22 : 0);
        int x = Math.max(2, Math.min(VisualsConfig.hudX, client.getWindow().getGuiScaledWidth() - width - 2));
        int y = Math.max(2, Math.min(VisualsConfig.hudY, client.getWindow().getGuiScaledHeight() - height - 2));

        rounded(graphics, x, y, width, height, 9, 0xD9111422);
        rounded(graphics, x + 1, y + 1, width - 2, 37, 8, 0xE91D1B30);
        rounded(graphics, x + 8, y + 8, 22, 22, 7, 0xFF7654B7);
        graphics.drawCenteredString(client.font, "L", x + 19, y + 15, 0xFFFFFFFF);
        graphics.drawString(client.font, "LIQUID VISUALS", x + 37, y + 7, 0xFFF0E8FF, false);

        int textX = x + 37;
        if (VisualsConfig.showFps) {
            String fps = client.getFps() + " FPS";
            graphics.drawString(client.font, fps, textX, y + 21, 0xFF9BE5BD, false);
            textX += client.font.width(fps) + 10;
        }
        if (VisualsConfig.showPing && client.getConnection() != null) {
            var info = client.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) graphics.drawString(client.font, info.getLatency() + " ms", textX, y + 21, 0xFFB8C9FF, false);
        }

        int lineY = y + 42;
        if (VisualsConfig.showCoords) {
            rounded(graphics, x + 5, lineY, width - 10, 15, 5, 0xA52A2D40);
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    player.getX(), player.getY(), player.getZ());
            graphics.drawString(client.font, coords, x + 11, lineY + 4, 0xFFE2E2EA, false);
            lineY += 18;
        }
        if (VisualsConfig.showArmor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int slotX = x + 5;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = player.getItemBySlot(slot);
                rounded(graphics, slotX, lineY, 43, 19, 5, 0xA52A2D40);
                if (!stack.isEmpty()) {
                    int max = stack.getMaxDamage();
                    int remaining = max > 0 ? Math.max(0, 100 - stack.getDamageValue() * 100 / max) : 100;
                    int color = remaining <= 20 ? 0xFFFF7777 : remaining <= 50 ? 0xFFFFD27A : 0xFF91E5B0;
                    graphics.renderItem(stack, slotX + 2, lineY + 1);
                    graphics.drawString(client.font, remaining + "%", slotX + 22, lineY + 6, color, false);
                } else {
                    graphics.drawCenteredString(client.font, "—", slotX + 21, lineY + 6, 0xFF777D91);
                }
                slotX += 45;
            }
        }

        if (client.screen instanceof ChatScreen) {
            graphics.drawString(client.font, "DRAG HUD", x + width - 57, y + 7, 0xFFBCA6FF, false);
        }
    }

    private static void rounded(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color) {
        int r = Math.min(radius, Math.min(width, height) / 2);
        for (int row = 0; row < height; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5;
                inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (row >= height - r) {
                double dy = row - (height - r) + 0.5;
                inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    private void tickHudDrag(Minecraft client) {
        if (!(client.screen instanceof ChatScreen) || !VisualsConfig.showHud) {
            if (draggingHud) VisualsConfig.save();
            draggingHud = false;
            wasLeftMouseDown = false;
            return;
        }
        double[] cursorX = new double[1];
        double[] cursorY = new double[1];
        GLFW.glfwGetCursorPos(client.getWindow().getWindow(), cursorX, cursorY);
        double scaleX = (double) client.getWindow().getGuiScaledWidth() / client.getWindow().getWidth();
        double scaleY = (double) client.getWindow().getGuiScaledHeight() / client.getWindow().getHeight();
        double mouseX = cursorX[0] * scaleX;
        double mouseY = cursorY[0] * scaleY;
        boolean down = GLFW.glfwGetMouseButton(client.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;

        int hudW = 190;
        int hudH = 39 + (VisualsConfig.showCoords ? 18 : 0) + (VisualsConfig.showArmor ? 22 : 0);
        if (down && !wasLeftMouseDown) {
            int hx = VisualsConfig.hudX;
            int hy = VisualsConfig.hudY;
            if (mouseX >= hx && mouseX <= hx + hudW && mouseY >= hy && mouseY <= hy + hudH) {
                draggingHud = true;
                hudDragOffsetX = mouseX - hx;
                hudDragOffsetY = mouseY - hy;
            }
        }
        if (down && draggingHud) {
            VisualsConfig.hudX = (int) Math.max(0, Math.min(client.getWindow().getGuiScaledWidth() - hudW, mouseX - hudDragOffsetX));
            VisualsConfig.hudY = (int) Math.max(0, Math.min(client.getWindow().getGuiScaledHeight() - hudH, mouseY - hudDragOffsetY));
        }
        if (!down && wasLeftMouseDown && draggingHud) {
            draggingHud = false;
            VisualsConfig.save();
        }
        wasLeftMouseDown = down;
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

        int skyInterval = VisualsConfig.lowPerformance ? 7 : 2;
        if (VisualsConfig.skyParticles && ++skyTicks >= skyInterval) {
            skyTicks = 0;
            float density = VisualsConfig.lowPerformance ? Math.min(0.35f, VisualsConfig.particleDensity) : VisualsConfig.particleDensity;
            int attempts = VisualsConfig.reducedMotion ? 1 : 3;
            for (int i = 0; i < attempts; i++) {
                if (random.nextFloat() < density) {
                    ParticleOptions particle = random.nextBoolean() ? ParticleTypes.END_ROD : ParticleTypes.WITCH;
                    double angle = random.nextDouble() * Math.PI * 2.0;
                    double radius = 3.0 + random.nextDouble() * 7.0;
                    level.addParticle(particle, pos.x + Math.cos(angle) * radius,
                            pos.y + 2.0 + random.nextDouble() * 5.0,
                            pos.z + Math.sin(angle) * radius, 0.0, 0.006, 0.0);
                }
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
