package dev.minov.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Custom dark, card-based Minov interface. No vanilla Minecraft buttons are used. */
public final class MinovScreen extends Screen {
    private static final int BG = 0xF0101116;
    private static final int PANEL = 0xFF191B21;
    private static final int CARD = 0xFF202229;
    private static final int CARD_HOVER = 0xFF292C34;
    private static final int YELLOW = 0xFF168CFF;
    private static final int WHITE = 0xFFF2F3F5;
    private static final int MUTED = 0xFF9296A1;
    private static final List<String> CATEGORIES = List.of(
            "Combat", "Visuals", "HUD", "Animations", "Camera", "Cosmetics",
            "World", "Movement", "Inventory", "Interface", "Fun");
    private static final List<String> FEATURES = List.of(
            
            "Camera:Zoom", "Camera:No Bobbing",
            
            "World:Fullbright",
            
            "Movement:Sprint Assist",
            "Inventory:Inventory HUD", "Inventory:Armor HUD",
            "Interface:ArrayList", "Interface:Custom Crosshair", "Interface:Watermark",
            "Animations:Swing Animations", "Cosmetics:Sparkle Trail",
            "Fun:Emotes", "Fun:Spin Effect", "Fun:Funny Hat", "Fun:Pet Companion");
    private String selected = "Combat";
    private int panelX, panelY, panelW, panelH, sidebarW, contentX, contentW, cardW;
    private int scroll;

    public MinovScreen() { super(Component.literal("MINOV CLIENT")); }

    private void layout() {
        panelW = Math.min(760, Math.max(320, width - 28));
        panelH = Math.min(470, Math.max(260, height - 28));
        panelX = (width - panelW) / 2; panelY = (height - panelH) / 2;
        sidebarW = Math.max(112, Math.min(166, panelW / 4));
        contentX = panelX + sidebarW + 22;
        contentW = panelW - sidebarW - 42;
        cardW = Math.max(110, (contentW - 12) / 2);
    }

    @Override protected void init() { layout(); }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        layout();
        g.fill(0, 0, width, height, 0xA9000000);
        g.fill(panelX + 5, panelY + 7, panelX + panelW + 5, panelY + panelH + 7, 0x55000000);
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        g.fill(panelX, panelY, panelX + panelW, panelY + 3, YELLOW);
        g.fill(panelX, panelY + 3, panelX + sidebarW, panelY + panelH, 0xFF14161B);

        g.blit(net.minecraft.resources.Identifier.fromNamespaceAndPath("minov", "textures/gui/minov_logo.png"),
                contentX, panelY + 7, 0, 0, 72, 50, 927, 640);
        g.drawString(font, "MINOV CLIENT", contentX + 82, panelY + 19, WHITE, true);
        g.drawString(font, "v0.6.9  /  FABRIC", contentX + 82, panelY + 32, MUTED, false);
        g.fill(panelX + 14, panelY + 55, panelX + sidebarW - 14, panelY + 56, 0xFF2A2D35);

        int sy = panelY + 70;
        for (String category : CATEGORIES) {
            boolean active = category.equals(selected);
            int h = 27;
            int bx = panelX + 10, bw = sidebarW - 20;
            if (active) {
                g.fill(bx, sy, bx + bw, sy + h, 0xFF102B4A);
                g.fill(bx, sy + 5, bx + 3, sy + h - 5, YELLOW);
            } else if (mx >= bx && mx <= bx + bw && my >= sy && my <= sy + h) {
                g.fill(bx, sy, bx + bw, sy + h, CARD_HOVER);
            }
            g.drawString(font, category, bx + 12, sy + 9, active ? YELLOW : MUTED, active);
            sy += 32;
        }

        g.drawString(font, selected.toUpperCase(java.util.Locale.ROOT), contentX, panelY + 22, WHITE, true);
        g.drawString(font, "MODULES  /  SETTINGS  /  PROFILES", contentX, panelY + 37, MUTED, false);
        g.fill(contentX, panelY + 55, panelX + panelW - 18, panelY + 56, 0xFF2A2D35);

