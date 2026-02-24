package dev.logging4j.currymod.module.modules.client;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.Module;

@Module.Info(name = "DiscordRPC", description = "DiscordRPC", category = Module.Category.CLIENT)
public class DiscordRPC extends Module {
    @Override
    protected void onEnable() {
        CurryMod.getRpcManager().startRpc();
    }

    @Override
    protected void onDisable() {
        CurryMod.getRpcManager().stopRpc();
    }
}
