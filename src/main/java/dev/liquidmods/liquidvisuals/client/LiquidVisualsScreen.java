package dev.liquidmods.liquidvisuals.client;

import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class LiquidVisualsScreen extends Screen {
    private int panelX, panelY, panelW, panelH;

    public LiquidVisualsScreen() {
        super(Component.literal("LiquidVisuals"));
    }

    @Override
    protected void init() {
        clearWidgets();
        panelW = Math.min(500, width - 24);
        panelH = Math.min(390, height - 20);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        int left = panelX + 20;
        int right = panelX + panelW / 2 + 3;
        int buttonW = (panelW - 52) / 2;
        int y = panelY + 91;
        int step = 31;
        addToggle(left, y, buttonW, "Sky particles", () -> VisualsConfig.skyParticles, v -> VisualsConfig.skyParticles = v);
        addToggle(right, y, buttonW, "Jump burst", () -> VisualsConfig.jumpBurst, v -> VisualsConfig.jumpBurst = v);
        addToggle(left, y + step, buttonW, "Landing ring", () -> VisualsConfig.landingRing, v -> VisualsConfig.landingRing = v);
        addToggle(right, y + step, buttonW, "Walking trail", () -> VisualsConfig.walkingTrail, v -> VisualsConfig.walkingTrail = v);
        addToggle(left, y + step * 2, buttonW, "Player aura", () -> VisualsConfig.playerAura, v -> VisualsConfig.playerAura = v);
        addToggle(right, y + step * 2, buttonW, "Sprint sparks", () -> VisualsConfig.sprintTrail, v -> VisualsConfig.sprintTrail = v);
        addToggle(left, y + step * 3, buttonW, "Water bubbles", () -> VisualsConfig.waterBubbles, v -> VisualsConfig.waterBubbles = v);
        addToggle(right, y + step * 3, buttonW, "Sneak dust", () -> VisualsConfig.sneakDust, v -> VisualsConfig.sneakDust = v);
        addToggle(left, y + step * 4, buttonW, "Orbiting runes", () -> VisualsConfig.orbitingRunes, v -> VisualsConfig.orbitingRunes = v);
        addToggle(right, y + step * 4, buttonW, "GUI sounds", () -> VisualsConfig.guiSounds, v -> VisualsConfig.guiSounds = v);
        addToggle(left, y + step * 5, buttonW, "Reduced motion", () -> VisualsConfig.reducedMotion, v -> VisualsConfig.reducedMotion = v);
        addToggle(right, y + step * 5, buttonW, "Low performance", () -> VisualsConfig.lowPerformance, v -> VisualsConfig.lowPerformance = v);

        int presetY = panelY + panelH - 62;
        int presetW = (panelW - 150) / 3;
        addRenderableWidget(Button.builder(Component.literal("Default"), b -> applyPreset(0))
                .bounds(panelX + 20, presetY, presetW, 23).build());
        addRenderableWidget(Button.builder(Component.literal("Particles"), b -> applyPreset(1))
                .bounds(panelX + 30 + presetW, presetY, presetW, 23).build());
        addRenderableWidget(Button.builder(Component.literal("Performance"), b -> applyPreset(2))
                .bounds(panelX + 40 + presetW * 2, presetY, presetW, 23).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> {
            VisualsConfig.save();
            LiquidVisualsClient.playClick();
            onClose();
        }).bounds(panelX + panelW - 88, panelY + panelH - 31, 68, 22).build());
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
        VisualsConfig.save();
        LiquidVisualsClient.playClick();
        init();
    }

    private void addToggle(int x, int y, int w, String label, java.util.function.BooleanSupplier getter,
                           java.util.function.Consumer<Boolean> setter) {
        addRenderableWidget(Button.builder(toggleText(label, getter.getAsBoolean()), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleText(label, next));
            VisualsConfig.save();
            LiquidVisualsClient.playClick();
        }).bounds(x, y, w, 26).build());
    }

    private Component toggleText(String label, boolean enabled) {
        return Component.literal(label + "   " + (enabled ? "§aON" : "§7OFF"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x99060912);
        graphics.fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, 0xFF6842A8);
        graphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF5101422);
        graphics.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 58, 0xFF1C1830);
        graphics.fill(panelX + 20, panelY + 69, panelX + panelW - 20, panelY + 70, 0xFF40305F);
        graphics.drawString(font, "LIQUID", panelX + 22, panelY + 16, 0xFFB99AFF, false);
        graphics.drawString(font, "VISUALS", panelX + 22, panelY + 29, 0xFFFFFFFF, false);
        graphics.drawString(font, "FABRIC 1.21.11  /  1.1.0", panelX + panelW - 172, panelY + 25, 0xFFAAA4BB, false);
        graphics.drawString(font, "VISUAL EFFECTS", panelX + 22, panelY + 77, 0xFFB9A5E8, false);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawString(font, "Presets apply instantly  •  Right Shift to reopen", panelX + 22,
                panelY + panelH - 23, 0xFF8F8A9F, false);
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
