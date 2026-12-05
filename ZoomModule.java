package dev.aclotel.visual.module.helper;

import dev.aclotel.visual.module.Category;
import dev.aclotel.visual.module.Module;
import dev.aclotel.visual.module.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public final class ZoomModule extends Module {
    private final NumberSetting factor = add(new NumberSetting("factor", "Кратность", 4, 1.5, 10, 0.5));
    private final NumberSetting smoothness = add(new NumberSetting("smoothness", "Плавность", 12, 2, 30, 1));

    private float current = 1f;
    private long lastNanos = System.nanoTime();

    public ZoomModule() {
        super("zoom", "Zoom", "Приближение по удержанию клавиши", Category.HELPER);
        useHoldBind(GLFW.GLFW_KEY_C);
    }

    /**
     * Делитель FOV для этого кадра. Миксин GameRenderer вызывает метод раз за кадр
     * и делит FOV на результат. Сглаживание не зависит от FPS.
     */
    public float frameDivisor() {
        long now = System.nanoTime();
        float seconds = Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;
        float target = isActive() ? factor.getFloat() : 1f;
        current += (target - current) * (1f - (float) Math.exp(-smoothness.getFloat() * seconds));
        return current;
    }
}