        int y = panelY + 70 - scroll;
        if (selected.equals("Combat")) {
            drawControl(g, mx, my, contentX, y, cardW, "KILLAURA", "Automatically attacks nearby players", MinovClient.isAuraEnabled());
            drawControl(g, mx, my, contentX + cardW + 12, y, cardW, "TARGET PLAYERS", "Player targeting filter", MinovClient.isTargetPlayers());
            y += 66;
            drawValue(g, mx, my, contentX, y, cardW, "ATTACK RANGE", String.format(java.util.Locale.ROOT, "%.1f blocks", MinovClient.getAuraRange()), "Click to change range");
            drawValue(g, mx, my, contentX + cardW + 12, y, cardW, "ATTACK DELAY", MinovClient.getAttackDelay() + " ticks", "Click to change delay");
            y += 66;
            drawValue(g, mx, my, contentX, y, cardW, "ROTATION MODE", MinovClient.getRotationMode().name(), "Click to cycle mode");
            drawValue(g, mx, my, contentX + cardW + 12, y, cardW, "SERVER ROTATION", profileLabel(),
                    String.format(java.util.Locale.ROOT, "Turn cap: %.0f°/tick", MinovClient.getRotationSpeed()));
        } else if (selected.equals("HUD")) {
            drawControl(g, mx, my, contentX, y, cardW, "HUD MASTER", "Show or hide the interface overlay", MinovClient.isHudEnabled());
            drawValue(g, mx, my, contentX + cardW + 12, y, cardW, "HUD PRESET", MinovClient.getHudStyle().name(), "Click to cycle preset");
            y += 66;
            drawControl(g, mx, my, contentX, y, cardW, "FPS COUNTER", "Display current frame rate", MinovClient.isHudFps());
            drawControl(g, mx, my, contentX + cardW + 12, y, cardW, "COORDINATES", "Display player coordinates", MinovClient.isHudCoords());
            y += 66;
            drawControl(g, mx, my, contentX, y, cardW, "TARGET HUD", "Display target information", MinovClient.isTargetHud());
            drawControl(g, mx, my, contentX + cardW + 12, y, cardW, "TARGET ESP", "Highlight the current target", MinovClient.isTargetEsp());
            y += 66;
            drawControl(g, mx, my, contentX, y, cardW, "KEYBINDS", "Show active client keybinds", MinovClient.isKeybindHud());
            drawControl(g, mx, my, contentX + cardW + 12, y, cardW, "COOLDOWNS", "Show attack and aura state", MinovClient.isCooldownHud());
        } else {
            int row = 0;
            for (String feature : FEATURES) {
                if (!feature.startsWith(selected + ":")) continue;
                String name = feature.substring(feature.indexOf(':') + 1);
                int col = row % 2, line = row / 2;
                boolean implemented = List.of("Movement:Sprint Assist", "World:Fullbright", "Camera:No Bobbing", "Camera:Zoom", "Inventory:Inventory HUD", "Inventory:Armor HUD", "Interface:ArrayList", "Interface:Custom Crosshair", "Interface:Watermark", "Animations:Swing Animations", "Cosmetics:Sparkle Trail").contains(feature);
                boolean enabled = switch (feature) {
                    case "Movement:Sprint Assist" -> MinovClient.isSprintAssist();
                    case "World:Fullbright" -> MinovClient.isFullbright();
                    case "Camera:No Bobbing" -> MinovClient.isNoBobbing();
                    case "Camera:Zoom" -> MinovClient.isZoom();
                    case "Inventory:Inventory HUD" -> MinovClient.isInventoryHud();
                    case "Inventory:Armor HUD" -> MinovClient.isArmorHud();
                    case "Interface:ArrayList" -> MinovClient.isArrayListHud();
                    case "Interface:Custom Crosshair" -> MinovClient.isCustomCrosshair();
                    case "Interface:Watermark" -> MinovClient.isWatermarkHud();
                    case "Animations:Swing Animations" -> MinovClient.isSwingAnimations();
                    case "Cosmetics:Sparkle Trail" -> MinovClient.isCosmetics();
                    default -> MinovClient.isFeatureEnabled(feature);
                };
                String description = implemented ? switch (feature) {
                    case "Movement:Sprint Assist" -> "Auto-sprint while moving forward";
                    case "World:Fullbright" -> "Maximum vanilla brightness";
                    case "Camera:No Bobbing" -> "Disable camera walking sway";
                    case "Camera:Zoom" -> "Set camera FOV to 30 degrees";
                    case "Inventory:Inventory HUD" -> "Show held item and stack count";
                    case "Inventory:Armor HUD" -> "Show equipped armor and durability";
                    case "Interface:ArrayList" -> "List enabled client modules on screen";
                    case "Interface:Custom Crosshair" -> "Draw a yellow minimal crosshair";
                    case "Interface:Watermark" -> "Show or hide the MINOV watermark";
                    case "Animations:Swing Animations" -> "Play the hand swing on automated attacks";
                    case "Cosmetics:Sparkle Trail" -> "Local yellow-white particle trail around you";
                    default -> "Implemented";
                } : "Experimental toggle — not implemented";
                drawControl(g, mx, my, contentX + col * (cardW + 12), y + line * 66, cardW,
                        name.toUpperCase(java.util.Locale.ROOT), description, enabled);
                row++;
            }
            if (row == 0) g.drawString(font, "More modules are coming soon", contentX, y + 8, MUTED, false);
        }

