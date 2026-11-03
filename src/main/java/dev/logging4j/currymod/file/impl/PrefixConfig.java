package dev.logging4j.currymod.file.impl;

import com.google.gson.JsonObject;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.file.Config;

import java.io.File;

public class PrefixConfig extends Config {

    private final File file = new File(CurryMod.FOLDER, "prefix.json");

    @Override
    public void write() {
        JsonObject json = new JsonObject();
        json.addProperty("prefix", CurryMod.getCommandManager().getPrefix());
        writeJson(file, json);
    }

    @Override
    public void read() {
        JsonObject json = readJson(file);
        if (json != null && json.has("prefix")) {
            CurryMod.getCommandManager().setPrefix(json.get("prefix").getAsString());
        }
    }
}
