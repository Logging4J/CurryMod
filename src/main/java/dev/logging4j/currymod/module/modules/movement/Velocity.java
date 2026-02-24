package dev.logging4j.currymod.module.modules.movement;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IPacketReceiveListener;
import dev.logging4j.currymod.mixin.accessor.EntityVelocityUpdateS2CPacketAccessor;
import dev.logging4j.currymod.mixin.accessor.ExplosionS2CPacketAccessor;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.module.option.options.OptionNumber;
import lombok.Getter;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;

@Getter
@Module.Info(name = "Velocity", description = "change knockback", category = Module.Category.MOVEMENT)
public class Velocity extends Module implements IPacketReceiveListener {

    private final OptionNumber<Double> horizontal = new OptionNumber<>("Horizontal", 0.0D, 0.0D, 1.0D, 0.01D);
    private final OptionNumber<Double> vertical = new OptionNumber<>("Vertical", 0.0D, 0.0D, 1.0D, 0.01D);
    private final OptionBoolean explosions = new OptionBoolean("Explosions", true);
    private final OptionBoolean entityHit = new OptionBoolean("EntitHit", true);


    private final OptionBoolean noPushEntities = new OptionBoolean("NoPushEntities", true);
    private final OptionBoolean noPushBlocks = new OptionBoolean("NoPushBlocks", true);
    //TODO
    private final OptionBoolean noPushLiquids = new OptionBoolean("NoPushLiquids", true);


    public Velocity() {
        addOptions(horizontal, vertical, explosions, entityHit, noPushEntities, noPushBlocks, noPushLiquids);
    }

    @Override
    protected void onEnable() {
        DietrichEvents2.global().subscribe(PacketReceiveEvent.ID, this);
    }

    @Override
    protected void onDisable() {
        DietrichEvents2.global().unsubscribe(PacketReceiveEvent.ID, this);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet && entityHit.getValue()) {
            if (packet.getEntityId() == mc.player.getId()) {

                double veloX = packet.getVelocity().x * 8000.0D * horizontal.getValue();
                double veloY = packet.getVelocity().y * 8000.0D * vertical.getValue();
                double veloZ = packet.getVelocity().z * 8000.0D * horizontal.getValue();

                ((EntityVelocityUpdateS2CPacketAccessor) packet).setVelocity(new Vec3d(veloX, veloY, veloZ));
            }
        }
    }
}
