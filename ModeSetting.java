package dev.aclotel.visual.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    /** Первый вариант является значением по умолчанию. */
    public ModeSetting(String id, String name, String... modes) {
        super(id, name, modes[0]);
        this.modes = List.of(modes);
    }

    @Override
    protected String sanitize(String newValue) {
        return newValue != null && modes.contains(newValue) ? newValue : get();
    }

    public void cycle() {
        set(modes.get((modes.indexOf(get()) + 1) % modes.size()));
    }

    public boolean is(String mode) {
        return get().equals(mode);
    }

    public List<String> modes() {
        return modes;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
            set(json.getAsString());
        }
    }
}
