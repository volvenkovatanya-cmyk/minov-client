package dev.minov.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Minimal black and electric-blue MINOV title screen. */
public final class MinovMainMenuScreen extends Screen {
    private static final int BLUE = 0xFF168CFF;
    private static final int WHITE = 0xFFF2F4F8;
    private static final int MUTED = 0xFF969EAC;
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("minov", "textures/gui/minov_logo.png");

    public MinovMainMenuScreen() { super(Component.literal("Minov Client")); }

    @Override protected void init() {
        clearWidgets();
        int w = Math.max(116, Math.min(190, width / 4));
        int gap = 7, h = Math.max(20, Math.min(27, (height - 70 - gap * 3) / 4));
        int x = width - w - Math.max(24, width / 12);
        int y = (height - (h * 4 + gap * 3)) / 2;
        addRenderableWidget(button("Singleplayer", x, y, w, h, () -> Minecraft.getInstance().setScreen(new SelectWorldScreen(this))));
        addRenderableWidget(button("Multiplayer", x, y + h + gap, w, h, () -> Minecraft.getInstance().setScreen(new JoinMultiplayerScreen(this))));
        addRenderableWidget(button("Settings", x, y + (h + gap) * 2, w, h, () -> Minecraft.getInstance().setScreen(new OptionsScreen(this, Minecraft.getInstance().options))));
        addRenderableWidget(button("Quit", x, y + (h + gap) * 3, w, h, () -> Minecraft.getInstance().stop()));
    }

    private Button button(String label, int x, int y, int w, int h, Runnable action) {
        return Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, h).build();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xFF07090E);
        g.fill(0, 0, width, 2, BLUE);
        g.fill(0, height - 2, width, height, 0xFF101A2A);
        int logoW = Math.min(width / 2, 340), logoH = logoW * 640 / 927;
        int logoX = Math.max(12, width / 2 - logoW / 2 - 70);
        int logoY = Math.max(8, height / 2 - logoH / 2 - 8);
        g.blit(LOGO, logoX, logoY, 0, 0, logoW, logoH, 927, 640);
        g.drawString(font, "MINOV CLIENT  /  FABRIC 1.21.11", 16, height - 18, MUTED, false);
        g.drawString(font, "BLUE  EDITION", 18, 18, BLUE, true);
        super.render(g, mx, my, delta);
    }
    @Override public boolean isPauseScreen() { return false; }
}
