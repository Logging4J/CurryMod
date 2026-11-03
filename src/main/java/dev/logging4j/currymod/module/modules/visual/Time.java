package dev.logging4j.currymod.module.modules.visual;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IPacketReceiveListener;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionNumber;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

@Module.Info(name = "Time", description = "Change Time", category = Module.Category.VISUAL)
public class Time extends Module implements IPacketReceiveListener {

    private final OptionNumber<Integer> time = new OptionNumber<>("Time", 12, 0, 24, 1,
            hours -> mc.world.setTime(hours * 1000L, hours * 1000L, false));

    public Time() {
        addOptions(time);
    }

    @Override
    protected void onEnable() {
        DietrichEvents2.global().subscribe(PacketReceiveEvent.ID, this);
        time.update();
    }

    @Override
    protected void onDisable() {
        DietrichEvents2.global().unsubscribe(PacketReceiveEvent.ID, this);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
            event.cancel();
        }
    }
}
