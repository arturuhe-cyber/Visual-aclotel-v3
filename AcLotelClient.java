package dev.aclotel.visual;

import dev.aclotel.visual.config.ConfigManager;
import dev.aclotel.visual.module.KeybindHandler;
import dev.aclotel.visual.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AcLotelClient implements ClientModInitializer {
    public static final String MOD_ID = "aclotel";
    public static final String NAME = "AcLoTeL Visual";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    private static ModuleManager modules;
    private static ConfigManager config;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        config = new ConfigManager(
                FabricLoader.getInstance().getConfigDir().resolve("aclotel_visual.json"), modules);
        config.load();
        // Подключаем автосохранение после загрузки, чтобы сама загрузка не помечала конфиг изменённым.
        modules.setChangeListener(config::markDirty);

        KeybindHandler keybinds = new KeybindHandler(modules);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            keybinds.tick(client);
            modules.tick(client);
            config.tick();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());

        LOGGER.info("{}: загружено модулей: {}", NAME, modules.all().size());
    }

    public static ModuleManager modules() {
        return modules;
    }

    public static ConfigManager config() {
        return config;
    }
}
