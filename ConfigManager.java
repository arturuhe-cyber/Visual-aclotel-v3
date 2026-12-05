package dev.aclotel.visual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import dev.aclotel.visual.module.HudModule;
import dev.aclotel.visual.module.Module;
import dev.aclotel.visual.module.ModuleManager;
import dev.aclotel.visual.module.setting.Setting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("AcLoTeL Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    /** Сколько тиков без изменений ждать перед записью, чтобы не писать файл на каждый пиксель перетаскивания. */
    private static final int SAVE_DELAY_TICKS = 20;

    private final Path file;
    private final ModuleManager modules;
    private int ticksUntilSave = -1;

    public ConfigManager(Path file, ModuleManager modules) {
        this.file = file;
        this.modules = modules;
    }

    public void markDirty() {
        ticksUntilSave = SAVE_DELAY_TICKS;
    }

    public void tick() {
        if (ticksUntilSave > 0 && --ticksUntilSave == 0) {
            save();
        }
    }

    public void load() {
        String text;
        try {
            text = Files.readString(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            save();
            return;
        } catch (IOException e) {
            LOGGER.error("Не удалось прочитать {}", file, e);
            return;
        }

        JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(text);
            if (!parsed.isJsonObject()) {
                throw new JsonParseException("корень не является объектом");
            }
            root = parsed.getAsJsonObject();
        } catch (JsonParseException e) {
            backupBrokenFile(e);
            return;
        }

        readSettings(object(root, "theme"), modules.theme().settings());
        JsonObject saved = object(root, "modules");
        for (Module module : modules.all()) {
            readModule(object(saved, module.id()), module);
        }
    }

    private void readModule(JsonObject json, Module module) {
        readSettings(object(json, "settings"), module.settings());

        JsonPrimitive key = primitive(json, "key");
        if (key != null && key.isNumber()) {
            module.setKey(key.getAsInt());
        }
        if (module instanceof HudModule hud) {
            JsonPrimitive x = primitive(json, "x");
            JsonPrimitive y = primitive(json, "y");
            if (x != null && x.isNumber() && y != null && y.isNumber()) {
                hud.setRelativePosition(x.getAsFloat(), y.getAsFloat());
            }
        }
        // Включаем последним, когда настройки уже на месте.
        JsonPrimitive enabled = primitive(json, "enabled");
        if (enabled != null && enabled.isBoolean()) {
            module.setEnabled(enabled.getAsBoolean());
        }
    }

    private static void readSettings(JsonObject json, List<Setting<?>> settings) {
        for (Setting<?> setting : settings) {
            JsonElement value = json.get(setting.id());
            if (value != null) {
                setting.fromJson(value);
            }
        }
    }

    public void save() {
        ticksUntilSave = -1;

        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("theme", writeSettings(modules.theme().settings()));

        JsonObject saved = new JsonObject();
        for (Module module : modules.all()) {
            JsonObject json = new JsonObject();
            json.addProperty("enabled", module.isEnabled());
            json.addProperty("key", module.key());
            if (module instanceof HudModule hud) {
                json.addProperty("x", hud.relativeX());
                json.addProperty("y", hud.relativeY());
            }
            json.add("settings", writeSettings(module.settings()));
            saved.add(module.id(), json);
        }
        root.add("modules", saved);

        // Пишем во временный файл и подменяем, чтобы вылет не оставил обрезанный конфиг.
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            LOGGER.error("Не удалось сохранить {}", file, e);
        }
    }

    private void backupBrokenFile(Exception cause) {
        Path backup = file.resolveSibling(file.getFileName() + ".broken");
        LOGGER.error("Конфиг повреждён, копия сохранена в {}", backup, cause);
        try {
            Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.error("Не удалось сделать копию конфига", e);
        }
    }

    private static JsonObject writeSettings(List<Setting<?>> settings) {
        JsonObject json = new JsonObject();
        for (Setting<?> setting : settings) {
            json.add(setting.id(), setting.toJson());
        }
        return json;
    }

    private static JsonObject object(JsonObject parent, String name) {
        JsonElement child = parent.get(name);
        return child != null && child.isJsonObject() ? child.getAsJsonObject() : new JsonObject();
    }

    private static JsonPrimitive primitive(JsonObject parent, String name) {
        JsonElement child = parent.get(name);
        return child != null && child.isJsonPrimitive() ? child.getAsJsonPrimitive() : null;
    }
}
