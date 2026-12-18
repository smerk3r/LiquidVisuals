package dev.liquidmods.liquidvisuals.client;

import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class LiquidVisualsScreen extends Screen {
    private static final int PURPLE = 0xFFB69AFF;
    private static final int PANEL = 0xE9111422;
    private static final int CARD = 0xC91D2233;
    private static final int CARD_HOVER = 0xEF292D43;
    private static final String[] TABS = {"Visuals", "Movement", "Player FX", "Performance", "Interface"};
    private int selectedTab;
    private int panelX, panelY, panelW, panelH;
    private int contentX, contentY, contentW;
    private List<Option> visibleOptions = List.of();

    public LiquidVisualsScreen() {
        super(Component.literal("LiquidVisuals"));
    }

    @Override
    protected void init() {
        panelW = Math.min(850, width - 24);
        panelH = Math.min(500, height - 24);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        contentX = panelX + 178;
        contentY = panelY + 92;
        contentW = panelW - 202;
        rebuildOptions();
    }

    private void rebuildOptions() {
        List<Option> all = new ArrayList<>();
        switch (selectedTab) {
            case 0 -> {
                all.add(toggle("Sky particles", "Visible ambient particles around your character", () -> VisualsConfig.skyParticles, v -> VisualsConfig.skyParticles = v));
                all.add(toggle("Landing ring", "A ring appears when you land", () -> VisualsConfig.landingRing, v -> VisualsConfig.landingRing = v));
                all.add(toggle("Water bubbles", "Small bubbles while swimming", () -> VisualsConfig.waterBubbles, v -> VisualsConfig.waterBubbles = v));
            }
            case 1 -> {
                all.add(toggle("Jump burst", "A particle burst when you jump", () -> VisualsConfig.jumpBurst, v -> VisualsConfig.jumpBurst = v));
                all.add(toggle("Walking trail", "A subtle trail while walking", () -> VisualsConfig.walkingTrail, v -> VisualsConfig.walkingTrail = v));
                all.add(toggle("Sprint sparks", "Extra particles while sprinting", () -> VisualsConfig.sprintTrail, v -> VisualsConfig.sprintTrail = v));
                all.add(toggle("Sneak dust", "Soft dust while crouching", () -> VisualsConfig.sneakDust, v -> VisualsConfig.sneakDust = v));
            }
            case 2 -> {
                all.add(toggle("Player aura", "Decorative particles around you", () -> VisualsConfig.playerAura, v -> VisualsConfig.playerAura = v));
                all.add(toggle("Orbiting runes", "Small orbiting enchantment particles", () -> VisualsConfig.orbitingRunes, v -> VisualsConfig.orbitingRunes = v));
                all.add(toggle("Reduced motion", "Reduce particle movement and intensity", () -> VisualsConfig.reducedMotion, v -> VisualsConfig.reducedMotion = v));
            }
            case 3 -> {
                all.add(toggle("Low performance mode", "Reduces particle frequency", () -> VisualsConfig.lowPerformance, v -> VisualsConfig.lowPerformance = v));
                all.add(action("Particle density", "Current density: " + Math.round(VisualsConfig.particleDensity * 100) + "%", () -> {
                    VisualsConfig.particleDensity += 0.25f;
                    if (VisualsConfig.particleDensity > 1.0f) VisualsConfig.particleDensity = 0.25f;
                }));
                all.add(action("Balanced preset", "Good balance of effects and FPS", () -> applyPreset(0)));
                all.add(action("Visual preset", "Enables the decorative effects", () -> applyPreset(1)));
                all.add(action("FPS preset", "Uses fewer particles", () -> applyPreset(2)));
            }
            case 4 -> {
                all.add(toggle("GUI sounds", "Play a soft sound when clicking", () -> VisualsConfig.guiSounds, v -> VisualsConfig.guiSounds = v));
                all.add(toggle("L status HUD", "Show the Liquid glass status panel", () -> VisualsConfig.showHud, v -> VisualsConfig.showHud = v));
                all.add(toggle("Armor status", "Show armor durability in the HUD", () -> VisualsConfig.showArmor, v -> VisualsConfig.showArmor = v));
                all.add(toggle("Coordinates", "Show your XYZ position", () -> VisualsConfig.showCoords, v -> VisualsConfig.showCoords = v));
                all.add(toggle("Ping", "Show server latency", () -> VisualsConfig.showPing, v -> VisualsConfig.showPing = v));
                all.add(toggle("FPS counter", "Show current frames per second", () -> VisualsConfig.showFps, v -> VisualsConfig.showFps = v));
            }
        }
        visibleOptions = all;
    }

    private Option toggle(String name, String description, BooleanSupplier getter, Consumer<Boolean> setter) {
        return new Option(name, description, getter, setter, null);
    }

    private Option action(String name, String description, Runnable action) {
        return new Option(name, description, null, null, action);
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
        rebuildOptions();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99050912);
        rounded(g, panelX, panelY, panelW, panelH, 14, PANEL);
        rounded(g, panelX + 1, panelY + 1, panelW - 2, 67, 13, 0xF31B1A2B);
        rounded(g, panelX + 12, panelY + 12, 38, 38, 11, 0xFF7452AE);
        g.drawCenteredString(font, "L", panelX + 31, panelY + 24, 0xFFFFFFFF);
        g.drawString(font, "LIQUID", panelX + 62, panelY + 16, PURPLE, false);
        g.drawString(font, "VISUALS", panelX + 62, panelY + 30, 0xFFFFFFFF, false);
        g.drawString(font, "GLASS CLIENT  •  FABRIC 1.21.11", panelX + 148, panelY + 27, 0xFFAAA9BC, false);
        rounded(g, panelX + 12, panelY + 77, 151, panelH - 91, 10, 0xA5121625);

        for (int i = 0; i < TABS.length; i++) {
            int ty = panelY + 91 + i * 43;
            boolean selected = i == selectedTab;
            rounded(g, panelX + 19, ty, 137, 35, 8, selected ? 0xFF40305E : 0x00202020);
            if (selected) rounded(g, panelX + 19, ty + 7, 3, 21, 2, PURPLE);
            g.drawString(font, TABS[i], panelX + 31, ty + 13, selected ? 0xFFFFFFFF : 0xFFB6B8C8, false);
        }

        g.drawString(font, TABS[selectedTab], contentX, panelY + 83, 0xFFFFFFFF, false);
        g.drawString(font, "Customize your visual experience", contentX, panelY + 98, 0xFF9297AA, false);

        int gap = 10;
        int cardW = (contentW - gap) / 2;
        for (int i = 0; i < visibleOptions.size(); i++) {
            Option option = visibleOptions.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = contentX + col * (cardW + gap);
            int y = contentY + row * 67;
            boolean hover = mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + 55;
            rounded(g, x, y, cardW, 55, 9, hover ? CARD_HOVER : CARD);
            g.drawString(font, option.name, x + 12, y + 11, 0xFFF1EFF8, false);
            g.drawString(font, option.description, x + 12, y + 28, 0xFF9EA3B5, false);
            if (option.getter != null) {
                boolean enabled = option.getter.getAsBoolean();
                rounded(g, x + cardW - 48, y + 17, 36, 20, 10, enabled ? 0xFF7655B5 : 0xFF414657);
                rounded(g, x + cardW - (enabled ? 26 : 44), y + 19, 16, 16, 8, 0xFFF4F0FF);
                g.drawString(font, enabled ? "ON" : "OFF", x + cardW - 83, y + 22, enabled ? 0xFFBFA8FF : 0xFF8F95A8, false);
            } else {
                g.drawString(font, "›", x + cardW - 22, y + 18, PURPLE, false);
            }
        }

        rounded(g, contentX, panelY + panelH - 48, contentW, 30, 8, 0x99191D2D);
        g.drawString(font, "Right Shift  •  Changes save automatically", contentX + 10, panelY + panelH - 37, 0xFF9DA2B4, false);
        g.drawString(font, "ESC  Close", panelX + panelW - 87, panelY + panelH - 37, 0xFFB9A6E5, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button != 0) return super.mouseClicked(event, doubleClick);
        for (int i = 0; i < TABS.length; i++) {
            int ty = panelY + 91 + i * 43;
            if (mouseX >= panelX + 19 && mouseX <= panelX + 156 && mouseY >= ty && mouseY <= ty + 35) {
                selectedTab = i;
                rebuildOptions();
                LiquidVisualsClient.playClick();
                return true;
            }
        }
        int gap = 10;
        int cardW = (contentW - gap) / 2;
        for (int i = 0; i < visibleOptions.size(); i++) {
            Option option = visibleOptions.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = contentX + col * (cardW + gap);
            int y = contentY + row * 67;
            if (mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + 55) {
                if (option.getter != null) {
                    option.setter.accept(!option.getter.getAsBoolean());
                } else if (option.action != null) {
                    option.action.run();
                }
                VisualsConfig.save();
                rebuildOptions();
                LiquidVisualsClient.playClick();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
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

    @Override
    public void onClose() {
        VisualsConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Option(String name, String description, BooleanSupplier getter,
                          Consumer<Boolean> setter, Runnable action) {}
}
