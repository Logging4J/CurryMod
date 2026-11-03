package dev.logging4j.currymod.file;

import dev.logging4j.currymod.file.impl.HudConfig;
import dev.logging4j.currymod.file.impl.ModuleConfig;
import dev.logging4j.currymod.file.impl.PrefixConfig;

import java.util.List;

public class ConfigManager {

    private final List<Config> configs = List.of(
            new PrefixConfig(),
            new ModuleConfig(),
            new HudConfig()
    );

    public void saveAll() {
        configs.forEach(Config::write);
    }

    public void readAll() {
        configs.forEach(Config::read);
    }
}
