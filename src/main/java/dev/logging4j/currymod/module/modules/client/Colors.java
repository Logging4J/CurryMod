package dev.logging4j.currymod.module.modules.client;

import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionColor;
import lombok.Getter;

import java.awt.*;

@Module.Info(name = "Colors", description = "Client Colors", category = Module.Category.CLIENT)
public class Colors extends Module {

    @Getter private final OptionColor clientColor = new OptionColor("ClientColor", Color.GREEN, false);

    public Colors() {
        addOptions(clientColor);
    }
}
