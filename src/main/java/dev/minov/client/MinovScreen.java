package dev.minov.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Responsive category-based Minov ClickGUI. */
public final class MinovScreen extends Screen {
    private static final int YELLOW = 0xFFFFC928;
    private static final int WHITE = 0xFFF1F1F1;
    private static final int MUTED = 0xFF9A9DA5;
    private static final List<String> CATEGORIES = List.of(
            "Combat", "HUD", "Animations", "Camera", "Cosmetics", "World",
            "Combat Visuals", "Movement", "Inventory", "Interface", "Fun");
    private static final List<String> FEATURES = List.of(
            "Animations:Swing", "Animations:Block", "Animations:Eat", "Animations:Old Hurt",
            "Camera:Zoom", "Camera:No Bobbing", "Camera:Free Look", "Camera:Third Person",
            "Cosmetics:Wings", "Cosmetics:Halo", "Cosmetics:Particles", "Cosmetics:Cape",
            "World:Fullbright", "World:Time Changer", "World:Weather", "World:Block Overlay",
            "Combat Visuals:Target HUD", "Combat Visuals:Target ESP", "Combat Visuals:Hit Particles", "Combat Visuals:Damage Indicator",
            "Movement:Sprint Assist", "Movement:Safe Walk", "Movement:Toggle Sneak", "Movement:Step Assist",
            "Inventory:Inventory HUD", "Inventory:Item Physics", "Inventory:Armor HUD", "Inventory:Auto Sort",
            "Interface:ArrayList", "Interface:Notifications", "Interface:Custom Crosshair", "Interface:Watermark",
            "Fun:Emotes", "Fun:Spin Effect", "Fun:Funny Hat", "Fun:Pet Companion");
    private String selected = "Combat";

    public MinovScreen() { super(Component.literal("Minov Client")); }

