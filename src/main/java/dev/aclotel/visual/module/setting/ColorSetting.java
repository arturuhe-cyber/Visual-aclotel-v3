package dev.aclotel.visual.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Цвет ARGB, в файле записывается строкой "#AARRGGBB". */
public final class ColorSetting extends Setting<Integer> {
    public ColorSetting(String id, String name, int defaultArgb) {
        super(id, name, defaultArgb);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(String.format("#%08X", get()));
    }

    @Override
    public void fromJson(JsonElement json) {
        if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isString()) {
            return;
        }
        String text = json.getAsString();
        if (text.matches("#[0-9a-fA-F]{8}")) {
            set((int) Long.parseLong(text.substring(1), 16));
        } else if (text.matches("#[0-9a-fA-F]{6}")) {
            set(0xFF000000 | Integer.parseInt(text.substring(1), 16));
        }
    }
}
