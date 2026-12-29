package pl.dino;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public class Hud {
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;

    static void countClicks(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown && mc.currentScreen == null) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
    }

    static void render(DrawContext c, MinecraftClient mc, boolean editing) {
        if (mc.player == null || (!editing && mc.options.hudHidden)) return;
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on) continue;
            switch (m) {
                case FPS -> text(c, mc, m, "FPS: " + mc.getCurrentFps());
                case CPS -> text(c, mc, m, "CPS: " + clicks.size());
                case PING -> {
                    PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    text(c, mc, m, "Ping: " + (e == null ? 0 : e.getLatency()) + " ms");
                }
                case COORDS -> text(c, mc, m, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
                case DIRECTION -> text(c, mc, m, "Kierunek: " + mc.player.getHorizontalFacing().asString());
                case ARMOR -> armor(c, mc, m, editing);
                case EFFECTS -> effects(c, mc, m, editing);
                case KEYS -> keys(c, mc, m);
                default -> {}
            }
        }
    }

    private static void text(DrawContext c, MinecraftClient mc, Mod m, String s) {
        m.w = mc.textRenderer.getWidth(s);
        m.h = 10;
        c.drawTextWithShadow(mc.textRenderer, s, m.x, m.y, 0xFFFFFFFF);
    }

    private static void armor(DrawContext c, MinecraftClient mc, Mod m, boolean editing) {
        int y = m.y;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
            ItemStack s = mc.player.getEquippedStack(slot);
            if (s.isEmpty()) continue;
            c.drawItem(s, m.x, y);
            if (s.isDamageable()) c.drawTextWithShadow(mc.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), m.x + 20, y + 4, 0xFFFFFFFF);
            y += 16;
        }
        m.w = 45;
        m.h = Math.max(16, y - m.y);
        if (editing && y == m.y) c.drawTextWithShadow(mc.textRenderer, "Zbroja", m.x, m.y, 0xFFAAAAAA);
    }

    private static void effects(DrawContext c, MinecraftClient mc, Mod m, boolean editing) {
        int y = m.y;
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            String s = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                    + (e.isInfinite() ? "" : " (" + e.getDuration() / 20 + "s)");
            c.drawTextWithShadow(mc.textRenderer, s, m.x, y, 0xFF55FF55);
            y += 10;
        }
        m.w = 90;
        m.h = Math.max(10, y - m.y);
        if (editing && y == m.y) c.drawTextWithShadow(mc.textRenderer, "Efekty", m.x, m.y, 0xFFAAAAAA);
    }

    private static void keys(DrawContext c, MinecraftClient mc, Mod m) {
        m.w = 62;
        m.h = 41;
        key(c, mc, mc.options.forwardKey, "W", m.x + 21, m.y, 20);
        key(c, mc, mc.options.leftKey, "A", m.x, m.y + 21, 20);
        key(c, mc, mc.options.backKey, "S", m.x + 21, m.y + 21, 20);
        key(c, mc, mc.options.rightKey, "D", m.x + 42, m.y + 21, 20);
    }

    private static void key(DrawContext c, MinecraftClient mc, KeyBinding k, String s, int x, int y, int size) {
        c.fill(x, y, x + size, y + size, k.isPressed() ? 0xC0FFFFFF : 0x80000000);
        c.drawTextWithShadow(mc.textRenderer, s, x + 7, y + 6, k.isPressed() ? 0xFF000000 : 0xFFFFFFFF);
    }
}
