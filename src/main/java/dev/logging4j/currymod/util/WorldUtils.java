package dev.logging4j.currymod.util;

import lombok.experimental.UtilityClass;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

@UtilityClass
public class WorldUtils implements MinecraftInterface {

    public int getPing(PlayerEntity player) {
        if (mc.getNetworkHandler() == null) return 0;

        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    public boolean isInNether() {
        return mc.world != null && mc.world.getRegistryKey() == World.NETHER;
    }
}
