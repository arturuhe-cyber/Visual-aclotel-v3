package dev.aclotel.visual.module;

import dev.aclotel.visual.module.helper.AutoSprintModule;
import dev.aclotel.visual.module.helper.FreelookModule;
import dev.aclotel.visual.module.helper.ZoomModule;
import dev.aclotel.visual.module.setting.BooleanSetting;
import dev.aclotel.visual.module.setting.ColorSetting;
import dev.aclotel.visual.module.setting.ModeSetting;
import dev.aclotel.visual.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final Theme theme = new Theme();

    public ModuleManager() {
        registerInterface();
        registerVisuals();
        registerWorld();
        registerHelper();
    }

    private void registerInterface() {
        register(new HudModule("watermark", "Watermark", "Название клиента, ник и FPS", 0.01f, 0.01f, 170, 20)
                .with(bool("show_name", "Показывать ник", true))
                .with(bool("show_fps", "Показывать FPS", true)));
        register(new HudModule("target_hud", "TargetHud", "Карточка текущей цели", 0.65f, 0.60f, 140, 46)
                .with(number("hold_time", "Держать после потери цели, с", 2, 0, 10, 0.5)));
        register(new HudModule("spotify_hud", "SpotifyHud", "Текущий трек из Spotify (Windows)", 0.99f, 0.01f, 150, 30));
        register(new HudModule("live_lyrics", "LiveLyrics", "Синхронный текст песни с lrclib.net", 0.50f, 0.75f, 220, 36)
                .with(number("offset", "Сдвиг текста, с", 0, -10, 10, 0.25)));
        register(new HudModule("cooldowns", "Cooldowns", "Кулдауны предметов", 0.01f, 0.35f, 100, 40));
        register(new HudModule("binds", "Binds", "Активные модули с биндами", 0.01f, 0.55f, 100, 40));
        register(new HudModule("potions", "Potions", "Эффекты зелий и таймеры", 0.99f, 0.55f, 120, 40));
        register(new HudModule("armor_hud", "ArmorHud", "Броня и её прочность", 0.50f, 0.86f, 76, 22)
                .with(mode("durability", "Прочность", "Проценты", "Единицы", "Полоска")));
        register(new HudModule("keystrokes", "Keystrokes", "WASD и кнопки мыши", 0.01f, 0.85f, 64, 64));
        register(new HudModule("array_list", "ArrayList", "Список включённых функций", 0.99f, 0.20f, 90, 80)
                .with(bool("sort", "Сортировать по длине", true)));
        register(module("crosshair", "Crosshair", "Динамический прицел", Category.INTERFACE)
                .with(number("size", "Длина линий", 4, 1, 12, 1))
                .with(number("gap", "Зазор", 2, 0, 10, 1))
                .with(bool("dynamic", "Расширять при движении и атаке", true))
                .with(color("color", "Цвет", 0xFFFFFFFF)));
    }

    private void registerVisuals() {
        register(module("target_esp", "TargetEsp", "Неоновые кольца вокруг цели", Category.VISUALS)
                .with(mode("style", "Стиль", "Кольца", "Маркеры"))
                .with(number("speed", "Скорость", 1, 0.2, 3, 0.1)));
        register(module("jump_circle", "JumpCircle", "Круги под ногами при прыжке", Category.VISUALS)
                .with(number("radius", "Радиус", 1.5, 0.5, 4, 0.1))
                .with(number("duration", "Длительность, с", 0.8, 0.2, 3, 0.1)));
        register(module("trails", "Trails", "Шлейф за игроком", Category.VISUALS)
                .with(number("length", "Длина, с", 1, 0.2, 4, 0.1)));
        register(module("hit_particles", "HitParticles", "Частицы при ударе", Category.VISUALS)
                .with(number("amount", "Количество", 20, 5, 60, 1)));
        register(module("arrows", "Arrows", "Стрелки на ближайших игроков", Category.VISUALS)
                .with(number("distance", "Дальность, блоки", 64, 8, 128, 8))
                .with(number("radius", "Радиус круга", 40, 20, 120, 5)));
        register(module("name_tags", "NameTags", "Неймтеги с HP и бронёй", Category.VISUALS)
                .with(bool("armor", "Показывать броню", true))
                .with(number("scale", "Масштаб", 1, 0.5, 2, 0.1)));
        register(module("china_hat", "ChinaHat", "Шляпа над головой (3-е лицо)", Category.VISUALS)
                .with(number("radius", "Радиус", 0.6, 0.3, 1.2, 0.05)));
        register(module("custom_hitbox", "CustomHitBox", "Неоновые рамки сущностей", Category.VISUALS)
                .with(bool("players_only", "Только игроки", false)));
        register(module("prediction", "Prediction", "Траектория пёрла, стрелы, снежка", Category.VISUALS));
        register(module("view_model", "ViewModel", "Положение и размер рук", Category.VISUALS)
                .with(number("x", "Смещение X", 0, -1, 1, 0.05))
                .with(number("y", "Смещение Y", 0, -1, 1, 0.05))
                .with(number("z", "Смещение Z", 0, -1, 1, 0.05))
                .with(number("scale", "Масштаб", 1, 0.3, 1.8, 0.05)));
        register(module("swing_animation", "SwingAnimation", "Своя анимация взмаха мечом", Category.VISUALS)
                .with(mode("style", "Стиль", "Плавный", "Рубящий", "Толчок"))
                .with(number("strength", "Сила", 1, 0.2, 2, 0.1)));
        register(module("aspect_ratio", "AspectRatio", "Соотношение сторон", Category.VISUALS)
                .with(number("ratio", "Ширина / высота", 1.3333, 1.0, 2.5, 0.01)));
        register(module("item_physics", "ItemPhysics", "Предметы лежат плашмя", Category.VISUALS));
    }

    private void registerWorld() {
        register(module("time_changer", "TimeChanger", "Визуальное время суток", Category.WORLD)
                .with(mode("time", "Время", "Ночь", "Закат", "День")));
        register(module("custom_fog", "CustomFog", "Цвет и дальность тумана", Category.WORLD)
                .with(color("color", "Цвет", 0xFF3B66FF))
                .with(number("start", "Начало, блоки", 8, 0, 128, 4))
                .with(number("end", "Конец, блоки", 96, 16, 512, 8)));
        register(module("fullbright", "Fullbright", "Максимальная яркость", Category.WORLD));
        register(module("no_render", "NoRender", "Убирает мешающие эффекты", Category.WORLD)
                .with(bool("fire", "Огонь на экране", true))
                .with(bool("hurt_cam", "Тряска от урона", true))
                .with(bool("totem", "Анимация тотема", true))
                .with(bool("nausea", "Тошнота", true))
                .with(bool("blindness", "Слепота", true))
                .with(bool("darkness", "Темнота", true)));
    }

    private void registerHelper() {
        register(new AutoSprintModule());
        register(new ZoomModule());
        register(new FreelookModule());
        register(module("alt_manager", "AltManager", "Смена ника и список аккаунтов", Category.HELPER));
    }

    private void register(Module module) {
        if (modules.put(module.id(), module) != null) {
            throw new IllegalStateException("Повторный id модуля: " + module.id());
        }
    }

    private static Module module(String id, String name, String description, Category category) {
        return new Module(id, name, description, category);
    }

    private static BooleanSetting bool(String id, String name, boolean value) {
        return new BooleanSetting(id, name, value);
    }

    private static NumberSetting number(String id, String name, double value, double min, double max, double step) {
        return new NumberSetting(id, name, value, min, max, step);
    }

    private static ModeSetting mode(String id, String name, String... modes) {
        return new ModeSetting(id, name, modes);
    }

    private static ColorSetting color(String id, String name, int argb) {
        return new ColorSetting(id, name, argb);
    }

    public Collection<Module> all() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public List<Module> byCategory(Category category) {
        return modules.values().stream().filter(m -> m.category() == category).toList();
    }

    public List<HudModule> hudModules() {
        return modules.values().stream()
                .filter(HudModule.class::isInstance)
                .map(HudModule.class::cast)
                .toList();
    }

    public Module get(String id) {
        Module module = modules.get(id);
        if (module == null) {
            throw new IllegalArgumentException("Неизвестный модуль: " + id);
        }
        return module;
    }

    /** Удобная проверка для рендереров и миксинов. */
    public boolean isActive(String id) {
        return get(id).isActive();
    }

    public Theme theme() {
        return theme;
    }

    public void setChangeListener(Runnable listener) {
        modules.values().forEach(m -> m.setChangeListener(listener));
        theme.settings().forEach(s -> s.setChangeListener(listener));
    }

    public void tick(MinecraftClient client) {
        for (Module module : modules.values()) {
            if (module.isEnabled()) {
                module.onTick(client);
            }
        }
    }
}
