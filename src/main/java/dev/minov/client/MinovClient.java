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
import net.minecraft.core.particles.ParticleTypes;
import org.lwjgl.glfw.GLFW;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MinovClient implements ClientModInitializer {
    private static KeyMapping menuKey, toggleAuraKey, toggleHudKey;
    private static boolean auraEnabled = false, hudEnabled = false;
    private static int attackCooldown = 0;
    private static double auraRange = 3.2;
    private static int attackDelay = 10;
    private static RotationMode rotationMode = RotationMode.SNAP;
    private static boolean targetPlayers = true;
    private static boolean sprintAssist = false;
    private static boolean fullbright = false, noBobbing = false, zoom = false;
    private static boolean inventoryHud = false, armorHud = false;
    private static boolean arrayListHud = false, customCrosshair = false, watermarkHud = true;
    private static double savedGamma = 1.0;
    private static boolean savedBobView = true;
    private static int savedFov = 70;
    private static boolean fullbrightApplied = false, noBobbingApplied = false, zoomApplied = false;
    private static boolean hudFps = false;
    private static boolean hudCoords = false;
    private static boolean targetHud = false, keybindHud = false, cooldownHud = false, targetEsp = false;
    private static boolean swingAnimations = true, cosmetics = false;
    private static int cosmeticTick = 0;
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
    public enum RotationProfile { CUSTOM, FUNTIME, SPOOKYTIME, REALLYWORLD }
    private static RotationProfile rotationProfile = RotationProfile.CUSTOM;
    private static float rotationSpeed = 12.0f;
    private static Path configPath;

    private static void applyRotationProfile() {
        switch (rotationProfile) {
            case FUNTIME -> rotationSpeed = 9.0f;
            case SPOOKYTIME -> rotationSpeed = 6.0f;
            case REALLYWORLD -> rotationSpeed = 14.0f;
            case CUSTOM -> rotationSpeed = 12.0f;
        }
    }
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("minov", "main"));

    @Override
    public void onInitializeClient() {
        loadSettings();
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
                    int sw = mc.getWindow().getGuiScaledWidth();
                    int sh = mc.getWindow().getGuiScaledHeight();
                    int accent = (int)(Math.sin(hudFrame * 0.045) * 18 + 237) << 24 | 0x00168CFF;
                    int dark = 0xD9101117;
                    int card = 0xE51A1C23;
                    int text = 0xFFF1F2F4;
                    int muted = 0xFF9A9EAA;

                    if (customCrosshair) {
                        int cx = sw / 2, cy = sh / 2;
                        g.fill(cx - 5, cy, cx - 2, cy + 1, 0xFF168CFF);
                        g.fill(cx + 2, cy, cx + 5, cy + 1, 0xFF168CFF);
                        g.fill(cx, cy - 5, cx + 1, cy - 2, 0xFF168CFF);
                        g.fill(cx, cy + 2, cx + 1, cy + 5, 0xFF168CFF);
                    }
                    if (arrayListHud) {
                        int ay = 10;
                        String[] active = {
                                auraEnabled ? "KillAura" : null,
                                sprintAssist ? "Sprint Assist" : null,
                                fullbright ? "Fullbright" : null,
                                zoom ? "Zoom" : null,
                                noBobbing ? "No Bobbing" : null,
                                inventoryHud ? "Inventory HUD" : null,
                                armorHud ? "Armor HUD" : null
                        };
                        for (String module : active) {
                            if (module == null) continue;
                            int mw = mc.font.width(module) + 12;
                            g.fill(sw - mw - 8, ay, sw - 8, ay + 13, card);
                            g.fill(sw - 10, ay, sw - 8, ay + 13, accent);
                            g.drawString(mc.font, module, sw - mw - 3, ay + 3, text, false);
                            ay += 15;
                        }
                    }
                    if (inventoryHud) {
                        var stack = mc.player.getMainHandItem();
                        String item = stack.isEmpty() ? "Empty hand" : stack.getHoverName().getString() + " x" + stack.getCount();
                        int iy = sh - 30;
                        g.fill(10, iy - 5, 10 + mc.font.width(item) + 18, iy + 13, card);
                        g.fill(10, iy - 5, 13, iy + 13, accent);
                        g.drawString(mc.font, item, 18, iy, text, false);
                    }
                    if (armorHud) {
                        int ax = sw - 126, ay = sh - 76;
                        g.fill(ax, ay, ax + 116, ay + 62, card);
                        g.fill(ax, ay, ax + 116, ay + 2, accent);
                        g.drawString(mc.font, "ARMOR", ax + 8, ay + 7, 0xFF168CFF, true);
                        int line = ay + 20;
                        net.minecraft.world.entity.EquipmentSlot[] armorSlots = {
                                net.minecraft.world.entity.EquipmentSlot.HEAD,
                                net.minecraft.world.entity.EquipmentSlot.CHEST,
                                net.minecraft.world.entity.EquipmentSlot.LEGS,
                                net.minecraft.world.entity.EquipmentSlot.FEET
                        };
                        for (var slot : armorSlots) {
                            var piece = mc.player.getItemBySlot(slot);
                            String label = piece.isEmpty() ? "Empty" : piece.getHoverName().getString();
                            String durability = piece.isEmpty() ? "—" : Integer.toString(piece.getMaxDamage() - piece.getDamageValue());
                            g.drawString(mc.font, label, ax + 8, line, text, false);
                            g.drawString(mc.font, durability, ax + 99 - mc.font.width(durability), line, muted, false);
                            line += 10;
                        }
                    }
                    // All presets share the same modern dark visual language; presets only
                    // change placement and density instead of reverting to vanilla styling.
                    int wmY = 8;
                    if (watermarkHud) {
                        int logoW = hudStyle == HudStyle.COMPACT ? 92 : 112;
                        int logoH = hudStyle == HudStyle.COMPACT ? 64 : 77;
                        int wmX = hudStyle == HudStyle.ARENA ? sw / 2 - logoW / 2 : 10;
                        g.blit(Identifier.fromNamespaceAndPath("minov", "textures/gui/minov_logo.png"),
                                wmX, wmY, 0, 0, logoW, logoH, 927, 640);
                    }

                    int infoX = 12;
                    int infoY = watermarkHud ? wmY + 82 : 10;
                    if (hudFps || hudCoords) {
                        int lines = (hudFps ? 1 : 0) + (hudCoords ? 1 : 0);
                        int infoH = 13 + lines * 14;
                        g.fill(infoX, infoY, infoX + 178, infoY + infoH, card);
                        g.fill(infoX, infoY, infoX + 178, infoY + 2, accent);
                        int lineY = infoY + 9;
                        if (hudFps) {
                            g.drawString(mc.font, "FPS", infoX + 9, lineY, muted, false);
                            g.drawString(mc.font, String.valueOf(mc.getFps()), infoX + 145, lineY, text, true);
                            lineY += 14;
                        }
                        if (hudCoords) {
                            g.drawString(mc.font, "XYZ", infoX + 9, lineY, muted, false);
                            String coords = String.format(java.util.Locale.ROOT, "%.0f  %.0f  %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
                            g.drawString(mc.font, coords, infoX + 38, lineY, text, false);
                        }
                    }

                    if (targetHud && currentTarget != null && targetLostTicks < 20) {
                        int tx = sw / 2 - 106, ty = hudStyle == HudStyle.ARENA ? 43 : 12;
                        float hp = currentTarget.getHealth(), max = currentTarget.getMaxHealth();
                        float pct = max <= 0 ? 0 : Math.max(0, Math.min(1, hp / max));
                        g.fill(tx, ty, tx + 212, ty + 51, card);
                        g.fill(tx, ty, tx + 212, ty + 2, accent);
                        g.drawString(mc.font, "TARGET", tx + 10, ty + 8, 0xFF168CFF, true);
                        g.drawString(mc.font, currentTarget.getName().getString(), tx + 10, ty + 22, text, true);
                        String health = String.format(java.util.Locale.ROOT, "%.1f HP", hp);
                        g.drawString(mc.font, health, tx + 202 - mc.font.width(health), ty + 22, text, false);
                        String distance = String.format(java.util.Locale.ROOT, "%.1fm", mc.player.distanceTo(currentTarget));
                        g.drawString(mc.font, distance, tx + 10, ty + 39, muted, false);
                        g.fill(tx + 10, ty + 38, tx + 202, ty + 42, 0xFF383B43);
                        g.fill(tx + 10, ty + 38, tx + 10 + (int)(192 * pct), ty + 42, pct > .5f ? 0xFF80D99A : 0xFFFF7474);
                    }

                    if (keybindHud) {
                        int kx = sw - 122, ky = sh - 61;
                        g.fill(kx, ky, kx + 110, ky + 49, card);
                        g.fill(kx, ky, kx + 110, ky + 2, accent);
                        g.drawString(mc.font, "KEYBINDS", kx + 9, ky + 8, 0xFF168CFF, true);
                        g.drawString(mc.font, "AURA   R   " + (auraEnabled ? "ON" : "OFF"), kx + 9, ky + 22, text, false);
                        g.drawString(mc.font, "HUD    H   " + (hudEnabled ? "ON" : "OFF"), kx + 9, ky + 35, text, false);
                    }
                    if (cooldownHud) {
                        int cx = 12, cy = hudStyle == HudStyle.COMPACT ? sh - 55 : 87;
                        g.fill(cx, cy, cx + 132, cy + 48, card);
                        g.fill(cx, cy, cx + 132, cy + 2, accent);
                        g.drawString(mc.font, "STATUS", cx + 9, cy + 8, 0xFF168CFF, true);
                        g.drawString(mc.font, "ATTACK", cx + 9, cy + 22, muted, false);
                        g.drawString(mc.font, mc.player.getAttackStrengthScale(0) >= 1 ? "READY" : "WAIT", cx + 76, cy + 22, text, false);
                        g.drawString(mc.font, "AURA", cx + 9, cy + 35, muted, false);
                        g.drawString(mc.font, auraEnabled ? "ACTIVE" : "OFF", cx + 76, cy + 35, auraEnabled ? 0xFF8DFF9B : 0xFFFF8585, false);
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
                saveSettings();
                notify(client, "KillAura: " + (auraEnabled ? "ON" : "OFF"));
            }
            while (toggleHudKey.consumeClick()) {
                hudEnabled = !hudEnabled;
                saveSettings();
                notify(client, "HUD: " + (hudEnabled ? "ON" : "OFF"));
            }
            // Apply reversible client-side visual options.
            if (client.options != null) {
                if (fullbright && !fullbrightApplied) { savedGamma = client.options.gamma().get(); fullbrightApplied = true; }
                if (fullbright) client.options.gamma().set(1.0);
                else if (fullbrightApplied) { client.options.gamma().set(savedGamma); fullbrightApplied = false; }
                if (noBobbing && !noBobbingApplied) { savedBobView = client.options.bobView().get(); noBobbingApplied = true; }
                if (noBobbing) client.options.bobView().set(false);
                else if (noBobbingApplied) { client.options.bobView().set(savedBobView); noBobbingApplied = false; }
                if (zoom && !zoomApplied) { savedFov = client.options.fov().get(); zoomApplied = true; }
                if (zoom) client.options.fov().set(30);
                else if (zoomApplied) { client.options.fov().set(savedFov); zoomApplied = false; }
            }
            // Local-only cosmetic sparkle trail; no packets and no effect on other players.
            if (cosmetics && client.player != null && client.level != null && ++cosmeticTick % 3 == 0
                    && client.player.isAlive()) {
                double px = client.player.getX() + (client.player.getRandom().nextDouble() - 0.5) * 0.8;
                double py = client.player.getY() + 0.15 + client.player.getRandom().nextDouble() * 1.2;
                double pz = client.player.getZ() + (client.player.getRandom().nextDouble() - 0.5) * 0.8;
                client.level.addParticle(ParticleTypes.END_ROD, px, py, pz, 0.0, 0.015, 0.0);
            }
            // Sprint Assist is independent from KillAura and works during normal gameplay.
            if (client.player != null && client.level != null && sprintAssist
                    && client.screen == null && !client.player.isSpectator()
                    && client.options.keyUp.isDown()
                    && !client.player.isShiftKeyDown() && client.player.getFoodData().getFoodLevel() > 6) {
                client.player.setSprinting(true);
            }
            // HUD/ESP can inspect the entity under the crosshair independently of KillAura.
            if (client.player == null || client.level == null || client.player.isSpectator() || client.screen != null) {
                currentTarget = null; targetLostTicks = 0; clearTargetGlow(); return;
            }
            Player self = client.player;
            if (!auraEnabled || client.gameMode == null) {
                Player lookedAt = null;
                if (client.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit
                        && hit.getEntity() instanceof Player candidate && candidate != self
                        && candidate.isAlive() && self.distanceTo(candidate) <= 6.0f) lookedAt = candidate;
                currentTarget = lookedAt;
                targetLostTicks = lookedAt == null ? Math.min(targetLostTicks + 1, 20) : 0;
                Player glowTarget = targetEsp ? lookedAt : null;
                if (espTarget != null && espTarget != glowTarget) espTarget.setGlowingTag(false);
                espTarget = glowTarget;
                if (espTarget != null) espTarget.setGlowingTag(true);
                attackCooldown = 0;
                return;
            }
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
                if (swingAnimations) self.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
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
            // Profile controls a local turn-rate cap; it is not an anti-cheat bypass.
            float maxStep = rotationSpeed;
            float yawDelta = clamp(wrapDegrees(yaw - self.getYRot()), -maxStep, maxStep);
            float pitchDelta = clamp(pitch - self.getXRot(), -maxStep * 0.75f, maxStep * 0.75f);
            self.setYRot(self.getYRot() + yawDelta);
            self.setXRot(self.getXRot() + pitchDelta);
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float wrapDegrees(float value) {
        value %= 360.0f;
        if (value >= 180.0f) value -= 360.0f;
        if (value < -180.0f) value += 360.0f;
        return value;
    }

    public static HudStyle getHudStyle() { return hudStyle; }
    public static void cycleHudStyle() { hudStyle = HudStyle.values()[(hudStyle.ordinal() + 1) % HudStyle.values().length]; saveSettings(); }
    public static boolean isHudEnabled() { return hudEnabled; }
    public static boolean isAuraEnabled() { return auraEnabled; }
    public static void toggleAura() { auraEnabled = !auraEnabled; saveSettings(); }
    public static void toggleHud() { hudEnabled = !hudEnabled; saveSettings(); }
    public static double getAuraRange() { return auraRange; }
    public static void cycleAuraRange() { auraRange = auraRange >= 5.0 ? 2.5 : auraRange + 0.5; saveSettings(); }
    public static int getAttackDelay() { return attackDelay; }
    public static void cycleAttackDelay() { attackDelay = attackDelay >= 15 ? 5 : attackDelay + 1; saveSettings(); }
    public static RotationMode getRotationMode() { return rotationMode; }
    public static RotationProfile getRotationProfile() { return rotationProfile; }
    public static float getRotationSpeed() { return rotationSpeed; }
    public static void cycleRotationProfile() {
        rotationProfile = RotationProfile.values()[(rotationProfile.ordinal() + 1) % RotationProfile.values().length];
        applyRotationProfile();
        saveSettings();
    }
    public static void cycleRotationMode() {
        rotationMode = RotationMode.values()[(rotationMode.ordinal() + 1) % RotationMode.values().length];
        saveSettings();
    }
    public static boolean isTargetPlayers() { return targetPlayers; }
    public static boolean isSprintAssist() { return sprintAssist; }
    public static boolean isFullbright() { return fullbright; }
    public static boolean isNoBobbing() { return noBobbing; }
    public static boolean isZoom() { return zoom; }
    public static boolean isInventoryHud() { return inventoryHud; }
    public static boolean isArmorHud() { return armorHud; }
    public static boolean isArrayListHud() { return arrayListHud; }
    public static boolean isCustomCrosshair() { return customCrosshair; }
    public static boolean isWatermarkHud() { return watermarkHud; }
    public static void toggleFullbright() { fullbright = !fullbright; saveSettings(); }
    public static void toggleNoBobbing() { noBobbing = !noBobbing; saveSettings(); }
    public static void toggleZoom() { zoom = !zoom; saveSettings(); }
    public static void toggleInventoryHud() { inventoryHud = !inventoryHud; saveSettings(); }
    public static void toggleArmorHud() { armorHud = !armorHud; saveSettings(); }
    public static void toggleArrayListHud() { arrayListHud = !arrayListHud; saveSettings(); }
    public static void toggleCustomCrosshair() { customCrosshair = !customCrosshair; saveSettings(); }
    public static void toggleWatermarkHud() { watermarkHud = !watermarkHud; saveSettings(); }
    public static void toggleSprintAssist() { sprintAssist = !sprintAssist; saveSettings(); }
    public static void toggleTargetPlayers() { targetPlayers = !targetPlayers; saveSettings(); }
    public static boolean isHudFps() { return hudFps; }
    public static void toggleHudFps() { hudFps = !hudFps; saveSettings(); }
    public static boolean isHudCoords() { return hudCoords; }
    public static void toggleHudCoords() { hudCoords = !hudCoords; saveSettings(); }
    public static boolean isTargetHud() { return targetHud; }
    public static void toggleTargetHud() { targetHud = !targetHud; saveSettings(); }
    public static boolean isKeybindHud() { return keybindHud; }
    public static void toggleKeybindHud() { keybindHud = !keybindHud; saveSettings(); }
    public static boolean isCooldownHud() { return cooldownHud; }
    public static void toggleCooldownHud() { cooldownHud = !cooldownHud; saveSettings(); }
    public static boolean isSwingAnimations() { return swingAnimations; }
    public static void toggleSwingAnimations() { swingAnimations = !swingAnimations; saveSettings(); }
    public static boolean isCosmetics() { return cosmetics; }
    public static void toggleCosmetics() { cosmetics = !cosmetics; saveSettings(); }
    public static boolean isTargetEsp() { return targetEsp; }
    public static void toggleTargetEsp() {
        targetEsp = !targetEsp;
        if (!targetEsp) clearTargetGlow();
        saveSettings();
    }

    private static void loadSettings() {
        configPath = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("minov-client.properties");
        if (!Files.isRegularFile(configPath)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(configPath)) {
            p.load(in);
            auraEnabled = Boolean.parseBoolean(p.getProperty("aura.enabled", "false"));
            hudEnabled = Boolean.parseBoolean(p.getProperty("hud.enabled", "false"));
            auraRange = clamp(parseDouble(p, "aura.range", 3.2), 2.0, 6.0);
            attackDelay = (int) clamp(parseDouble(p, "aura.delay", 10), 1, 20);
            rotationMode = enumValue(RotationMode.class, p.getProperty("aura.rotation", "SNAP"), RotationMode.SNAP);
            rotationProfile = enumValue(RotationProfile.class, p.getProperty("aura.profile", "CUSTOM"), RotationProfile.CUSTOM);
            applyRotationProfile();
            rotationSpeed = (float) clamp(parseDouble(p, "aura.rotationSpeed", rotationSpeed), 1, 30);
            targetPlayers = Boolean.parseBoolean(p.getProperty("aura.players", "true"));
            sprintAssist = Boolean.parseBoolean(p.getProperty("movement.sprintAssist", "false"));
            fullbright = Boolean.parseBoolean(p.getProperty("world.fullbright", "false"));
            noBobbing = Boolean.parseBoolean(p.getProperty("camera.noBobbing", "false"));
            zoom = Boolean.parseBoolean(p.getProperty("camera.zoom", "false"));
            inventoryHud = Boolean.parseBoolean(p.getProperty("inventory.hud", "false"));
            armorHud = Boolean.parseBoolean(p.getProperty("inventory.armorHud", "false"));
            arrayListHud = Boolean.parseBoolean(p.getProperty("interface.arrayList", "false"));
            customCrosshair = Boolean.parseBoolean(p.getProperty("interface.customCrosshair", "false"));
            watermarkHud = Boolean.parseBoolean(p.getProperty("interface.watermark", "true"));
            hudFps = Boolean.parseBoolean(p.getProperty("hud.fps", "false"));
            hudCoords = Boolean.parseBoolean(p.getProperty("hud.coords", "false"));
            targetHud = Boolean.parseBoolean(p.getProperty("hud.target", "false"));
            keybindHud = Boolean.parseBoolean(p.getProperty("hud.keybinds", "false"));
            cooldownHud = Boolean.parseBoolean(p.getProperty("hud.cooldowns", "false"));
            targetEsp = Boolean.parseBoolean(p.getProperty("hud.targetEsp", "false"));
            swingAnimations = Boolean.parseBoolean(p.getProperty("animations.swing", "true"));
            cosmetics = Boolean.parseBoolean(p.getProperty("cosmetics.sparkleTrail", "false"));
            hudStyle = enumValue(HudStyle.class, p.getProperty("hud.style", "MINOV"), HudStyle.MINOV);
        } catch (IOException ex) {
            System.err.println("[MINOV] Could not load settings: " + ex.getMessage());
        }
    }

    private static void saveSettings() {
        if (configPath == null) {
            configPath = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("minov-client.properties");
        }
        Properties p = new Properties();
        p.setProperty("aura.enabled", Boolean.toString(auraEnabled));
        p.setProperty("aura.range", Double.toString(auraRange));
        p.setProperty("aura.delay", Integer.toString(attackDelay));
        p.setProperty("aura.rotation", rotationMode.name());
        p.setProperty("aura.profile", rotationProfile.name());
        p.setProperty("aura.rotationSpeed", Float.toString(rotationSpeed));
        p.setProperty("aura.players", Boolean.toString(targetPlayers));
        p.setProperty("movement.sprintAssist", Boolean.toString(sprintAssist));
        p.setProperty("world.fullbright", Boolean.toString(fullbright));
        p.setProperty("camera.noBobbing", Boolean.toString(noBobbing));
        p.setProperty("camera.zoom", Boolean.toString(zoom));
        p.setProperty("inventory.hud", Boolean.toString(inventoryHud));
        p.setProperty("inventory.armorHud", Boolean.toString(armorHud));
        p.setProperty("interface.arrayList", Boolean.toString(arrayListHud));
        p.setProperty("interface.customCrosshair", Boolean.toString(customCrosshair));
        p.setProperty("interface.watermark", Boolean.toString(watermarkHud));
        p.setProperty("hud.enabled", Boolean.toString(hudEnabled));
        p.setProperty("hud.style", hudStyle.name());
        p.setProperty("hud.fps", Boolean.toString(hudFps));
        p.setProperty("hud.coords", Boolean.toString(hudCoords));
        p.setProperty("hud.target", Boolean.toString(targetHud));
        p.setProperty("hud.keybinds", Boolean.toString(keybindHud));
        p.setProperty("hud.cooldowns", Boolean.toString(cooldownHud));
        p.setProperty("hud.targetEsp", Boolean.toString(targetEsp));
        p.setProperty("animations.swing", Boolean.toString(swingAnimations));
        p.setProperty("cosmetics.sparkleTrail", Boolean.toString(cosmetics));
        try {
            Files.createDirectories(configPath.getParent());
            try (var out = Files.newOutputStream(configPath)) { p.store(out, "MINOV CLIENT settings"); }
        } catch (IOException ex) {
            System.err.println("[MINOV] Could not save settings: " + ex.getMessage());
        }
    }

    private static double parseDouble(Properties p, String key, double fallback) {
        try { return Double.parseDouble(p.getProperty(key, Double.toString(fallback))); }
        catch (NumberFormatException ex) { return fallback; }
    }

    private static <E extends Enum<E>> E enumValue(Class<E> type, String value, E fallback) {
        try { return Enum.valueOf(type, value); }
        catch (IllegalArgumentException | NullPointerException ex) { return fallback; }
    }

    private static void clearTargetGlow() {
        if (espTarget != null) {
            espTarget.setGlowingTag(false);
            espTarget = null;
        }
    }
}
