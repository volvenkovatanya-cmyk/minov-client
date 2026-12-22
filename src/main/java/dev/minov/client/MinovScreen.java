package dev.minov.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Responsive, compact ClickGUI. */
public final class MinovScreen extends Screen {
    private static final int YELLOW = 0xFFFFC928;
    private static final int WHITE = 0xFFF1F1F1;
    private static final int MUTED = 0xFF9A9DA5;

    public MinovScreen() { super(Component.literal("Minov Client")); }

    @Override
    protected void init() {
        clearWidgets();
        int panelW = Math.min(440, Math.max(220, this.width - 20));
        int cols = panelW >= 360 ? 2 : 1;
        int gap = 8;
        int buttonW = (panelW - 32 - gap * (cols - 1)) / cols;
        int buttonH = 20;
        int rows = cols == 2 ? 7 : 14;
        int panelH = 58 + rows * 25 + 34;
        int panelX = (this.width - panelW) / 2;
        int panelY = Math.max(4, Math.min((this.height - panelH) / 2, this.height - panelH - 4));
        int startX = panelX + 16;
        int startY = panelY + 42;

        addButton("KILLAURA: " + on(MinovClient.isAuraEnabled()), 0, () -> MinovClient.toggleAura(), () -> "KILLAURA: " + on(MinovClient.isAuraEnabled()));
        addButton("Range: " + String.format(java.util.Locale.ROOT, "%.1f", MinovClient.getAuraRange()), 1, () -> MinovClient.cycleAuraRange(), () -> "Range: " + String.format(java.util.Locale.ROOT, "%.1f", MinovClient.getAuraRange()));
        addButton("Attack delay: " + MinovClient.getAttackDelay(), 2, () -> MinovClient.cycleAttackDelay(), () -> "Attack delay: " + MinovClient.getAttackDelay());
        addButton("Rotation: " + MinovClient.getRotationMode(), 3, () -> MinovClient.cycleRotationMode(), () -> "Rotation: " + MinovClient.getRotationMode());
        addButton("Target players: " + on(MinovClient.isTargetPlayers()), 4, () -> MinovClient.toggleTargetPlayers(), () -> "Target players: " + on(MinovClient.isTargetPlayers()));
        addButton("HUD: " + on(MinovClient.isHudEnabled()), 5, () -> MinovClient.toggleHud(), () -> "HUD: " + on(MinovClient.isHudEnabled()));
        addButton("HUD style: " + MinovClient.getHudStyle(), 6, () -> MinovClient.cycleHudStyle(), () -> "HUD style: " + MinovClient.getHudStyle());
        addButton("FPS: " + on(MinovClient.isHudFps()), 7, () -> MinovClient.toggleHudFps(), () -> "FPS: " + on(MinovClient.isHudFps()));
        addButton("Coordinates: " + on(MinovClient.isHudCoords()), 8, () -> MinovClient.toggleHudCoords(), () -> "Coordinates: " + on(MinovClient.isHudCoords()));
        addButton("Target HUD: " + on(MinovClient.isTargetHud()), 9, () -> MinovClient.toggleTargetHud(), () -> "Target HUD: " + on(MinovClient.isTargetHud()));
        addButton("Keybinds: " + on(MinovClient.isKeybindHud()), 10, () -> MinovClient.toggleKeybindHud(), () -> "Keybinds: " + on(MinovClient.isKeybindHud()));
        addButton("Cooldowns: " + on(MinovClient.isCooldownHud()), 11, () -> MinovClient.toggleCooldownHud(), () -> "Cooldowns: " + on(MinovClient.isCooldownHud()));
        addButton("Target ESP: " + on(MinovClient.isTargetEsp()), 12, () -> MinovClient.toggleTargetEsp(), () -> "Target ESP: " + on(MinovClient.isTargetEsp()));

        int closeY = panelY + panelH - 29;
        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose())
                .bounds(panelX + 16, closeY, panelW - 32, 20).build());
    }

    private void addButton(String initial, int index, Runnable action, java.util.function.Supplier<String> label) {
        int panelW = Math.min(440, Math.max(220, this.width - 20));
        int cols = panelW >= 360 ? 2 : 1;
        int gap = 8;
        int buttonW = (panelW - 32 - gap * (cols - 1)) / cols;
        int rows = cols == 2 ? 7 : 14;
        int panelH = 58 + rows * 25 + 34;
        int panelX = (this.width - panelW) / 2;
        int panelY = Math.max(4, Math.min((this.height - panelH) / 2, this.height - panelH - 4));
        int col = cols == 2 ? index % 2 : 0;
        int row = cols == 2 ? index / 2 : index;
        int x = panelX + 16 + col * (buttonW + gap);
        int y = panelY + 42 + row * 25;
        this.addRenderableWidget(Button.builder(Component.literal(initial), b -> {
            action.run(); b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, buttonW, 20).build());
    }

    private static String on(boolean value) { return value ? "ON" : "OFF"; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xB9000000);
        int panelW = Math.min(440, Math.max(220, this.width - 20));
        int cols = panelW >= 360 ? 2 : 1;
        int rows = cols == 2 ? 7 : 14;
        int panelH = 58 + rows * 25 + 34;
        int x = (width - panelW) / 2;
        int y = Math.max(8, (height - panelH) / 2);
        g.fill(x, y, x + panelW, y + panelH, 0xF0101116);
        g.fill(x, y, x + panelW, y + 3, YELLOW);
        g.drawString(font, "MINOV", x + 16, y + 12, WHITE, false);
        g.drawString(font, "CLIENT  /  SETTINGS", x + 62, y + 12, MUTED, false);
        g.drawString(font, "Right Shift  •  Close: ESC", x + 16, y + panelH - 14, MUTED, false);
        super.render(g, mx, my, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
