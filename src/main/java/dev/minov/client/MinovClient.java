package dev.minov.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;
import java.util.HashMap;
import java.util.Map;

public final class MinovClient implements ClientModInitializer {
    private static KeyMapping menuKey, toggleAuraKey, toggleHudKey;
    private static boolean auraEnabled = false, hudEnabled = false;
    private static int attackCooldown = 0;
    private static double auraRange = 3.2;
    private static int attackDelay = 10;
    private static RotationMode rotationMode = RotationMode.SNAP;
    private static boolean targetPlayers = true;
    private static boolean hudFps = false;
    private static boolean hudCoords = false;
    private static boolean targetHud = false, keybindHud = false, cooldownHud = false, targetEsp = false;
    private static Player espTarget = null;
    private static Player currentTarget = null;
    private static int targetLostTicks = 0;
    private static long hudFrame = 0;
    public enum HudStyle { MINOV, COMPACT, CLASSIC, ARENA }
    private static HudStyle hudStyle = HudStyle.MINOV;
    private static final Map<String, Boolean> EXTRA_FEATURES = new HashMap<>();
    public static boolean isFeatureEnabled(String id) { return EXTRA_FEATURES.getOrDefault(id, false); }
    public static void toggleFeature(String id) { EXTRA_FEATURES.put(id, !isFeatureEnabled(id)); }

