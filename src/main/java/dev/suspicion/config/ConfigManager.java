package dev.suspicion.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.suspicion.SuspicionMod;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.setting.BooleanSetting;
import dev.suspicion.setting.DoubleSetting;
import dev.suspicion.setting.Setting;
import dev.suspicion.setting.StringSetting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("suspicion.json");

    private ConfigManager() {
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("accent", Style.index());

        JsonObject modulesJson = new JsonObject();
        for (Module module : ModuleManager.INSTANCE.getModules()) {
            JsonObject moduleJson = new JsonObject();
            moduleJson.addProperty("enabled", module.isEnabled());
            moduleJson.addProperty("bind", module.getKeyBind());
            moduleJson.addProperty("hudX", module.getHudX());
            moduleJson.addProperty("hudY", module.getHudY());

            JsonObject settingsJson = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                Object value = setting.getValue();
                if (value instanceof Boolean bool) {
                    settingsJson.addProperty(setting.getName(), bool);
                } else if (value instanceof Double number) {
                    settingsJson.addProperty(setting.getName(), number);
                } else if (value instanceof String text) {
                    settingsJson.addProperty(setting.getName(), text);
                }
            }
            moduleJson.add("settings", settingsJson);
            modulesJson.add(module.getName(), moduleJson);
        }
        root.add("modules", modulesJson);

        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(root));
        } catch (IOException exception) {
            SuspicionMod.LOGGER.error("Nie udalo sie zapisac konfiguracji", exception);
        }
    }

    public static void load() {
        if (!Files.exists(PATH)) {
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(PATH)).getAsJsonObject();
            if (root.has("accent")) {
                Style.setIndex(root.get("accent").getAsInt());
            }
            if (!root.has("modules")) {
                return;
            }

            JsonObject modulesJson = root.getAsJsonObject("modules");
            for (Module module : ModuleManager.INSTANCE.getModules()) {
                if (!modulesJson.has(module.getName())) {
                    continue;
                }
                JsonObject moduleJson = modulesJson.getAsJsonObject(module.getName());

                if (moduleJson.has("bind")) {
                    module.setKeyBind(moduleJson.get("bind").getAsInt());
                }
                if (moduleJson.has("hudX") && moduleJson.has("hudY")) {
                    module.setHudPosition(moduleJson.get("hudX").getAsInt(), moduleJson.get("hudY").getAsInt());
                }
                if (moduleJson.has("settings")) {
                    JsonObject settingsJson = moduleJson.getAsJsonObject("settings");
                    for (Setting<?> setting : module.getSettings()) {
                        if (!settingsJson.has(setting.getName())) {
                            continue;
                        }
                        JsonElement element = settingsJson.get(setting.getName());
                        if (setting instanceof BooleanSetting bool) {
                            bool.setValue(element.getAsBoolean());
                        } else if (setting instanceof DoubleSetting number) {
                            number.setValue(element.getAsDouble());
                        } else if (setting instanceof StringSetting text) {
                            text.setValue(element.getAsString());
                        }
                    }
                }
                if (moduleJson.has("enabled")) {
                    module.setEnabled(moduleJson.get("enabled").getAsBoolean());
                }
            }
        } catch (Exception exception) {
            SuspicionMod.LOGGER.error("Nie udalo sie wczytac konfiguracji", exception);
        }
    }
}
