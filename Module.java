package dev.aclotel.visual.module;

import dev.aclotel.visual.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Module {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();

    private boolean enabled;
    private int key = Keys.NONE;
    private boolean holdBind;
    private boolean held;
    private Runnable changeListener = () -> { };

    public Module(String id, String name, String description, Category category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
    }

    /** Добавляет настройку и возвращает сам модуль, чтобы объявлять модули цепочкой. */
    public Module with(Setting<?> setting) {
        add(setting);
        return this;
    }

    protected <S extends Setting<?>> S add(S setting) {
        setting.setChangeListener(this::changed);
        settings.add(setting);
        return setting;
    }

    /** Бинд работает удержанием (Zoom, Freelook), а не переключает модуль. */
    protected void useHoldBind(int defaultKey) {
        holdBind = true;
        key = defaultKey;
    }

    @SuppressWarnings("unchecked")
    public <S extends Setting<?>> S setting(String settingId) {
        for (Setting<?> setting : settings) {
            if (setting.id().equals(settingId)) {
                return (S) setting;
            }
        }
        throw new IllegalArgumentException("Нет настройки " + settingId + " у модуля " + id);
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (enabled == value) {
            return;
        }
        enabled = value;
        if (value) {
            onEnable();
        } else {
            held = false;
            onDisable();
        }
        changed();
    }

    public void setKey(int value) {
        if (key == value) {
            return;
        }
        key = value;
        held = false;
        changed();
    }

    void setHeld(boolean value) {
        held = value;
    }

    /** true, пока модуль включён и удерживается его клавиша. */
    public boolean isActive() {
        return enabled && (!holdBind || held);
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onTick(MinecraftClient client) {
    }

    protected void changed() {
        changeListener.run();
    }

    void setChangeListener(Runnable listener) {
        changeListener = listener;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public Category category() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int key() {
        return key;
    }

    public boolean isHoldBind() {
        return holdBind;
    }

    public List<Setting<?>> settings() {
        return Collections.unmodifiableList(settings);
    }
}
