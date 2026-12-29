package pl.dino;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class DinoClient implements ClientModInitializer {
    private KeyBinding menu, zoom;
    private Integer oldFov;
    private boolean night;

    @Override
    public void onInitializeClient() {
        Config.load();
        menu = key("key.dinoclient.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoom = key("key.dinoclient.zoom", GLFW.GLFW_KEY_C);
        HudElementRegistry.addLast(Identifier.of("dinoclient", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            Hud.countClicks(mc);
            if (!(mc.currentScreen instanceof EditScreen)) Hud.render(ctx, mc, false);
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, KeyBinding.Category.MISC));
    }

    private void tick(MinecraftClient mc) {
        if (mc.player == null) { night = false; return; }
        while (menu.wasPressed()) mc.setScreen(new EditScreen());

        boolean zooming = Mod.ZOOM.on && zoom.isPressed();
        if (zooming && oldFov == null) {
            oldFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
        } else if (!zooming && oldFov != null) {
            mc.options.getFov().setValue(oldFov);
            oldFov = null;
        }

        if (Mod.NIGHT.on) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            night = true;
        } else if (night) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            night = false;
        }

        if (Mod.SPRINT.on && mc.options.forwardKey.isPressed()) mc.options.sprintKey.setPressed(true);
    }
}
