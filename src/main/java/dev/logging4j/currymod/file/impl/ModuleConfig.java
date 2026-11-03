package dev.logging4j.currymod.file.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.file.Config;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.Option;
import dev.logging4j.currymod.module.option.options.*;
import net.minecraft.client.util.InputUtil;

import java.awt.*;
import java.io.File;

public class ModuleConfig extends Config {

    private final File dir = new File(CurryMod.FOLDER, "module/save");

    @Override
    public void write() {
        for (Module module : CurryMod.getModuleManager().getModules()) {
            JsonObject json = new JsonObject();
            json.addProperty("enabled", module.isEnabled());
            json.addProperty("shown", module.isShown());

            JsonObject options = new JsonObject();
            for (Option<?> option : module.getOptions()) {
                options.add(option.getName(), serialize(option));
            }
            json.add("options", options);

            writeJson(file(module), json);
        }
    }

    @Override
    public void read() {
        for (Module module : CurryMod.getModuleManager().getModules()) {
            JsonObject json = readJson(file(module));
            if (json == null) continue;

            try {
                JsonObject options = json.getAsJsonObject("options");
                if (options != null) {
                    for (Option<?> option : module.getOptions()) {
                        JsonElement element = options.get(option.getName());
                        if (element != null) deserialize(option, element);
                    }
                }

                if (json.has("shown")) module.setShown(json.get("shown").getAsBoolean());
                if (json.has("enabled")) module.setEnabled(json.get("enabled").getAsBoolean());
            } catch (RuntimeException e) {
                CurryMod.LOGGER.error("Module config [{}] is malformed", module.getName(), e);
            }
        }
    }

    private File file(Module module) {
        return new File(dir, module.getName() + ".json");
    }

    private static JsonElement serialize(Option<?> option) {
        return switch (option) {
            case OptionKeybind keybind -> GSON.toJsonTree(keybind.getValue().getTranslationKey());
            case OptionColor color -> {
                Color c = color.getOwnValue();
                JsonArray rgba = new JsonArray();
                rgba.add(c.getRed());
                rgba.add(c.getGreen());
                rgba.add(c.getBlue());
                rgba.add(c.getAlpha());

                JsonObject json = new JsonObject();
                json.add("rgba", rgba);
                json.addProperty("sync", color.isSynced());
                yield json;
            }
            default -> GSON.toJsonTree(option.getValue());
        };
    }

    private static void deserialize(Option<?> option, JsonElement element) {
        switch (option) {
            case OptionBoolean bool -> bool.setValue(element.getAsBoolean());
            case OptionKeybind keybind -> keybind.setValue(InputUtil.fromTranslationKey(element.getAsString()));
            case OptionMode mode -> mode.setValue(element.getAsString());
            case OptionNumber<?> number -> number.setFromDouble(element.getAsDouble());
            case OptionColor color -> {
                JsonArray rgba = element.isJsonArray() ? element.getAsJsonArray() : element.getAsJsonObject().getAsJsonArray("rgba");
                color.setValue(new Color(rgba.get(0).getAsInt(), rgba.get(1).getAsInt(), rgba.get(2).getAsInt(), rgba.get(3).getAsInt()));

                if (element.isJsonObject() && element.getAsJsonObject().has("sync")) {
                    color.setSynced(element.getAsJsonObject().get("sync").getAsBoolean());
                }
            }
            default -> CurryMod.LOGGER.warn("No config reader for option type {}", option.getClass().getSimpleName());
        }
    }
}
