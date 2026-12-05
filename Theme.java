package dev.aclotel.visual.module;

import dev.aclotel.visual.module.setting.ColorSetting;
import dev.aclotel.visual.module.setting.NumberSetting;
import dev.aclotel.visual.module.setting.Setting;

import java.util.List;

/** Общие цвета меню и HUD. */
public final class Theme {
    public final ColorSetting accent = new ColorSetting("accent", "Цвет темы", 0xFF3B66FF);
    public final NumberSetting glassAlpha =
            new NumberSetting("glass_alpha", "Прозрачность стекла", 0x85, 0x75, 0x95, 1);

    public List<Setting<?>> settings() {
        return List.of(accent, glassAlpha);
    }

    /** ARGB тёмного стекла с настроенной альфой. */
    public int glassColor() {
        return (glassAlpha.get().intValue() << 24) | 0x0E1018;
    }

    /** Акцент с заданной альфой (0..255), для свечения и обводки. */
    public int accent(int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (accent.get() & 0x00FFFFFF);
    }
}
