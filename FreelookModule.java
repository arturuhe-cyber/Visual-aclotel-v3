package dev.aclotel.visual.module.helper;

import dev.aclotel.visual.module.Category;
import dev.aclotel.visual.module.Module;
import dev.aclotel.visual.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

/**
 * Свободный обзор. Миксины второй части перенаправляют движение мыши в
 * rotate() и подставляют yaw()/pitch() в камеру, пока isLooking() == true.
 */
public final class FreelookModule extends Module {
    private final NumberSetting sensitivity =
            add(new NumberSetting("sensitivity", "Чувствительность", 1, 0.2, 3, 0.1));

    private boolean looking;
    private float yaw;
    private float pitch;
    private Perspective previousPerspective;

    public FreelookModule() {
        super("freelook", "Freelook", "Обзор камерой без поворота персонажа", Category.HELPER);
        useHoldBind(GLFW.GLFW_KEY_LEFT_ALT);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (isActive() && client.player != null && !looking) {
            looking = true;
            yaw = client.player.getYaw();
            pitch = client.player.getPitch();
            previousPerspective = client.options.getPerspective();
            client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!isActive() && looking) {
            stop(client);
        }
    }

    @Override
    protected void onDisable() {
        // onTick не вызывается у выключенных модулей, поэтому камеру возвращаем здесь.
        if (looking) {
            stop(MinecraftClient.getInstance());
        }
    }

    private void stop(MinecraftClient client) {
        looking = false;
        client.options.setPerspective(previousPerspective);
    }

    /** Дельты курсора в тех же единицах, что получает Entity#changeLookDirection. */
    public void rotate(double deltaX, double deltaY) {
        float scale = 0.15f * sensitivity.getFloat();
        yaw += (float) deltaX * scale;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) deltaY * scale));
    }

    public boolean isLooking() {
        return looking;
    }

    public float yaw() {
        return yaw;
    }

    public float pitch() {
        return pitch;
    }
}
