package dev.liquidmods.liquidvisuals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

/**
 * SU-35 OPT: lightweight client performance profile and Liquidum surface cache.
 * No screens, keybinds, decorative effects, or gameplay automation.
 */
public final class LiquidVisualsClient implements ClientModInitializer {
    private boolean profileApplied;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("su35opt", "fps_counter"),
                (graphics, deltaTracker) -> renderFps(graphics)
        );

        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) ->
                SurfaceChunkCache.capture(world, chunk));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!profileApplied) {
                applyPerformanceProfile(client);
                profileApplied = true;
            }
        });
    }

    private static void applyPerformanceProfile(Minecraft client) {
        var options = client.options;
        boolean changed = false;

        if (options.renderDistance().get() > 12) {
            options.renderDistance().set(12);
            changed = true;
        }
        if (options.simulationDistance().get() > 8) {
            options.simulationDistance().set(8);
            changed = true;
        }
        if (options.entityDistanceScaling().get() > 0.75) {
            options.entityDistanceScaling().set(0.75);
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

    private static void renderFps(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        String label = "FPS " + client.getFps();
        int width = client.font.width(label) + 12;
        int left = (client.getWindow().getGuiScaledWidth() - width) / 2;
        graphics.fill(left, 7, left + width, 25, 0xB8141722);
        graphics.fill(left, 7, left + 2, 25, 0xFF55D6A4);
        graphics.drawString(client.font, label, left + 6, 12, 0xFFFFFFFF, false);
    }
}
