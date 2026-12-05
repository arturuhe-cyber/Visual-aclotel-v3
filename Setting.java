package dev.aclotel.visual.module.setting;

import com.google.gson.JsonElement;

import java.util.Objects;

public abstract class Setting<T> {
    private final String id;
    private final String name;
    private T value;
    private Runnable changeListener = () -> { };

    protected Setting(String id, String name, T defaultValue) {
        this.id = id;
        this.name = name;
        this.value = defaultValue;
    }

    public T get() {
        return value;
    }

    public void set(T newValue) {
        T sanitized = sanitize(newValue);
        if (!Objects.equals(value, sanitized)) {
            value = sanitized;
            changeListener.run();
        }
    }

    protected T sanitize(T newValue) {
        return newValue;
    }

    public void setChangeListener(Runnable listener) {
        changeListener = listener;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public abstract JsonElement toJson();

    /** Неподходящее значение в файле игнорируется, остаётся текущее. */
    public abstract void fromJson(JsonElement json);
}
