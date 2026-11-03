package dev.logging4j.currymod.module.modules.movement;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.listener.IPacketReceiveListener;
import dev.logging4j.currymod.mixin.accessor.EntityVelocityUpdateS2CPacketAccessor;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.module.option.options.OptionNumber;
import lombok.Getter;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;

@Getter
@Module.Info(name = "Velocity", description = "Change knockback", category = Module.Category.MOVEMENT)
public class Velocity extends Module implements IPacketReceiveListener {

    private final OptionNumber<Double> horizontal = new OptionNumber<>("Horizontal", 0.0D, 0.0D, 1.0D, 0.01D);
    private final OptionNumber<Double> vertical = new OptionNumber<>("Vertical", 0.0D, 0.0D, 1.0D, 0.01D);
    private final OptionBoolean explosions = new OptionBoolean("Explosions", true);
    private final OptionBoolean entityHit = new OptionBoolean("EntityHit", true);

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
        if (nullCheck() || !entityHit.getValue()) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet && packet.getEntityId() == mc.player.getId()) {
            Vec3d velocity = packet.getVelocity();
            ((EntityVelocityUpdateS2CPacketAccessor) packet).setVelocity(scale(velocity));
        }
    }

    public Vec3d scale(Vec3d velocity) {
        return new Vec3d(
                velocity.x * horizontal.getValue(),
                velocity.y * vertical.getValue(),
                velocity.z * horizontal.getValue()
        );
    }
}
