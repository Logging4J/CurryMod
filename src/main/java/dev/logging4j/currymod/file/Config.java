package dev.logging4j.currymod.file;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.logging4j.currymod.CurryMod;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public abstract class Config {

    protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public abstract void write();

    public abstract void read();

    protected static JsonObject readJson(File file) {
        if (!file.isFile()) return null;

        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, JsonObject.class);
        } catch (Exception e) {
            CurryMod.LOGGER.error("Failed to read config {}", file, e);
            return null;
        }
    }

    protected static void writeJson(File file, JsonObject json) {
        try {
            Files.createDirectories(file.toPath().getParent());
            try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
                GSON.toJson(json, writer);
            }
        } catch (IOException e) {
            CurryMod.LOGGER.error("Failed to write config {}", file, e);
        }
    }
}
