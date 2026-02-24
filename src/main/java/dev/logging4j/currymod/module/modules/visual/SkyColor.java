package dev.logging4j.currymod.module.modules.visual;

import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionColor;
import lombok.Getter;

import java.awt.*;

@Module.Info(name = "SkyColor", description = "Modify world look", category = Module.Category.VISUAL)
public class SkyColor extends Module {

    @Getter private final OptionColor skyColor = new OptionColor("SkyColor", Color.RED);

    public SkyColor() {
        addOptions(skyColor);
    }

    @Override
    protected void onEnable() {

    }

    @Override
    protected void onDisable() {

    }
}
