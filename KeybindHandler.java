package dev.aclotel.visual.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/** Опрашивает бинды модулей раз в тик и реагирует на момент нажатия. */
public final class KeybindHandler {
    private final ModuleManager modules;
    private final Map<Module, Boolean> wasDown = new HashMap<>();

    public KeybindHandler(ModuleManager modules) {
        this.modules = modules;
    }

    public void tick(MinecraftClient client) {
        boolean inGame = client.currentScreen == null && client.player != null;
        for (Module module : modules.all()) {
            boolean down = isDown(client, module.key());
            boolean previous = Boolean.TRUE.equals(wasDown.put(module, down));

            if (module.isHoldBind()) {
                module.setHeld(inGame && module.isEnabled() && down);
            } else if (inGame && down && !previous) {
                // Состояние обновляется и при открытом экране, поэтому
                // клавиша, назначенная в меню, не сработает сразу после его закрытия.
                module.toggle();
            }
        }
    }

    private static boolean isDown(MinecraftClient client, int code) {
        if (code == Keys.NONE) {
            return false;
        }
        if (Keys.isMouse(code)) {
            return GLFW.glfwGetMouseButton(client.getWindow().getHandle(), Keys.mouseButton(code)) == GLFW.GLFW_PRESS;
        }
        return InputUtil.isKeyPressed(client.getWindow(), code);
    }
}
