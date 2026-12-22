package dev.minov.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

/**
 * Minov's custom title screen. The layout follows the black/yellow concept:
 * large centered branding, central navigation, compact info card and a right
 * module-category rail. All controls remain normal Minecraft screen buttons.
 */
public final class MinovMainMenuScreen extends Screen {
    private static final int YELLOW = 0xFFFFC928;
    private static final int WHITE = 0xFFF0F1F4;
    private static final int MUTED = 0xFF9AA0AA;

    public MinovMainMenuScreen() {
        super(Component.literal("Minov Client"));
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(300, Math.max(210, this.width / 4));
        int buttonX = this.width / 2 - buttonWidth / 2;
        int buttonY = this.height / 2 + 20;
        int buttonHeight = 24;
        int gap = 9;

        this.addRenderableWidget(Button.builder(Component.literal("▶   Одиночная игра"),
                b -> Minecraft.getInstance().setScreen(new SelectWorldScreen(this)))
                .bounds(buttonX, buttonY, buttonWidth, buttonHeight).build());
        this.addRenderableWidget(Button.builder(Component.literal("◎   Сетевая игра"),
                b -> Minecraft.getInstance().setScreen(new JoinMultiplayerScreen(this)))
                .bounds(buttonX, buttonY + buttonHeight + gap, buttonWidth, buttonHeight).build());
        this.addRenderableWidget(Button.builder(Component.literal("⚙   Настройки"),
                b -> Minecraft.getInstance().setScreen(
                        new OptionsScreen(this, Minecraft.getInstance().options)))
                .bounds(buttonX, buttonY + (buttonHeight + gap) * 2, buttonWidth, buttonHeight).build());
        this.addRenderableWidget(Button.builder(Component.literal("↗   Выйти из игры"),
                b -> Minecraft.getInstance().stop())
                .bounds(buttonX, buttonY + (buttonHeight + gap) * 3, buttonWidth, buttonHeight).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Stylized dark Minecraft-like backdrop, built from vanilla draw calls.
        g.fill(0, 0, width, height, 0xFF171923);
        g.fill(0, 0, width, height / 2, 0xFF20212B);
        g.fill(0, height / 2, width, height, 0xFF11151A);
        // Warm horizon glow and blocky distant landscape.
        g.fill(0, height / 2 - 30, width, height / 2 + 3, 0xFF34303A);
        g.fill(0, height / 2 + 3, width, height / 2 + 7, 0xFF4B3430);
        g.fill(0, height / 2 + 7, width, height, 0xFF15191B);
        for (int i = 0; i < 18; i++) {
            int bx = (i * 137 + 23) % Math.max(1, width);
            int bh = 22 + (i * 19 % Math.max(23, height / 4));
            int by = height / 2 + 10 + (i % 3) * 9;
            g.fill(bx, by, bx + 70 + (i % 4) * 13, by + bh, 0x33101010);
        }
        // Edge vignette and yellow accent line.
        g.fill(0, 0, width, 3, YELLOW);
        g.fill(0, 0, 4, height, YELLOW);
        g.fill(width - 2, 0, width, height, 0x55FFC928);
        g.fill(0, height - 2, width, height, 0x55FFC928);

        // Top-left compact stats card.
        panel(g, 14, 14, 205, 78);
        g.drawString(font, "FPS:  —", 27, 26, YELLOW, false);
        g.drawString(font, "XYZ:  in-game", 27, 43, WHITE, false);
        g.drawString(font, "MINOV CLIENT", 27, 61, MUTED, false);

        // Main brand lockup — typography only, without a mascot.
        int center = width / 2;
        int logoY = Math.max(55, height / 6);
        g.drawCenteredString(font, "MINOV", center, logoY + 20, WHITE);
        g.drawCenteredString(font, "CLIENT", center, logoY + 50, YELLOW);
        g.drawCenteredString(font, "BLACK  /  YELLOW  •  FABRIC", center,
                logoY + 77, MUTED);

        // Right-side module navigation rail (visual categories, like the concept).
        int railWidth = Math.min(210, Math.max(165, width / 7));
        int railX = width - railWidth - 16;
        int railY = Math.max(20, height / 2 - 150);
        panel(g, railX, railY, railWidth, 264);
        g.drawString(font, "◆  MINOV CLIENT", railX + 13, railY + 14, YELLOW, false);
        String[] groups = {"⚔  Combat", "➤  Movement", "●  Player",
                "▣  Render", "⚙  Misc", "◆  Configs"};
        for (int i = 0; i < groups.length; i++) {
            int yy = railY + 48 + i * 33;
            if (i == 0) g.fill(railX + 5, yy - 4, railX + 8, yy + 20, YELLOW);
            g.drawString(font, groups[i], railX + 15, yy, i == 0 ? YELLOW : WHITE, false);
            g.drawString(font, "›", railX + railWidth - 18, yy, MUTED, false);
        }

        // Bottom-left version label and bottom-right welcome note.
        panel(g, 14, height - 42, 170, 28);
        g.drawString(font, "MINOV CLIENT  v0.3.4", 25, height - 33, WHITE, false);
        panel(g, width - 220, height - 54, 204, 40);
        g.drawString(font, "Спасибо, что играешь", width - 207, height - 43, WHITE, false);
        g.drawString(font, "с Minov!  ♥", width - 207, height - 27, YELLOW, false);

        super.render(g, mouseX, mouseY, delta);
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xD90B0D11);
        g.fill(x, y, x + w, y + 2, YELLOW);
        g.fill(x, y, x + 2, y + h, 0xFFFFC928);
        g.fill(x + w - 1, y, x + w, y + h, 0x665B4A1B);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
