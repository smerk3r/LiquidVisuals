package dev.liquidmods.liquidvisuals.client;

import dev.liquidmods.liquidvisuals.config.VisualsConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class LiquidVisualsScreen extends Screen {
    private static final int PURPLE = 0xFFB69AFF;
    private static final int PANEL = 0xEF111522;
    private static final int CARD = 0xD91C2231;
    private static final int CARD_HOVER = 0xF02A3044;
    private static final String[] TABS = {"Visuals", "Movement", "Player FX", "World", "Player", "Extras", "Performance", "HUD"};
    private int selectedTab;
    private int panelX, panelY, panelW, panelH;
    private int contentX, contentY, contentW;
    private List<Option> visibleOptions = List.of();
    private final long openedAt = System.currentTimeMillis();
    private long tabChangedAt = openedAt;
    private long lastClickAt;
    private String lastClickedId = "";
    private final Map<String, Float> toggleProgress = new HashMap<>();

    public LiquidVisualsScreen() {
        super(Component.literal("LiquidVisuals"));
    }

    @Override
    protected void init() {
        panelW = Math.min(720, width - 20);
        panelH = Math.min(420, height - 20);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        contentX = panelX + 150;
        contentY = panelY + 88;
        contentW = Math.max(120, panelW - 170);
        rebuildOptions();
    }

    private void rebuildOptions() {
        List<Option> all = new ArrayList<>();
        switch (selectedTab) {
            case 0 -> {
                all.add(toggle("Sky particles", "Ambient particles around your player", () -> VisualsConfig.skyParticles, v -> VisualsConfig.skyParticles = v));
                all.add(toggle("Landing ring", "Particle ring when you touch the ground", () -> VisualsConfig.landingRing, v -> VisualsConfig.landingRing = v));
                all.add(toggle("Water bubbles", "Small bubbles while swimming", () -> VisualsConfig.waterBubbles, v -> VisualsConfig.waterBubbles = v));
            }
            case 1 -> {
                all.add(toggle("Auto sprint", "Sprint while holding W on ground and in creative flight", () -> VisualsConfig.autoSprint, v -> VisualsConfig.autoSprint = v));
                all.add(toggle("Jump burst", "Particles when you jump", () -> VisualsConfig.jumpBurst, v -> VisualsConfig.jumpBurst = v));
                all.add(toggle("Walking trail", "A small trail while walking", () -> VisualsConfig.walkingTrail, v -> VisualsConfig.walkingTrail = v));
                all.add(toggle("Sprint sparks", "Particles while sprinting", () -> VisualsConfig.sprintTrail, v -> VisualsConfig.sprintTrail = v));
                all.add(toggle("Sneak dust", "Dust while crouching", () -> VisualsConfig.sneakDust, v -> VisualsConfig.sneakDust = v));
            }
            case 2 -> {
                all.add(toggle("Player aura", "Decorative particles around you", () -> VisualsConfig.playerAura, v -> VisualsConfig.playerAura = v));
                all.add(toggle("Orbiting runes", "Enchant particles orbit around you", () -> VisualsConfig.orbitingRunes, v -> VisualsConfig.orbitingRunes = v));
                all.add(toggle("Reduced motion", "Use fewer and calmer particles", () -> VisualsConfig.reducedMotion, v -> VisualsConfig.reducedMotion = v));
            }
            case 3 -> {
                all.add(toggle("World clock", "Show the in-game day time", () -> VisualsConfig.showClock, v -> VisualsConfig.showClock = v));
                all.add(toggle("Compass", "Show the direction you are facing", () -> VisualsConfig.showDirection, v -> VisualsConfig.showDirection = v));
            }
            case 4 -> {
                all.add(toggle("KeyStrokes", "Show pressed WASD keys on screen", () -> VisualsConfig.showKeystrokes, v -> VisualsConfig.showKeystrokes = v));
                all.add(toggle("Totem counter", "Count totems in your inventory", () -> VisualsConfig.showTotems, v -> VisualsConfig.showTotems = v));
            }
            case 5 -> {
                all.add(toggle("Active modules", "Show enabled LiquidVisuals modules", () -> VisualsConfig.showActiveModules, v -> VisualsConfig.showActiveModules = v));
            }
            case 6 -> {
                all.add(toggle("GUI animations", "Smooth opening, hover and spring click effects", () -> VisualsConfig.guiAnimations, v -> VisualsConfig.guiAnimations = v));
                all.add(toggle("FPS mode", "Stops LiquidVisuals decorative particles", () -> VisualsConfig.lowPerformance, v -> {
                    VisualsConfig.lowPerformance = v;
                    if (v) {
                        VisualsConfig.skyParticles = false;
                        VisualsConfig.jumpBurst = false;
                        VisualsConfig.landingRing = false;
                        VisualsConfig.walkingTrail = false;
                        VisualsConfig.playerAura = false;
                        VisualsConfig.sprintTrail = false;
                        VisualsConfig.waterBubbles = false;
                        VisualsConfig.sneakDust = false;
                        VisualsConfig.orbitingRunes = false;
                        VisualsConfig.particleDensity = 0.1f;
                    }
                }));
                all.add(action("Particle density", "Current: " + Math.round(VisualsConfig.particleDensity * 100) + "%  •  click to change", () -> {
                    VisualsConfig.particleDensity += 0.2f;
                    if (VisualsConfig.particleDensity > 1.0f) VisualsConfig.particleDensity = 0.2f;
                    VisualsConfig.lowPerformance = false;
                }));
                all.add(action("Balanced preset", "Normal effects and moderate particles", () -> applyPreset(0)));
                all.add(action("Visual preset", "Turns on all visual effects", () -> applyPreset(1)));
                all.add(action("Maximum FPS preset", "Disables all decorative particles", () -> applyPreset(2)));
            }
            case 7 -> {
                all.add(toggle("Show Liquid title", "Independent small title widget", () -> VisualsConfig.showBrand, v -> VisualsConfig.showBrand = v));
                all.add(toggle("Show HUD", "Master switch for all HUD widgets", () -> VisualsConfig.showHud, v -> VisualsConfig.showHud = v));
                all.add(toggle("Armor", "Separate armor durability widget", () -> VisualsConfig.showArmor, v -> VisualsConfig.showArmor = v));
                all.add(toggle("Coordinates", "Separate XYZ widget", () -> VisualsConfig.showCoords, v -> VisualsConfig.showCoords = v));
                all.add(toggle("Ping", "Separate server ping widget", () -> VisualsConfig.showPing, v -> VisualsConfig.showPing = v));
                all.add(toggle("FPS counter", "Separate FPS widget", () -> VisualsConfig.showFps, v -> VisualsConfig.showFps = v));
                all.add(toggle("GUI sounds", "Soft sound on menu clicks", () -> VisualsConfig.guiSounds, v -> VisualsConfig.guiSounds = v));
                all.add(action("Reset HUD positions", "Return every widget to its default place", VisualsConfig::resetHudPositions));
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
        VisualsConfig.lowPerformance = preset == 2;
        VisualsConfig.reducedMotion = preset == 2;
        VisualsConfig.skyParticles = preset != 2;
        VisualsConfig.jumpBurst = preset != 2;
        VisualsConfig.landingRing = preset != 2;
        VisualsConfig.walkingTrail = preset == 1;
        VisualsConfig.playerAura = preset == 1;
        VisualsConfig.sprintTrail = preset != 2;
        VisualsConfig.waterBubbles = preset != 2;
        VisualsConfig.sneakDust = preset == 1;
        VisualsConfig.orbitingRunes = preset == 1;
        VisualsConfig.particleDensity = preset == 2 ? 0.1f : (preset == 1 ? 1.0f : 0.55f);
        VisualsConfig.save();
        rebuildOptions();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        boolean animated = VisualsConfig.guiAnimations;
        float entrance = animated ? easeOut((now - openedAt) / 420.0f) : 1.0f;
        g.fill(0, 0, width, height, 0x99050912);

        g.pose().pushMatrix();
        float panelScale = 0.975f + 0.025f * entrance;
        g.pose().translate(width * 0.5f, height * 0.5f + (1.0f - entrance) * 12.0f);
        g.pose().scale(panelScale, panelScale);
        g.pose().translate(-width * 0.5f, -height * 0.5f);

        rounded(g, panelX, panelY, panelW, panelH, 12, PANEL);
        rounded(g, panelX + 1, panelY + 1, panelW - 2, 52, 11, 0xF31B1A2B);
        rounded(g, panelX + 10, panelY + 9, 32, 32, 9, 0xFF7452AE);
        g.drawCenteredString(font, "L", panelX + 26, panelY + 21, 0xFFFFFFFF);

        long helloAge = now - openedAt;
        if (animated && helloAge < 1650) {
            String hello = "Hello";
            int shown = Math.min(hello.length(), (int) (Math.max(0, helloAge) / 115L) + 1);
            String visible = hello.substring(0, shown);
            g.drawString(font, visible, panelX + 52, panelY + 13, 0xFF7655B5, false);
            g.drawString(font, visible, panelX + 51, panelY + 12, 0xFFFFFFFF, false);
            if (shown < hello.length()) {
                int cursorX = panelX + 52 + font.width(visible);
                g.fill(cursorX, panelY + 14, cursorX + 1, panelY + 23, 0xFFB69AFF);
            }
            g.drawString(font, "WELCOME TO LIQUID VISUALS", panelX + 51, panelY + 27, 0xFFAAA9BC, false);
        } else {
            g.drawString(font, "LIQUID VISUALS", panelX + 51, panelY + 12, 0xFFF3EEFF, false);
            g.drawString(font, "FABRIC 1.21.11  •  RIGHT SHIFT", panelX + 51, panelY + 27, 0xFFAAA9BC, false);
        }

        rounded(g, panelX + 9, panelY + 62, 126, panelH - 74, 9, 0x99121625);
        for (int i = 0; i < TABS.length; i++) {
            int ty = panelY + 70 + i * 36;
            boolean selected = i == selectedTab;
            boolean hover = mouseX >= panelX + 15 && mouseX <= panelX + 129 && mouseY >= ty && mouseY <= ty + 30;
            float scale = animated ? buttonScale("tab-" + i, hover, now) : 1.0f;
            float cx = panelX + 72;
            float cy = ty + 15;
            g.pose().pushMatrix();
            g.pose().translate(cx, cy);
            g.pose().scale(scale, scale);
            g.pose().translate(-cx, -cy);
            rounded(g, panelX + 15, ty, 114, 30, 7,
                    selected ? 0xFF40305E : (hover ? 0xAA292D40 : 0x00202020));
            if (selected) rounded(g, panelX + 15, ty + 6, 2, 18, 1, PURPLE);
            g.drawString(font, TABS[i], panelX + 25, ty + 11,
                    selected ? 0xFFFFFFFF : 0xFFB6B8C8, false);
            g.pose().popMatrix();
        }

        g.drawString(font, TABS[selectedTab], contentX, panelY + 65, 0xFFFFFFFF, false);
        g.drawString(font, "Click a card to change its setting", contentX, panelY + 77, 0xFF9297AA, false);

        int gap = 8;
        int cardW = Math.max(50, (contentW - gap) / 2);
        for (int i = 0; i < visibleOptions.size(); i++) {
            Option option = visibleOptions.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = contentX + col * (cardW + gap);
            int baseY = contentY + row * 54;
            float itemProgress = animated
                    ? easeOut((now - tabChangedAt - i * 42L) / 300.0f) : 1.0f;
            int y = baseY + Math.round((1.0f - itemProgress) * 9.0f);
            boolean hover = mouseX >= x && mouseX <= x + cardW && mouseY >= baseY && mouseY <= baseY + 46;
            float scale = animated ? buttonScale("card-" + option.name, hover, now) : 1.0f;
            float cx = x + cardW * 0.5f;
            float cy = baseY + 23;
            g.pose().pushMatrix();
            g.pose().translate(cx, cy);
            g.pose().scale(scale, scale);
            g.pose().translate(-cx, -cy);

            int alpha = animated ? Math.round(255 * itemProgress) : 255;
            rounded(g, x, y, cardW, 46, 7, withAlpha(hover ? CARD_HOVER : CARD, alpha));
            String title = font.plainSubstrByWidth(option.name, Math.max(30, cardW - 68));
            String desc = font.plainSubstrByWidth(option.description, Math.max(30, cardW - 18));
            g.drawString(font, title, x + 9, y + 8, withAlpha(0xFFF1EFF8, alpha), false);
            g.drawString(font, desc, x + 9, y + 25, withAlpha(0xFF9EA3B5, alpha), false);
            if (option.getter != null) {
                float target = option.getter.getAsBoolean() ? 1.0f : 0.0f;
                float current = toggleProgress.getOrDefault(option.name, target);
                current += (target - current) * (animated ? 0.28f : 1.0f);
                if (Math.abs(target - current) < 0.002f) current = target;
                toggleProgress.put(option.name, current);
                rounded(g, x + cardW - 43, y + 13, 34, 18, 9,
                        withAlpha(lerpColor(0xFF414657, 0xFF7655B5, current), alpha));
                int knobX = x + cardW - 40 + Math.round(17 * current);
                rounded(g, knobX, y + 15, 14, 14, 7, withAlpha(0xFFF4F0FF, alpha));
            } else {
                g.drawString(font, "›", x + cardW - 15, y + 14, withAlpha(PURPLE, alpha), false);
            }
            g.pose().popMatrix();
        }

        g.drawString(font, "Chat open + hold left mouse on a HUD widget to move it", contentX,
                panelY + panelH - 20, 0xFF9DA2B4, false);
        g.drawString(font, "ESC", panelX + panelW - 32, panelY + panelH - 20, 0xFFB9A6E5, false);
        g.pose().popMatrix();
    }

    private float buttonScale(String id, boolean hovered, long now) {
        float hoverScale = hovered ? 0.985f : 1.0f;
        if (!id.equals(lastClickedId)) return hoverScale;
        float age = (now - lastClickAt) / 1000.0f;
        if (age < 0 || age > 0.48f) return hoverScale;
        float spring = 1.0f + 0.055f * (float) Math.exp(-age * 10.0) * (float) Math.sin(age * 34.0);
        return Math.min(1.055f, Math.max(0.94f, spring * hoverScale));
    }

    private static float easeOut(float value) {
        float t = Math.max(0.0f, Math.min(1.0f, value));
        return 1.0f - (float) Math.pow(1.0f - t, 3.0);
    }

    private static int withAlpha(int color, int alpha) {
        int a = (color >>> 24) & 255;
        int resultAlpha = a * Math.max(0, Math.min(255, alpha)) / 255;
        return (color & 0x00FFFFFF) | (resultAlpha << 24);
    }

    private static int lerpColor(int from, int to, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int a = Math.round(((from >>> 24) & 255) * (1 - t) + ((to >>> 24) & 255) * t);
        int r = Math.round(((from >>> 16) & 255) * (1 - t) + ((to >>> 16) & 255) * t);
        int gr = Math.round(((from >>> 8) & 255) * (1 - t) + ((to >>> 8) & 255) * t);
        int b = Math.round((from & 255) * (1 - t) + (to & 255) * t);
        return (a << 24) | (r << 16) | (gr << 8) | b;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        for (int i = 0; i < TABS.length; i++) {
            int ty = panelY + 70 + i * 36;
            if (mx >= panelX + 15 && mx <= panelX + 129 && my >= ty && my <= ty + 30) {
                selectedTab = i;
                tabChangedAt = System.currentTimeMillis();
                lastClickedId = "tab-" + i;
                lastClickAt = tabChangedAt;
                rebuildOptions();
                LiquidVisualsClient.playClick();
                return true;
            }
        }

        int gap = 8;
        int cardW = Math.max(50, (contentW - gap) / 2);
        for (int i = 0; i < visibleOptions.size(); i++) {
            Option option = visibleOptions.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = contentX + col * (cardW + gap);
            int y = contentY + row * 54;
            if (mx >= x && mx <= x + cardW && my >= y && my <= y + 46) {
                lastClickedId = "card-" + option.name;
                lastClickAt = System.currentTimeMillis();
                if (option.getter != null) option.setter.accept(!option.getter.getAsBoolean());
                else if (option.action != null) option.action.run();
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