        g.fill(panelX + sidebarW, panelY + panelH - 34, panelX + panelW, panelY + panelH, 0xFF15171C);
        g.drawString(font, "RIGHT SHIFT  /  CLOSE", panelX + sidebarW + 18, panelY + panelH - 21, MUTED, false);
        g.drawString(font, "MINOV  •  CLIENT UI", panelX + panelW - 145, panelY + panelH - 21, YELLOW, false);
    }

    private void drawControl(GuiGraphics g, int mx, int my, int x, int y, int w, String title, String subtitle, boolean enabled) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + 54;
        g.fill(x, y, x + w, y + 54, hover ? CARD_HOVER : CARD);
        g.drawString(font, title, x + 10, y + 10, WHITE, true);
        g.drawString(font, subtitle, x + 10, y + 27, MUTED, false);
        int sx = x + w - 39, sy = y + 18;
        g.fill(sx, sy, sx + 28, sy + 15, enabled ? 0xFF123E70 : 0xFF383B43);
        int dot = enabled ? sx + 16 : sx + 2;
        g.fill(dot, sy + 2, dot + 11, sy + 13, enabled ? YELLOW : 0xFF9296A1);
        g.drawString(font, enabled ? "ON" : "OFF", x + w - 40, y + 39, enabled ? YELLOW : MUTED, false);
    }

    private void drawValue(GuiGraphics g, int mx, int my, int x, int y, int w, String title, String value, String hint) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + 54;
        g.fill(x, y, x + w, y + 54, hover ? CARD_HOVER : CARD);
        g.drawString(font, title, x + 10, y + 9, MUTED, true);
        g.drawString(font, value, x + 10, y + 26, YELLOW, true);
        g.drawString(font, hint, x + 10, y + 40, MUTED, false);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();
        if (button != 0) return super.mouseClicked(event, doubleClick);
        layout();
        int sy = panelY + 70;
        for (String category : CATEGORIES) {
            if (mx >= panelX + 10 && mx <= panelX + sidebarW - 10 && my >= sy && my <= sy + 27) {
                selected = category; scroll = 0; return true;
            }
            sy += 32;
        }
        int x = contentX, y = panelY + 70 - scroll;
        if (selected.equals("Combat")) {
            if (hit(mx,my,x,y,cardW)) MinovClient.toggleAura();
            else if (hit(mx,my,x+cardW+12,y,cardW)) MinovClient.toggleTargetPlayers();
            else if (hit(mx,my,x,y+66,cardW)) MinovClient.cycleAuraRange();
            else if (hit(mx,my,x+cardW+12,y+66,cardW)) MinovClient.cycleAttackDelay();
            else if (hit(mx,my,x,y+132,cardW)) MinovClient.cycleRotationMode();
            else if (hit(mx,my,x+cardW+12,y+132,cardW)) MinovClient.cycleRotationProfile();
            else return super.mouseClicked(event, doubleClick);
            return true;
        }
        if (selected.equals("HUD")) {
            if (hit(mx,my,x,y,cardW)) MinovClient.toggleHud();
            else if (hit(mx,my,x+cardW+12,y,cardW)) MinovClient.cycleHudStyle();
            else if (hit(mx,my,x,y+66,cardW)) MinovClient.toggleHudFps();
            else if (hit(mx,my,x+cardW+12,y+66,cardW)) MinovClient.toggleHudCoords();
            else if (hit(mx,my,x,y+132,cardW)) MinovClient.toggleTargetHud();
            else if (hit(mx,my,x+cardW+12,y+132,cardW)) MinovClient.toggleTargetEsp();
            else if (hit(mx,my,x,y+198,cardW)) MinovClient.toggleKeybindHud();
            else if (hit(mx,my,x+cardW+12,y+198,cardW)) MinovClient.toggleCooldownHud();
            else return super.mouseClicked(event, doubleClick);
            return true;
        }
        int row = 0;
        for (String feature : FEATURES) {
            if (!feature.startsWith(selected + ":")) continue;
            int col = row % 2, line = row / 2;
            if (hit(mx,my,x+col*(cardW+12),y+line*66,cardW)) {
                switch (feature) {
                    case "Movement:Sprint Assist" -> MinovClient.toggleSprintAssist();
                    case "World:Fullbright" -> MinovClient.toggleFullbright();
                    case "Camera:No Bobbing" -> MinovClient.toggleNoBobbing();
                    case "Camera:Zoom" -> MinovClient.toggleZoom();
                    case "Inventory:Inventory HUD" -> MinovClient.toggleInventoryHud();
                    case "Inventory:Armor HUD" -> MinovClient.toggleArmorHud();
                    case "Interface:ArrayList" -> MinovClient.toggleArrayListHud();
                    case "Interface:Custom Crosshair" -> MinovClient.toggleCustomCrosshair();
                    case "Interface:Watermark" -> MinovClient.toggleWatermarkHud();
                    case "Animations:Swing Animations" -> MinovClient.toggleSwingAnimations();
                    case "Cosmetics:Sparkle Trail" -> MinovClient.toggleCosmetics();
                    default -> MinovClient.toggleFeature(feature);
                }
                return true;
            }
            row++;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static String profileLabel() {
        return switch (MinovClient.getRotationProfile()) {
            case CUSTOM -> "CUSTOM";
            case FUNTIME -> "FUN TIME";
            case SPOOKYTIME -> "SPOOKY TIME";
            case REALLYWORLD -> "REALLYWORLD";
        };
    }

    private static boolean hit(double mx, double my, int x, int y, int w) {
        return mx >= x && mx <= x + w && my >= y && my <= y + 54;
    }
    @Override public boolean isPauseScreen() { return false; }
}
