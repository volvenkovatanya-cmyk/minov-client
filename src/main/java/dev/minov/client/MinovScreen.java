package dev.minov.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MinovScreen extends Screen {
    public MinovScreen() { super(Component.literal("Minov Client")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 115;
        int top = this.height / 2 - 94;
        int w = 230;
        this.addRenderableWidget(Button.builder(auraLabel(), b -> {
            MinovClient.toggleAura(); b.setMessage(auraLabel());
        }).bounds(left, top, w, 20).build());
        this.addRenderableWidget(Button.builder(rangeLabel(), b -> {
            MinovClient.cycleAuraRange(); b.setMessage(rangeLabel());
        }).bounds(left, top + 25, w, 20).build());
        this.addRenderableWidget(Button.builder(delayLabel(), b -> {
            MinovClient.cycleAttackDelay(); b.setMessage(delayLabel());
        }).bounds(left, top + 50, w, 20).build());
        this.addRenderableableRotationButton(left, top + 75, w);
        this.addRenderableWidget(Button.builder(targetLabel(), b -> {
            MinovClient.toggleTargetPlayers(); b.setMessage(targetLabel());
        }).bounds(left, top + 100, w, 20).build());
        this.addRenderableWidget(Button.builder(hudLabel(), b -> {
            MinovClient.toggleHud(); b.setMessage(hudLabel());
        }).bounds(left, top + 125, w, 20).build());
        this.addRenderableWidget(Button.builder(styleLabel(), b -> {
            MinovClient.cycleHudStyle(); b.setMessage(styleLabel());
        }).bounds(left, top + 150, w, 20).build());
        this.addRenderableWidget(Button.builder(fpsLabel(), b -> {
            MinovClient.toggleHudFps(); b.setMessage(fpsLabel());
        }).bounds(left, top + 227, 110, 20).build());
        this.addRenderableWidget(Button.builder(coordsLabel(), b -> {
            MinovClient.toggleHudCoords(); b.setMessage(coordsLabel());
        }).bounds(left + 120, top + 227, 110, 20).build());
        this.addRenderableWidget(Button.builder(targetHudLabel(), b -> { MinovClient.toggleTargetHud(); b.setMessage(targetHudLabel()); }).bounds(left, top + 177, 110, 20).build());
        this.addRenderableWidget(Button.builder(keybindHudLabel(), b -> { MinovClient.toggleKeybindHud(); b.setMessage(keybindHudLabel()); }).bounds(left + 120, top + 177, 110, 20).build());
        this.addRenderableWidget(Button.builder(cooldownHudLabel(), b -> { MinovClient.toggleCooldownHud(); b.setMessage(cooldownHudLabel()); }).bounds(left, top + 202, 110, 20).build());
        this.addRenderableWidget(Button.builder(espLabel(), b -> { MinovClient.toggleTargetEsp(); b.setMessage(espLabel()); }).bounds(left + 120, top + 202, 110, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> this.onClose()).bounds(left, top + 254, w, 20).build());
    }

    private void addRenderableableRotationButton(int x, int y, int w) {
        this.addRenderableWidget(Button.builder(rotationLabel(), b -> {
            MinovClient.cycleRotationMode(); b.setMessage(rotationLabel());
        }).bounds(x, y, w, 20).build());
    }
    private static Component auraLabel() { return Component.literal("KILLAURA: " + (MinovClient.isAuraEnabled() ? "ON" : "OFF")); }
    private static Component rangeLabel() { return Component.literal("Дальность: " + String.format(java.util.Locale.ROOT, "%.1f", MinovClient.getAuraRange())); }
    private static Component delayLabel() { return Component.literal("Задержка атаки: " + MinovClient.getAttackDelay() + " тиков"); }
    private static Component rotationLabel() { return Component.literal("Ротация: " + MinovClient.getRotationMode()); }
    private static Component targetLabel() { return Component.literal("Цели: " + (MinovClient.isTargetPlayers() ? "Игроки" : "Нет целей")); }
    private static Component hudLabel() { return Component.literal("HUD: " + (MinovClient.isHudEnabled() ? "ON" : "OFF")); }
    private static Component styleLabel() { return Component.literal("Стиль HUD: " + MinovClient.getHudStyle()); }
    private static Component fpsLabel() { return Component.literal("FPS: " + (MinovClient.isHudFps() ? "ON" : "OFF")); }
    private static Component coordsLabel() { return Component.literal("XYZ: " + (MinovClient.isHudCoords() ? "ON" : "OFF")); }
    private static Component targetHudLabel() { return Component.literal("Target HUD: " + (MinovClient.isTargetHud() ? "ON" : "OFF")); }
    private static Component keybindHudLabel() { return Component.literal("Keybinds: " + (MinovClient.isKeybindHud() ? "ON" : "OFF")); }
    private static Component cooldownHudLabel() { return Component.literal("Cooldowns: " + (MinovClient.isCooldownHud() ? "ON" : "OFF")); }
    private static Component espLabel() { return Component.literal("Target ESP: " + (MinovClient.isTargetEsp() ? "ON" : "OFF")); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        this.renderBackground(g, mx, my, delta);
        int l = this.width / 2 - 130, t = this.height / 2 - 112;
        g.fill(0, 0, width, height, 0xB9000000);
        g.fill(l, t, l + 260, t + 310, 0xF00D0F13);
        g.fill(l, t, l + 260, t + 3, 0xFFFFC928);
        g.fill(l, t + 3, l + 3, t + 310, 0xFFFFC928);
        g.drawString(font, "MINOV CLIENT  /  SETTINGS", l + 15, t + 12, 0xFFFFC928, false);
        g.drawString(font, "COMBAT", l + 15, t + 34, 0xFFE5E7EB, false);
        super.render(g, mx, my, delta);
    }
    @Override public boolean isPauseScreen() { return false; }
}
