package dev.minov.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

/** Minimal responsive black/yellow title screen. */
public final class MinovMainMenuScreen extends Screen {
    private static final int YELLOW = 0xFFFFC928;
    private static final int WHITE = 0xFFF2F2F2;
    private static final int MUTED = 0xFF969AA3;

    public MinovMainMenuScreen() { super(Component.literal("Minov Client")); }

    @Override
    protected void init() {
        clearWidgets();
        int w = Math.max(1, Math.min(280, width - 32));
        int gap = 5;
        int h = Math.max(16, Math.min(22, (height - 48 - gap * 3) / 4));
        int x = (width - w) / 2;
        int total = h * 4 + gap * 3;
        int y = Math.max(4, Math.min(height - total - 4, height / 2 + 12));
        addRenderableWidget(Button.builder(Component.literal("Singleplayer"), b -> Minecraft.getInstance().setScreen(new SelectWorldScreen(this))).bounds(x, y, w, h).build());
        addRenderableWidget(Button.builder(Component.literal("Multiplayer"), b -> Minecraft.getInstance().setScreen(new JoinMultiplayerScreen(this))).bounds(x, y + h + gap, w, h).build());
        addRenderableWidget(Button.builder(Component.literal("Settings"), b -> Minecraft.getInstance().setScreen(new OptionsScreen(this, Minecraft.getInstance().options))).bounds(x, y + (h + gap) * 2, w, h).build());
        addRenderableWidget(Button.builder(Component.literal("Quit"), b -> Minecraft.getInstance().stop()).bounds(x, y + (h + gap) * 3, w, h).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xFF111216);
        g.fill(0, 0, width, 3, YELLOW);
        g.fill(0, height - 2, width, height, 0xFF282A30);
        int center = width / 2;
        int logoY = Math.max(18, height / 2 - 112);
        g.drawCenteredString(font, "MINOV", center, logoY, WHITE);
        g.drawCenteredString(font, "CLIENT", center, logoY + 23, YELLOW);
        g.drawCenteredString(font, "FABRIC  /  1.21.11", center, logoY + 44, MUTED);
        g.drawString(font, "MINOV CLIENT", 12, height - 16, MUTED, false);
        super.render(g, mx, my, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