    public enum RotationMode { SNAP, SMOOTH, NONE }
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("minov", "main"));

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.minov.open_menu", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        toggleAuraKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.minov.toggle_aura", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R, CATEGORY));
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.minov.toggle_hud", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H, CATEGORY));

        HudElementRegistry.attachElementAfter(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("minov", "client_hud"),
                (g, delta) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (!hudEnabled || mc.player == null || mc.level == null) return;
                    hudFrame++;
                    if (hudStyle == HudStyle.COMPACT) {
                        int yy = 8;
                        g.fill(8, yy, 174, yy + 20, 0xB9000000);
                        g.drawString(mc.font, "MINOV  |  " + mc.getFps() + " FPS", 16, yy + 6, 0xFFFFC928, false);
                        if (targetHud && currentTarget != null && targetLostTicks < 20) {
                            g.fill(8, yy + 24, 174, yy + 57, 0xB9000000);
                            g.drawString(mc.font, currentTarget.getName().getString(), 16, yy + 29, 0xFFFFFFFF, false);
                            g.drawString(mc.font, String.format(java.util.Locale.ROOT, "%.1f HP", currentTarget.getHealth()), 16, yy + 43, 0xFFFFC928, false);
                        }
                        return;
                    }
                    if (hudStyle == HudStyle.CLASSIC) {
                        g.fill(8, 8, 190, 62, 0x99000000);
                        g.drawString(mc.font, "MINOV CLIENT", 14, 14, 0xFFFFC928, false);
                        g.drawString(mc.font, "FPS: " + mc.getFps(), 14, 28, 0xFFFFFFFF, false);
                        g.drawString(mc.font, String.format(java.util.Locale.ROOT, "XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), 14, 42, 0xFFFFFFFF, false);
                        if (targetHud && currentTarget != null && targetLostTicks < 20) {
                            g.fill(mc.getWindow().getGuiScaledWidth()/2 - 80, 10, mc.getWindow().getGuiScaledWidth()/2 + 80, 42, 0xAA000000);
                            g.drawCenteredString(mc.font, currentTarget.getName().getString() + "  " + String.format(java.util.Locale.ROOT, "%.1f HP", currentTarget.getHealth()), mc.getWindow().getGuiScaledWidth()/2, 21, 0xFFFFFFFF);
                        }
                        return;
                    }
                    if (hudStyle == HudStyle.ARENA) {
                        int sw = mc.getWindow().getGuiScaledWidth();
                        g.fill(sw/2 - 92, 8, sw/2 + 92, 34, 0xCC101014);
                        g.fill(sw/2 - 92, 8, sw/2 + 92, 10, 0xFFFFC928);
                        String label = currentTarget != null && targetLostTicks < 20 ? currentTarget.getName().getString() : "NO TARGET";
                        String hp = currentTarget != null && targetLostTicks < 20 ? String.format(java.util.Locale.ROOT, "  %.1f HP", currentTarget.getHealth()) : "";
                        g.drawCenteredString(mc.font, label + hp, sw/2, 18, 0xFFFFFFFF);
                        g.fill(8, 8, 128, 42, 0xAA101014);
                        g.drawString(mc.font, "FPS " + mc.getFps(), 16, 14, 0xFFFFC928, false);
                        g.drawString(mc.font, "PING  --", 16, 28, 0xFFFFFFFF, false);
                        return;
                    }
                    int pulse = (int)(Math.sin(hudFrame * 0.075) * 34.0 + 221.0);
                    int accent = (pulse << 24) | 0x00FFC928;
                    int wmX = 10, wmY = 8;
                    g.fill(wmX, wmY, wmX + 128, wmY + 25, 0xC9000000);
                    g.fill(wmX, wmY, wmX + 3, wmY + 25, accent);
                    g.drawString(mc.font, "MINOV CLIENT", wmX + 10, wmY + 8, accent, false);
                    int x = 10, y = 42;
                    if (hudFps || hudCoords) {
                        g.fill(x, y, x + 170, y + 42, 0xB9101115);
                        g.fill(x, y, x + 170, y + 2, 0xFFFFC928);
                        if (hudFps) g.drawString(mc.font, "FPS  " + mc.getFps(), x + 9, y + 8, 0xFFF2F2F2, false);
                        if (hudCoords) {
                            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
                            g.drawString(mc.font, coords, x + 9, y + 24, 0xFFB8BBC4, false);
                        }
                    }
                    if (targetHud && currentTarget != null && targetLostTicks < 20) {
                        int tx = mc.getWindow().getGuiScaledWidth() / 2 - 105, ty = 12;
                        float hp = currentTarget.getHealth(), max = currentTarget.getMaxHealth();
                        float pct = max <= 0 ? 0 : Math.max(0, Math.min(1, hp / max));
                        g.fill(tx, ty, tx + 210, ty + 42, 0xD9101115);
                        int targetAccent = (((int)(Math.sin(hudFrame * 0.09) * 25 + 230)) << 24) | 0x00FFC928;
                        g.fill(tx, ty, tx + 210, ty + 2, targetAccent);
                        g.drawString(mc.font, "TARGET", tx + 9, ty + 7, 0xFFFFC928, false);
                        g.drawString(mc.font, currentTarget.getName().getString(), tx + 9, ty + 20, 0xFFFFFFFF, false);
                        g.drawString(mc.font, String.format(java.util.Locale.ROOT, "%.1f HP", hp), tx + 157, ty + 20, 0xFFF2F2F2, false);
                        g.fill(tx + 9, ty + 33, tx + 201, ty + 37, 0xFF383838);
                        g.fill(tx + 9, ty + 33, tx + 9 + (int)(192 * pct), ty + 37, pct > .5f ? 0xFF72E58A : 0xFFFF6666);
                    }
                    int right = mc.getWindow().getGuiScaledWidth() - 112;
                    if (keybindHud) {
                        int ky = mc.getWindow().getGuiScaledHeight() - 55;
                        g.fill(right, ky, right + 102, ky + 43, 0xC9101115);
                        g.fill(right, ky, right + 102, ky + 2, 0xFFFFC928);
                        g.drawString(mc.font, "KEYBINDS", right + 8, ky + 7, 0xFFFFC928, false);
                        g.drawString(mc.font, "Aura [R] " + (auraEnabled ? "ON" : "OFF"), right + 8, ky + 19, 0xFFF2F2F2, false);
                        g.drawString(mc.font, "HUD [H] " + (hudEnabled ? "ON" : "OFF"), right + 8, ky + 31, 0xFFF2F2F2, false);
                    }
                    if (cooldownHud) {
                        int cy = 82;
                        g.fill(10, cy, 132, cy + 48, 0xC9101115);
                        g.fill(10, cy, 132, cy + 2, 0xFFFFC928);
                        g.drawString(mc.font, "COOLDOWNS", 18, cy + 7, 0xFFFFC928, false);
                        g.drawString(mc.font, "Attack " + (mc.player.getAttackStrengthScale(0) >= 1 ? "READY" : "WAIT"), 18, cy + 20, 0xFFF2F2F2, false);
                        g.drawString(mc.font, "Aura " + (auraEnabled ? "ACTIVE" : "OFF"), 18, cy + 33, auraEnabled ? 0xFF8DFF9B : 0xFFFF8585, false);
                    }
                });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.player != null && client.level != null && !(client.screen instanceof MinovScreen)) {
                    client.setScreen(new MinovScreen());
                }
            }
            while (toggleAuraKey.consumeClick()) {
                auraEnabled = !auraEnabled;
                notify(client, "KillAura: " + (auraEnabled ? "ON" : "OFF"));
            }
            while (toggleHudKey.consumeClick()) {
                hudEnabled = !hudEnabled;
                notify(client, "HUD: " + (hudEnabled ? "ON" : "OFF"));
            }
            // Never run combat automation while a screen is open or the player is unavailable.
            if (!auraEnabled || client.player == null || client.level == null
                    || client.gameMode == null || client.player.isSpectator() || client.screen != null) {
                attackCooldown = 0;
                currentTarget = null;
                targetLostTicks = 0;
                if (espTarget != null) espTarget.setGlowingTag(false);
                espTarget = null;
                return;
            }
            Player self = client.player;
            Player target = client.level.getEntitiesOfClass(Player.class,
                    self.getBoundingBox().inflate(auraRange),
                    p -> targetPlayers && p != self && p.isAlive() && !p.isSpectator()
                            && self.distanceToSqr(p) <= auraRange * auraRange
                            && self.hasLineOfSight(p))
                    .stream().min((a, b) -> Double.compare(self.distanceToSqr(a),
                            self.distanceToSqr(b))).orElse(null);
            currentTarget = target;
            targetLostTicks = target == null ? Math.min(targetLostTicks + 1, 20) : 0;
            if (espTarget != null && espTarget != target) espTarget.setGlowingTag(false);
            espTarget = targetEsp ? target : null;
            if (espTarget != null) espTarget.setGlowingTag(true);
            if (attackCooldown > 0) { attackCooldown--; return; }
            if (target != null && self.getAttackStrengthScale(0.0F) >= 1.0F) {
                applyRotation(self, target);
                client.gameMode.attack(self, target);
                self.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                self.resetAttackStrengthTicker();
                attackCooldown = attackDelay;
            }
        });
    }

    private static void notify(Minecraft client, String message) {
        if (client.player != null)
            client.player.displayClientMessage(Component.literal("[Minov] " + message), true);
    }
    private static void applyRotation(Player self, Player target) {
        if (rotationMode == RotationMode.NONE) return;
        double dx = target.getX() - self.getX();
        double dz = target.getZ() - self.getZ();
        double dy = target.getEyeY() - self.getEyeY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        if (rotationMode == RotationMode.SNAP) {
            self.setYRot(yaw);
            self.setXRot(pitch);
        } else {
            self.setYRot(self.getYRot() + wrapDegrees(yaw - self.getYRot()) * 0.35f);
            self.setXRot(self.getXRot() + (pitch - self.getXRot()) * 0.35f);
        }
    }

    private static float wrapDegrees(float value) {
        value %= 360.0f;
        if (value >= 180.0f) value -= 360.0f;
        if (value < -180.0f) value += 360.0f;
        return value;
    }

    public static HudStyle getHudStyle() { return hudStyle; }
    public static void cycleHudStyle() { hudStyle = HudStyle.values()[(hudStyle.ordinal() + 1) % HudStyle.values().length]; }
    public static boolean isHudEnabled() { return hudEnabled; }
    public static boolean isAuraEnabled() { return auraEnabled; }
    public static void toggleAura() { auraEnabled = !auraEnabled; }
    public static void toggleHud() { hudEnabled = !hudEnabled; }
    public static double getAuraRange() { return auraRange; }
    public static void cycleAuraRange() { auraRange = auraRange >= 5.0 ? 2.5 : auraRange + 0.5; }
    public static int getAttackDelay() { return attackDelay; }
    public static void cycleAttackDelay() { attackDelay = attackDelay >= 15 ? 5 : attackDelay + 1; }
    public static RotationMode getRotationMode() { return rotationMode; }
    public static void cycleRotationMode() {
        rotationMode = RotationMode.values()[(rotationMode.ordinal() + 1) % RotationMode.values().length];
    }
    public static boolean isTargetPlayers() { return targetPlayers; }
    public static void toggleTargetPlayers() { targetPlayers = !targetPlayers; }
    public static boolean isHudFps() { return hudFps; }
    public static void toggleHudFps() { hudFps = !hudFps; }
    public static boolean isHudCoords() { return hudCoords; }
    public static void toggleHudCoords() { hudCoords = !hudCoords; }
    public static boolean isTargetHud() { return targetHud; }
    public static void toggleTargetHud() { targetHud = !targetHud; }
    public static boolean isKeybindHud() { return keybindHud; }
    public static void toggleKeybindHud() { keybindHud = !keybindHud; }
    public static boolean isCooldownHud() { return cooldownHud; }
    public static void toggleCooldownHud() { cooldownHud = !cooldownHud; }
    public static boolean isTargetEsp() { return targetEsp; }
    public static void toggleTargetEsp() { targetEsp = !targetEsp; if (!targetEsp && espTarget != null) { espTarget.setGlowingTag(false); espTarget = null; } }
}
