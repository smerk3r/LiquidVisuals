package dev.liquidmods.liquidvisuals.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * SU-35 OPT: compact performance HUD, safe client settings profile and
 * Liquidum local surface cache. Does not automate gameplay or send clicks.
 */
public final class LiquidVisualsClient implements ClientModInitializer {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean wasLeftDown;
    private static boolean wasRightDown;
    private static boolean profileApplied;
    private static boolean autoSprintEnabled;
    private static KeyMapping autoSprintKey;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("su35opt", "performance_hud"),
                (graphics, deltaTracker) -> renderPerformanceHud(graphics)
        );

        autoSprintKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.su35opt.autosprint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V,
                "category.su35opt"
        ));

        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) ->
                SurfaceChunkCache.capture(world, chunk));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!profileApplied) {
                applyPerformanceProfile(client);
                profileApplied = true;
            }
            while (autoSprintKey.consumeClick()) {
                autoSprintEnabled = !autoSprintEnabled;
            }
            updateAutoSprint(client);
            updateClickCounters(client);
        });
    }

    private static void applyPerformanceProfile(Minecraft client) {
        var options = client.options;
        boolean changed = false;

        if (options.renderDistance().get() > 10) {
            options.renderDistance().set(10);
            changed = true;
        }
        if (options.simulationDistance().get() > 6) {
            options.simulationDistance().set(6);
            changed = true;
        }
        if (options.entityDistanceScaling().get() > 0.65) {
            options.entityDistanceScaling().set(0.65);
            changed = true;
        }
        if (options.biomeBlendRadius().get() > 0) {
            options.biomeBlendRadius().set(0);
            changed = true;
        }
        if (options.chunkSectionFadeInTime().get() > 0.0) {
            options.chunkSectionFadeInTime().set(0.0);
            changed = true;
        }
        if (options.ambientOcclusion().get()) {
            options.ambientOcclusion().set(false);
            changed = true;
        }
        if (options.entityShadows().get()) {
            options.entityShadows().set(false);
            changed = true;
        }

        if (changed) {
            options.save();
        }
    }


    private static void updateAutoSprint(Minecraft client) {
        if (!autoSprintEnabled || client.player == null || client.screen != null) {
            if (client.player != null && client.screen == null) {
                client.player.setSprinting(false);
            }
            return;
        }

        var player = client.player;
        boolean movingForward = player.input.forwardImpulse > 0.0F;
        boolean canUseSprint = movingForward && !player.isCrouching()
                && (player.getAbilities().flying || player.onGround()
                    || player.getDeltaMovement().y < 0.0);
        player.setSprinting(canUseSprint);
    }

    private static void updateClickCounters(Minecraft client) {
        if (client.player == null || client.screen != null) {
            wasLeftDown = false;
            wasRightDown = false;
            return;
        }

        long handle = GLFW.glfwGetCurrentContext();
        if (handle == 0L) return;
        boolean leftDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT)
                == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT)
                == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();

        if (leftDown && !wasLeftDown) {
            LEFT_CLICKS.addLast(now);
        }
        if (rightDown && !wasRightDown) {
            RIGHT_CLICKS.addLast(now);
        }
        wasLeftDown = leftDown;
        wasRightDown = rightDown;

        pruneOldClicks(LEFT_CLICKS, now);
        pruneOldClicks(RIGHT_CLICKS, now);
    }

    private static void pruneOldClicks(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= 1000L) {
            clicks.removeFirst();
        }
    }

    private static void renderPerformanceHud(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.options.hideGui) {
            return;
        }

        long now = System.currentTimeMillis();
        pruneOldClicks(LEFT_CLICKS, now);
        pruneOldClicks(RIGHT_CLICKS, now);

        int fps = client.getFps();
        int ping = -1;
        if (client.player != null && client.getConnection() != null) {
            PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (info != null) {
                ping = Math.max(0, info.getLatency());
            }
        }

        String[] labels = {
                "FPS  " + fps,
                "PING  " + (ping < 0 ? "--" : ping + " ms"),
                LEFT_CLICKS.size() + " | " + RIGHT_CLICKS.size() + " CPS"
        };

        int textWidth = 0;
        for (String label : labels) {
            textWidth = Math.max(textWidth, client.font.width(label));
        }
        int panelWidth = textWidth + 18;
        int panelHeight = 49;
        int right = client.getWindow().getGuiScaledWidth() - 8;
        int bottom = client.getWindow().getGuiScaledHeight() - 8;
        int left = right - panelWidth;
        int top = bottom - panelHeight;

        graphics.fill(left, top, right, bottom, 0xC9141722);
        graphics.fill(left, top, left + 2, bottom, 0xFF55D6A4);
        graphics.drawString(client.font, "SU-35 OPT", left + 8, top + 5, 0xFF55D6A4, false);
        graphics.fill(left + 8, top + 16, right - 7, top + 17, 0x6655D6A4);

        for (int i = 0; i < labels.length; i++) {
            int color = i == 0 ? 0xFFFFFFFF : 0xFFE0E5EF;
            graphics.drawString(client.font, labels[i], left + 8, top + 21 + i * 9,
                    color, false);
        }
    }
}
