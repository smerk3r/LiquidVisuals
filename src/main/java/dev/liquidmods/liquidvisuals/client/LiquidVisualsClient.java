package dev.liquidmods.liquidvisuals.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import dev.liquidmods.liquidvisuals.sound.LiquidSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class LiquidVisualsClient implements ClientModInitializer {
    private static KeyMapping openGui;
    private boolean wasOnGround = true;
    private int skyTicks;
    private boolean hasPreviousPosition;
    private double previousX;
    private double previousZ;
    private boolean draggingHud;
    private boolean wasLeftMouseDown;
    private boolean autoSprintApplied;
    private Widget draggedWidget;
    private double dragOffsetX;
    private double dragOffsetY;

    private enum Widget {
        BRAND, FPS, PING, COORDS, ARMOR
    }

    private static final Widget[] WIDGETS = Widget.values();

    @Override
    public void onInitializeClient() {
        VisualsConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("liquidvisuals", "visuals")
        );
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("liquidvisuals", "status_hud"),
                (graphics, deltaTracker) -> renderStatusHud(graphics));
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.liquidvisuals.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.player != null) client.setScreen(new LiquidVisualsScreen());
            }
            tickHudDrag(client);
            tickAutoSprint(client);
            tickEffects(client);
        });
    }

    private static void renderStatusHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!VisualsConfig.showHud || mc.player == null || mc.level == null) return;
        var player = mc.player;

        if (VisualsConfig.showBrand) {
            int x = clampX(VisualsConfig.brandX, 94, mc);
            int y = clampY(VisualsConfig.brandY, 20, mc);
            widget(g, x, y, 94, 20);
            rounded(g, x + 3, y + 3, 14, 14, 5, 0xFF7956C5);
            g.drawCenteredString(mc.font, "L", x + 10, y + 6, 0xFFFFFFFF);
            g.drawString(mc.font, "LIQUID", x + 22, y + 6, 0xFFF3EEFF, false);
            dragHint(g, mc, x, y, 94);
        }
        if (VisualsConfig.showFps) {
            int x = clampX(VisualsConfig.fpsX, 53, mc);
            int y = clampY(VisualsConfig.fpsY, 20, mc);
            widget(g, x, y, 53, 20);
            g.drawString(mc.font, "FPS", x + 5, y + 6, 0xFFBDA7FF, false);
            g.drawString(mc.font, Integer.toString(mc.getFps()), x + 27, y + 6, 0xFFFFFFFF, false);
            dragHint(g, mc, x, y, 53);
        }
        if (VisualsConfig.showPing && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) {
                int x = clampX(VisualsConfig.pingX, 59, mc);
                int y = clampY(VisualsConfig.pingY, 20, mc);
                widget(g, x, y, 59, 20);
                g.drawString(mc.font, "PING", x + 5, y + 6, 0xFFBDA7FF, false);
                g.drawString(mc.font, info.getLatency() + "", x + 31, y + 6, 0xFFFFFFFF, false);
                dragHint(g, mc, x, y, 59);
            }
        }
        if (VisualsConfig.showCoords) {
            int x = clampX(VisualsConfig.coordsX, 112, mc);
            int y = clampY(VisualsConfig.coordsY, 20, mc);
            widget(g, x, y, 112, 20);
            String xyz = String.format(java.util.Locale.ROOT, "%.0f  %.0f  %.0f",
                    player.getX(), player.getY(), player.getZ());
            g.drawString(mc.font, "XYZ", x + 5, y + 6, 0xFFBDA7FF, false);
            g.drawString(mc.font, xyz, x + 27, y + 6, 0xFFFFFFFF, false);
            dragHint(g, mc, x, y, 112);
        }
        if (VisualsConfig.showArmor) {
            int x = clampX(VisualsConfig.armorX, 112, mc);
            int y = clampY(VisualsConfig.armorY, 22, mc);
            widget(g, x, y, 112, 22);
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < slots.length; i++) {
                ItemStack stack = player.getItemBySlot(slots[i]);
                int sx = x + 3 + i * 27;
                if (!stack.isEmpty()) {
                    int max = stack.getMaxDamage();
                    int left = max > 0 ? Math.max(0, 100 - stack.getDamageValue() * 100 / max) : 100;
                    int color = left <= 20 ? 0xFFFF7777 : left <= 50 ? 0xFFFFD27A : 0xFF91E5B0;
                    g.renderItem(stack, sx, y + 3);
                    g.drawString(mc.font, left + "%", sx + 17, y + 7, color, false);
                } else {
                    g.drawCenteredString(mc.font, "—", sx + 10, y + 7, 0xFF85899B);
                }
            }
            dragHint(g, mc, x, y, 112);
        }
        if (VisualsConfig.showKeystrokes) {
            int x = 8, y = mc.getWindow().getGuiScaledHeight() - 66;
            hudBox(g, x, y, 78, 58);
            keyCap(g, mc, "W", x + 27, y + 4, mc.options.keyUp.isDown());
            keyCap(g, mc, "A", x + 7, y + 25, mc.options.keyLeft.isDown());
            keyCap(g, mc, "S", x + 27, y + 25, mc.options.keyDown.isDown());
            keyCap(g, mc, "D", x + 47, y + 25, mc.options.keyRight.isDown());
        }
        if (VisualsConfig.showClock) {
            long time = mc.level.getDayTime() % 24000L;
            long hours = (time / 1000L + 6L) % 24L;
            long minutes = (time % 1000L) * 60L / 1000L;
            String clock = String.format(java.util.Locale.ROOT, "%02d:%02d", hours, minutes);
            hudBox(g, 8, mc.getWindow().getGuiScaledHeight() - 91, 62, 20);
            g.drawString(mc.font, "TIME", 13, mc.getWindow().getGuiScaledHeight() - 85, 0xFFBDA7FF, false);
            g.drawString(mc.font, clock, 37, mc.getWindow().getGuiScaledHeight() - 85, 0xFFFFFFFF, false);
        }
        if (VisualsConfig.showDirection) {
            String direction = player.getDirection().getName().toUpperCase(java.util.Locale.ROOT);
            int x = mc.getWindow().getGuiScaledWidth() - 82;
            int y = mc.getWindow().getGuiScaledHeight() - 26;
            hudBox(g, x, y, 74, 20);
            g.drawString(mc.font, "FACING", x + 5, y + 6, 0xFFBDA7FF, false);
            g.drawString(mc.font, direction, x + 43, y + 6, 0xFFFFFFFF, false);
        }
        if (VisualsConfig.showTotems) {
            int count = 0;
            for (int slot = 0; slot < 36; slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) count += stack.getCount();
            }
            ItemStack offhandTotem = player.getOffhandItem();
            if (offhandTotem.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) count += offhandTotem.getCount();
            int x = mc.getWindow().getGuiScaledWidth() - 70;
            int y = mc.getWindow().getGuiScaledHeight() - 52;
            hudBox(g, x, y, 62, 22);
            g.renderItem(new ItemStack(net.minecraft.world.item.Items.TOTEM_OF_UNDYING), x + 4, y + 3);
            g.drawString(mc.font, "x" + count, x + 27, y + 7, 0xFFFFFFFF, false);
        }
        if (VisualsConfig.showActiveModules) {
            int y = 8;
            String[] modules = {
                    VisualsConfig.skyParticles ? "Sky Particles" : null,
                    VisualsConfig.autoSprint ? "Auto Sprint" : null,
                    VisualsConfig.playerAura ? "Player Aura" : null,
                    VisualsConfig.orbitingRunes ? "Orbiting Runes" : null,
                    VisualsConfig.showKeystrokes ? "KeyStrokes" : null
            };
            for (String module : modules) {
                if (module == null) continue;
                int w = mc.font.width(module) + 12;
                int x = mc.getWindow().getGuiScaledWidth() - w - 8;
                hudBox(g, x, y, w, 18);
                g.drawString(mc.font, module, x + 6, y + 5, 0xFFEDE7FF, false);
                y += 21;
            }
        }
    }

    private static void hudBox(GuiGraphics g, int x, int y, int w, int h) {
        rounded(g, x, y, w, h, 5, 0xD9141725);
        rounded(g, x + 1, y + 1, w - 2, h - 2, 4, 0xB9232638);
    }

    private static void keyCap(GuiGraphics g, Minecraft mc, String key, int x, int y, boolean pressed) {
        rounded(g, x, y, 18, 18, 4, pressed ? 0xFF7655B5 : 0xFF303648);
        g.drawCenteredString(mc.font, key, x + 9, y + 5, 0xFFFFFFFF);
    }

    private static void widget(GuiGraphics g, int x, int y, int w, int h) {
        rounded(g, x, y, w, h, 6, 0xD9141725);
        rounded(g, x + 1, y + 1, w - 2, h - 2, 5, 0xB9232638);
    }

    private static void dragHint(GuiGraphics g, Minecraft mc, int x, int y, int w) {
        if (mc.screen instanceof ChatScreen) g.fill(x, y, x + w, y + 1, 0xFFB69AFF);
    }

    private static int clampX(int x, int w, Minecraft mc) {
        return Math.max(0, Math.min(x, mc.getWindow().getGuiScaledWidth() - w));
    }

    private static int clampY(int y, int h, Minecraft mc) {
        return Math.max(0, Math.min(y, mc.getWindow().getGuiScaledHeight() - h));
    }

    private static void rounded(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5;
                inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (row >= h - r) {
                double dy = row - (h - r) + 0.5;
                inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private void tickHudDrag(Minecraft mc) {
        if (!(mc.screen instanceof ChatScreen) || !VisualsConfig.showHud) {
            if (draggingHud) VisualsConfig.save();
            draggingHud = false;
            draggedWidget = null;
            wasLeftMouseDown = false;
            return;
        }

        double sx = (double) mc.getWindow().getGuiScaledWidth() / mc.getWindow().getWidth();
        double sy = (double) mc.getWindow().getGuiScaledHeight() / mc.getWindow().getHeight();
        double mx = mc.mouseHandler.xpos() * sx;
        double my = mc.mouseHandler.ypos() * sy;
        boolean down = mc.mouseHandler.isLeftPressed();

        if (down && !wasLeftMouseDown) {
            for (int i = WIDGETS.length - 1; i >= 0; i--) {
                Widget w = WIDGETS[i];
                if (!widgetEnabled(w)) continue;
                int x = widgetX(w), y = widgetY(w), width = widgetWidth(w), height = widgetHeight(w);
                if (mx >= x && mx <= x + width && my >= y && my <= y + height) {
                    draggingHud = true;
                    draggedWidget = w;
                    dragOffsetX = mx - x;
                    dragOffsetY = my - y;
                    break;
                }
            }
        }
        if (down && draggingHud && draggedWidget != null) {
            int x = (int) (mx - dragOffsetX);
            int y = (int) (my - dragOffsetY);
            setWidgetPosition(draggedWidget,
                    Math.max(0, Math.min(mc.getWindow().getGuiScaledWidth() - widgetWidth(draggedWidget), x)),
                    Math.max(0, Math.min(mc.getWindow().getGuiScaledHeight() - widgetHeight(draggedWidget), y)));
        }
        if (!down && wasLeftMouseDown && draggingHud) {
            draggingHud = false;
            draggedWidget = null;
            VisualsConfig.save();
        }
        wasLeftMouseDown = down;
    }

    private static boolean widgetEnabled(Widget w) {
        return switch (w) {
            case BRAND -> VisualsConfig.showBrand;
            case FPS -> VisualsConfig.showFps;
            case PING -> VisualsConfig.showPing;
            case COORDS -> VisualsConfig.showCoords;
            case ARMOR -> VisualsConfig.showArmor;
        };
    }

    private static int widgetWidth(Widget w) {
        return switch (w) {
            case BRAND -> 94;
            case FPS -> 53;
            case PING -> 59;
            case COORDS, ARMOR -> 112;
        };
    }

    private static int widgetHeight(Widget w) {
        return w == Widget.ARMOR ? 22 : 20;
    }

    private static int widgetX(Widget w) {
        return switch (w) {
            case BRAND -> VisualsConfig.brandX;
            case FPS -> VisualsConfig.fpsX;
            case PING -> VisualsConfig.pingX;
            case COORDS -> VisualsConfig.coordsX;
            case ARMOR -> VisualsConfig.armorX;
        };
    }

    private static int widgetY(Widget w) {
        return switch (w) {
            case BRAND -> VisualsConfig.brandY;
            case FPS -> VisualsConfig.fpsY;
            case PING -> VisualsConfig.pingY;
            case COORDS -> VisualsConfig.coordsY;
            case ARMOR -> VisualsConfig.armorY;
        };
    }

    private static void setWidgetPosition(Widget w, int x, int y) {
        switch (w) {
            case BRAND -> { VisualsConfig.brandX = x; VisualsConfig.brandY = y; }
            case FPS -> { VisualsConfig.fpsX = x; VisualsConfig.fpsY = y; }
            case PING -> { VisualsConfig.pingX = x; VisualsConfig.pingY = y; }
            case COORDS -> { VisualsConfig.coordsX = x; VisualsConfig.coordsY = y; }
            case ARMOR -> { VisualsConfig.armorX = x; VisualsConfig.armorY = y; }
        }
    }

    private void tickAutoSprint(Minecraft mc) {
        if (!VisualsConfig.autoSprint || mc.player == null || mc.screen != null) {
            if (autoSprintApplied && mc.player != null) {
                mc.player.setSprinting(false);
                autoSprintApplied = false;
            }
            return;
        }

        var player = mc.player;
        boolean creativeFlight = player.getAbilities().flying;
        boolean movingForward = mc.options.keyUp.isDown();
        // Keep sprint active after take-off: jumping must not cancel Auto Sprint.
        // Sprinting is allowed in the air; the game/server still applies its normal movement rules.
        boolean validMovement = movingForward
                && !player.isCrouching()
                && !player.isPassenger()
                && !player.isUsingItem()
                && !player.isFallFlying()
                && (!player.isSpectator())
                && (player.onGround() || creativeFlight || player.isSprinting() || autoSprintApplied);

        if (validMovement) {
            player.setSprinting(true);
            autoSprintApplied = true;
        } else if (autoSprintApplied) {
            player.setSprinting(false);
            autoSprintApplied = false;
        }
    }

    private void tickEffects(Minecraft mc) {
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        var player = mc.player;
        var level = mc.level;
        RandomSource random = level.random;
        boolean onGround = player.onGround();
        Vec3 pos = player.position();
        boolean moved = hasPreviousPosition
                && (Math.abs(pos.x - previousX) + Math.abs(pos.z - previousZ)) > 0.001;
        previousX = pos.x;
        previousZ = pos.z;
        hasPreviousPosition = true;

        // Performance mode avoids creating decorative particles at all.
        if (VisualsConfig.lowPerformance) {
            wasOnGround = onGround;
            return;
        }

        int interval = VisualsConfig.reducedMotion ? 5 : 2;
        if (VisualsConfig.skyParticles && ++skyTicks >= interval) {
            skyTicks = 0;
            float density = Math.max(0.1f, VisualsConfig.particleDensity);
            int attempts = VisualsConfig.reducedMotion ? 1 : 2;
            for (int i = 0; i < attempts; i++) {
                if (random.nextFloat() < density) {
                    ParticleOptions type = random.nextBoolean() ? ParticleTypes.END_ROD : ParticleTypes.WITCH;
                    double angle = random.nextDouble() * Math.PI * 2.0;
                    double radius = 3.0 + random.nextDouble() * 5.0;
                    level.addParticle(type, pos.x + Math.cos(angle) * radius,
                            pos.y + 2.0 + random.nextDouble() * 4.0,
                            pos.z + Math.sin(angle) * radius, 0.0, 0.006, 0.0);
                }
            }
        }
        if (VisualsConfig.jumpBurst && wasOnGround && !onGround && player.getDeltaMovement().y > 0.12)
            ring(level, pos.x, pos.y + 0.08, pos.z, ParticleTypes.PORTAL, 12);
        if (VisualsConfig.landingRing && !wasOnGround && onGround)
            ring(level, pos.x, pos.y + 0.08, pos.z, ParticleTypes.CLOUD, 16);
        if (VisualsConfig.walkingTrail && onGround && moved && player.tickCount % 4 == 0)
            level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y + 0.08, pos.z, 0, 0.02, 0);
        if (VisualsConfig.sprintTrail && player.isSprinting() && onGround && player.tickCount % 5 == 0)
            level.addParticle(ParticleTypes.CRIT, pos.x + (random.nextDouble() - .5) * .45, pos.y + .12,
                    pos.z + (random.nextDouble() - .5) * .45, 0, .025, 0);
        if (VisualsConfig.waterBubbles && player.isInWater() && player.tickCount % 7 == 0)
            level.addParticle(ParticleTypes.BUBBLE, pos.x + (random.nextDouble() - .5) * .6,
                    pos.y + .35 + random.nextDouble() * .8, pos.z + (random.nextDouble() - .5) * .6, 0, .025, 0);
        if (VisualsConfig.sneakDust && player.isCrouching() && onGround && player.tickCount % 10 == 0)
            level.addParticle(ParticleTypes.CLOUD, pos.x, pos.y + .06, pos.z, 0, .008, 0);
        if (VisualsConfig.orbitingRunes && !VisualsConfig.reducedMotion && player.tickCount % 5 == 0) {
            double angle = player.tickCount * .11;
            for (int i = 0; i < 3; i++) {
                double a = angle + i * (Math.PI * 2.0 / 3.0);
                level.addParticle(ParticleTypes.ENCHANT, pos.x + Math.cos(a) * .85,
                        pos.y + .55 + Math.sin(angle * 1.4 + i) * .25, pos.z + Math.sin(a) * .85, 0, .012, 0);
            }
        }
        if (VisualsConfig.playerAura && !VisualsConfig.reducedMotion && player.tickCount % 7 == 0) {
            double angle = player.tickCount * 0.16;
            level.addParticle(ParticleTypes.WITCH, pos.x + Math.cos(angle) * .72,
                    pos.y + 0.8 + random.nextDouble() * 1.2, pos.z + Math.sin(angle) * .72, 0, 0.015, 0);
        }
        wasOnGround = onGround;
    }

    private static void ring(net.minecraft.client.multiplayer.ClientLevel level, double x, double y, double z,
                             ParticleOptions type, int count) {
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0 * i / count;
            double radius = 0.45 + (i % 3) * 0.08;
            level.addParticle(type, x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius,
                    Math.cos(angle) * 0.035, 0.035, Math.sin(angle) * 0.035);
        }
    }

    public static void playClick() {
        Minecraft mc = Minecraft.getInstance();
        if (VisualsConfig.guiSounds && mc.player != null && mc.level != null) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    LiquidSounds.UI_CLICK, SoundSource.MASTER, 0.35f, 1.1f, false);
        }
    }
}