    @Override protected void init() {
        clearWidgets();
        int panelW = Math.max(1, Math.min(520, width - 16));
        int panelH = Math.max(1, Math.min(360, height - 16));
        int px = (width - panelW) / 2, py = (height - panelH) / 2;
        int leftW = Math.min(142, Math.max(76, panelW / 3));
        int gap = 6;
        int catH = 22;
        int catY = py + 40;
        int catW = Math.max(1, leftW - 20);
        for (int i = 0; i < CATEGORIES.size(); i++) {
            String category = CATEGORIES.get(i);
            int yy = catY + i * (catH + 4);
            if (yy + catH > py + panelH - 32) break;
            addRenderableWidget(Button.builder(Component.literal((category.equals(selected) ? "> " : "") + category), b -> {
                selected = category; rebuildWidgets();
            }).bounds(px + 10, yy, catW, catH).build());
        }
        int contentX = px + leftW + 8;
        int contentW = Math.max(1, panelW - leftW - 18);
        int colGap = 6;
        int buttonW = Math.max(1, (contentW - colGap) / 2);
        int row = 0;
        if (selected.equals("Combat")) {
            addControl(contentX, catY, buttonW, "KillAura", () -> MinovClient.toggleAura(), () -> on(MinovClient.isAuraEnabled()));
            addControl(contentX + buttonW + colGap, catY, buttonW, "Target players", () -> MinovClient.toggleTargetPlayers(), () -> on(MinovClient.isTargetPlayers()));
            addControl(contentX, catY + 28, buttonW, "Range", () -> MinovClient.cycleAuraRange(), () -> String.format(java.util.Locale.ROOT, "%.1f", MinovClient.getAuraRange()));
            addControl(contentX + buttonW + colGap, catY + 28, buttonW, "Attack delay", () -> MinovClient.cycleAttackDelay(), () -> MinovClient.getAttackDelay() + " ticks");
            addControl(contentX, catY + 56, buttonW, "Rotation", () -> MinovClient.cycleRotationMode(), () -> MinovClient.getRotationMode().name());
        } else if (selected.equals("HUD")) {
            addControl(contentX, catY, buttonW, "HUD master", () -> MinovClient.toggleHud(), () -> on(MinovClient.isHudEnabled()));
            addControl(contentX + buttonW + colGap, catY, buttonW, "HUD style", () -> MinovClient.cycleHudStyle(), () -> MinovClient.getHudStyle().name());
            addControl(contentX, catY + 28, buttonW, "FPS", () -> MinovClient.toggleHudFps(), () -> on(MinovClient.isHudFps()));
            addControl(contentX + buttonW + colGap, catY + 28, buttonW, "Coordinates", () -> MinovClient.toggleHudCoords(), () -> on(MinovClient.isHudCoords()));
            addControl(contentX, catY + 56, buttonW, "Target HUD", () -> MinovClient.toggleTargetHud(), () -> on(MinovClient.isTargetHud()));
            addControl(contentX + buttonW + colGap, catY + 56, buttonW, "Target ESP", () -> MinovClient.toggleTargetEsp(), () -> on(MinovClient.isTargetEsp()));
            addControl(contentX, catY + 84, buttonW, "Keybind HUD", () -> MinovClient.toggleKeybindHud(), () -> on(MinovClient.isKeybindHud()));
            addControl(contentX + buttonW + colGap, catY + 84, buttonW, "Cooldown HUD", () -> MinovClient.toggleCooldownHud(), () -> on(MinovClient.isCooldownHud()));
        }
        for (String feature : FEATURES) {
            if (!feature.startsWith(selected + ":")) continue;
            String name = feature.substring(feature.indexOf(':') + 1);
            int col = row % 2;
            int line = row / 2;
            int yy = catY + line * 28;
            if (yy + 22 > py + panelH - 32) break;
            addRenderableWidget(Button.builder(Component.literal(label(feature, name)), b -> {
                MinovClient.toggleFeature(feature); b.setMessage(Component.literal(label(feature, name)));
            }).bounds(contentX + col * (buttonW + colGap), yy, buttonW, 22).build());
            row++;
        }
        if (selected.equals("Combat Visuals")) {
            int yy = Math.min(py + panelH - 58, catY + 4 * 28);
            addRenderableWidget(Button.builder(Component.literal("Target ESP: " + on(MinovClient.isTargetEsp())), b -> {
                MinovClient.toggleTargetEsp(); b.setMessage(Component.literal("Target ESP: " + on(MinovClient.isTargetEsp())));
            }).bounds(contentX, yy, buttonW, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Target HUD: " + on(MinovClient.isTargetHud())), b -> {
                MinovClient.toggleTargetHud(); b.setMessage(Component.literal("Target HUD: " + on(MinovClient.isTargetHud())));
            }).bounds(contentX + buttonW + colGap, yy, buttonW, 22).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(px + panelW - 78, py + panelH - 27, 68, 20).build());
    }

    private void addControl(int x, int y, int w, String name, Runnable action, java.util.function.Supplier<String> value) {
        addRenderableWidget(Button.builder(Component.literal(name + ": " + value.get()), b -> {
            action.run();
            b.setMessage(Component.literal(name + ": " + value.get()));
        }).bounds(x, y, w, 22).build());
    }

    private static String label(String id, String name) {
        return name + ": " + on(MinovClient.isFeatureEnabled(id));
    }
    private static String on(boolean value) { return value ? "ON" : "OFF"; }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xB9000000);
        int panelW = Math.max(1, Math.min(520, width - 16));
        int panelH = Math.max(1, Math.min(360, height - 16));
        int x = (width - panelW) / 2, y = (height - panelH) / 2;
        g.fill(x, y, x + panelW, y + panelH, 0xF0101116);
        g.fill(x, y, x + panelW, y + 3, YELLOW);
        g.drawString(font, "MINOV", x + 12, y + 12, WHITE, false);
        g.drawString(font, "v0.5.0  /  " + selected.toUpperCase(java.util.Locale.ROOT), x + 58, y + 12, MUTED, false);
        g.fill(x + 8, y + 33, x + panelW - 8, y + 34, 0xFF34363D);
        super.render(g, mx, my, delta);
    }
    @Override public boolean isPauseScreen() { return false; }
}
