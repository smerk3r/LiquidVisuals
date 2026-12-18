package dev.liquidmods.liquidvisuals.client;

import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class LiquidVisualsScreen extends Screen {
    private int panelX, panelY, panelW, panelH;
    private String searchText = "";
    private EditBox searchBox;

    public LiquidVisualsScreen() {
        super(Component.literal("LiquidVisuals"));
    }

    @Override
    protected void init() {
        clearWidgets();
        panelW = Math.min(940, width - 24);
        panelH = Math.min(440, height - 20);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        int gap = 9;
        int side = 18;
        int columnW = (panelW - side * 2 - gap * 4) / 5;
        int top = panelY + 82;
        int rowY = top + 31;
        int rowH = 25;
        int rowGap = 5;

        String[] titles = {"VISUALS", "MOVEMENT FX", "PLAYER FX", "PERFORMANCE", "INTERFACE"};
        for (int i = 0; i < titles.length; i++) {
            int x = panelX + side + i * (columnW + gap);
            addColumnBackground(x, top, columnW, panelH - 164);
            // The title is drawn in render() to keep the cards visually aligned.
        }

        int x0 = panelX + side;
        int x1 = x0 + columnW + gap;
        int x2 = x1 + columnW + gap;
        int x3 = x2 + columnW + gap;
        int x4 = x3 + columnW + gap;

        addToggle(x0, rowY, columnW, rowH, "Sky particles", () -> VisualsConfig.skyParticles, v -> VisualsConfig.skyParticles = v);
        addToggle(x0, rowY + (rowH + rowGap), columnW, rowH, "Landing ring", () -> VisualsConfig.landingRing, v -> VisualsConfig.landingRing = v);
        addToggle(x0, rowY + 2 * (rowH + rowGap), columnW, rowH, "Water bubbles", () -> VisualsConfig.waterBubbles, v -> VisualsConfig.waterBubbles = v);
        addToggle(x0, rowY + 3 * (rowH + rowGap), columnW, rowH, "Orbit runes", () -> VisualsConfig.orbitingRunes, v -> VisualsConfig.orbitingRunes = v);
        addToggle(x0, rowY + 4 * (rowH + rowGap), columnW, rowH, "Player aura", () -> VisualsConfig.playerAura, v -> VisualsConfig.playerAura = v);

        addToggle(x1, rowY, columnW, rowH, "Jump burst", () -> VisualsConfig.jumpBurst, v -> VisualsConfig.jumpBurst = v);
        addToggle(x1, rowY + (rowH + rowGap), columnW, rowH, "Walking trail", () -> VisualsConfig.walkingTrail, v -> VisualsConfig.walkingTrail = v);
        addToggle(x1, rowY + 2 * (rowH + rowGap), columnW, rowH, "Sprint sparks", () -> VisualsConfig.sprintTrail, v -> VisualsConfig.sprintTrail = v);
        addToggle(x1, rowY + 3 * (rowH + rowGap), columnW, rowH, "Sneak dust", () -> VisualsConfig.sneakDust, v -> VisualsConfig.sneakDust = v);

        addToggle(x2, rowY, columnW, rowH, "Aura particles", () -> VisualsConfig.playerAura, v -> VisualsConfig.playerAura = v);
        addToggle(x2, rowY + (rowH + rowGap), columnW, rowH, "Orbiting runes", () -> VisualsConfig.orbitingRunes, v -> VisualsConfig.orbitingRunes = v);
        addToggle(x2, rowY + 2 * (rowH + rowGap), columnW, rowH, "Reduced motion", () -> VisualsConfig.reducedMotion, v -> VisualsConfig.reducedMotion = v);
        addToggle(x2, rowY + 3 * (rowH + rowGap), columnW, rowH, "Armor status", () -> VisualsConfig.showArmor, v -> VisualsConfig.showArmor = v);

        addToggle(x3, rowY, columnW, rowH, "Low performance", () -> VisualsConfig.lowPerformance, v -> VisualsConfig.lowPerformance = v);
        addRenderableWidget(Button.builder(Component.literal("Particle density: " + Math.round(VisualsConfig.particleDensity * 100) + "%"), b -> {
            VisualsConfig.particleDensity += 0.25f;
            if (VisualsConfig.particleDensity > 1.0f) VisualsConfig.particleDensity = 0.25f;
            b.setMessage(Component.literal("Particle density: " + Math.round(VisualsConfig.particleDensity * 100) + "%"));
            VisualsConfig.save();
            LiquidVisualsClient.playClick();
        }).bounds(x3, rowY + rowH + rowGap, columnW, rowH).build());
        addRenderableWidget(Button.builder(Component.literal("Preset: Balanced"), b -> applyPreset(0))
                .bounds(x3, rowY + 2 * (rowH + rowGap), columnW, rowH).build());

        addToggle(x4, rowY, columnW, rowH, "GUI sounds", () -> VisualsConfig.guiSounds, v -> VisualsConfig.guiSounds = v);
        addRenderableWidget(Button.builder(Component.literal("Default settings"), b -> applyPreset(0))
                .bounds(x4, rowY + rowH + rowGap, columnW, rowH).build());
        addRenderableWidget(Button.builder(Component.literal("Visual preset"), b -> applyPreset(1))
                .bounds(x4, rowY + 2 * (rowH + rowGap), columnW, rowH).build());
        addRenderableWidget(Button.builder(Component.literal("FPS preset"), b -> applyPreset(2))
                .bounds(x4, rowY + 3 * (rowH + rowGap), columnW, rowH).build());
        addToggle(x4, rowY + 4 * (rowH + rowGap), columnW, rowH, "L status HUD", () -> VisualsConfig.showHud, v -> VisualsConfig.showHud = v);
        addToggle(x4, rowY + 5 * (rowH + rowGap), columnW, rowH, "Coordinates", () -> VisualsConfig.showCoords, v -> VisualsConfig.showCoords = v);
        addToggle(x4, rowY + 6 * (rowH + rowGap), columnW, rowH, "Ping", () -> VisualsConfig.showPing, v -> VisualsConfig.showPing = v);
        addToggle(x4, rowY + 7 * (rowH + rowGap), columnW, rowH, "FPS counter", () -> VisualsConfig.showFps, v -> VisualsConfig.showFps = v);

        int searchY = panelY + panelH - 69;
        searchBox = new EditBox(font, panelX + 20, searchY, Math.max(100, panelW - 150), 22, Component.literal("Search options"));
        searchBox.setHint(Component.literal("Search settings..."));
        searchBox.setValue(searchText);
        searchBox.setMaxLength(48);
        addRenderableWidget(searchBox);
        addRenderableWidget(Button.builder(Component.literal("Find"), b -> {
            searchText = searchBox.getValue().trim();
            LiquidVisualsClient.playClick();
            init();
        }).bounds(panelX + panelW - 118, searchY, 98, 22).build());

        addRenderableWidget(Button.builder(Component.literal("DONE"), b -> {
            VisualsConfig.save();
            LiquidVisualsClient.playClick();
            onClose();
        }).bounds(panelX + panelW - 100, panelY + panelH - 36, 80, 22).build());

        if (!searchText.isBlank()) applySearchVisibility();
    }

    private void addColumnBackground(int x, int y, int w, int h) {
        // Backgrounds are drawn in render; this method keeps column geometry centralized.
    }

    private void addToggle(int x, int y, int w, int h, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        String searchable = label.toLowerCase(Locale.ROOT);
        Button button = Button.builder(toggleText(label, getter.getAsBoolean()), b -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            b.setMessage(toggleText(label, next));
            VisualsConfig.save();
            LiquidVisualsClient.playClick();
        }).bounds(x, y, w, h).build();
        button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(label + " — toggle on/off")));
        addRenderableWidget(button);
    }

    private void applySearchVisibility() {
        String query = searchText.toLowerCase(Locale.ROOT);
        for (var widget : children()) {
            if (widget instanceof Button button) {
                String label = button.getMessage().getString().toLowerCase(Locale.ROOT);
                if (!label.equals("find") && !label.equals("done")) button.visible = label.contains(query);
            }
        }
    }

    private Component toggleText(String label, boolean enabled) {
        return Component.literal(label + "  " + (enabled ? "§aON" : "§7OFF"));
    }

    private void applyPreset(int preset) {
        VisualsConfig.skyParticles = preset != 2;
        VisualsConfig.jumpBurst = true;
        VisualsConfig.landingRing = true;
        VisualsConfig.walkingTrail = preset == 1;
        VisualsConfig.playerAura = preset == 1;
        VisualsConfig.sprintTrail = preset != 2;
        VisualsConfig.waterBubbles = preset != 2;
        VisualsConfig.sneakDust = preset == 1;
        VisualsConfig.orbitingRunes = preset == 1;
        VisualsConfig.guiSounds = true;
        VisualsConfig.reducedMotion = preset == 2;
        VisualsConfig.lowPerformance = preset == 2;
        VisualsConfig.particleDensity = preset == 2 ? 0.25f : (preset == 1 ? 1.0f : 0.65f);
        VisualsConfig.save();
        LiquidVisualsClient.playClick();
        init();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x66060912);
        graphics.fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, 0xFF7048B8);
        graphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF20C1020);
        graphics.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 62, 0xFF171426);
        graphics.fill(panelX + 18, panelY + 65, panelX + panelW - 18, panelY + 66, 0xFF49366E);

        int gap = 9;
        int side = 18;
        int columnW = (panelW - side * 2 - gap * 4) / 5;
        int top = panelY + 82;
        int cardH = panelH - 164;
        String[] titles = {"VISUALS", "MOVEMENT FX", "PLAYER FX", "PERFORMANCE", "INTERFACE"};
        for (int i = 0; i < titles.length; i++) {
            int x = panelX + side + i * (columnW + gap);
            graphics.fill(x, top, x + columnW, top + cardH, 0xCC171B2C);
            graphics.fill(x, top, x + columnW, top + 24, 0xFF29213D);
            graphics.drawCenteredString(font, titles[i], x + columnW / 2, top + 8, 0xFFE5D9FF);
        }

        graphics.drawString(font, "LIQUID", panelX + 21, panelY + 13, 0xFFB99AFF, false);
        graphics.drawString(font, "VISUALS", panelX + 21, panelY + 27, 0xFFFFFFFF, false);
        graphics.drawString(font, "CLIENT VISUAL CUSTOMIZATION  •  FABRIC 1.21.11", panelX + 112, panelY + 23, 0xFFAAA4BB, false);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawString(font, "Right Shift  •  Settings save automatically", panelX + 20, panelY + panelH - 42, 0xFF9992AE, false);
    }

    @Override
    public void onClose() {
        VisualsConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
