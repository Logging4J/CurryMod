package dev.logging4j.currymod.module.modules.fun;

import dev.logging4j.currymod.module.Module;

@Module.Info(name = "NaziClouds", description = "za clouds look like windmills", category = Module.Category.FUN)
public class NaziClouds extends Module {

    @Override
    protected void onEnable() {
        if (nullCheck()) return;
        mc.reloadResources();
    }

    @Override
    protected void onDisable() {
        if (nullCheck()) return;
        mc.reloadResources();
    }
}
