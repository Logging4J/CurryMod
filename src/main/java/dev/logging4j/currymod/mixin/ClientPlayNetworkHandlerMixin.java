package dev.logging4j.currymod.mixin;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.listener.IGameJoinListener;
import dev.logging4j.currymod.listener.IMessageSendListener;
import dev.logging4j.currymod.mixin.accessor.ExplosionS2CPacketAccessor;
import dev.logging4j.currymod.module.modules.movement.Velocity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @Shadow
    public abstract void sendChatMessage(String content);

    @Unique
    private boolean ignoreChatMessage;

    @Inject(
            method = "sendChatMessage",
            at = @At("HEAD"),
            cancellable = true
    )
    public void sendChatMessageHEAD(String content, CallbackInfo ci) {
        if (ignoreChatMessage) return;

        IMessageSendListener.MessageSendEvent event = new IMessageSendListener.MessageSendEvent(content);
        DietrichEvents2.global().call(IMessageSendListener.MessageSendEvent.ID, event);

        if (event.isCancelled()) {
            ci.cancel();
        } else if(!event.getMessage().equals(content)) {
            ignoreChatMessage = true;
            sendChatMessage(event.getMessage());
            ignoreChatMessage = false;
            ci.cancel();
        }
    }

    @Inject(
            method = "onGameJoin",
            at = @At("TAIL")
    )
    public void onGameJoin(GameJoinS2CPacket packet, CallbackInfo ci) {
        DietrichEvents2.global().call(IGameJoinListener.GameJoinEvent.ID, new IGameJoinListener.GameJoinEvent());
    }

    @Inject(
            method = "onExplosion",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/network/PacketApplyBatcher;)V"
            )
    )
    private void onExplosionVelocity(ExplosionS2CPacket packet, CallbackInfo ci) {
        Velocity velocity = CurryMod.getModuleManager().getModule(Velocity.class);

        if (velocity.isEnabled() && velocity.getExplosions().getValue()) {
            ExplosionS2CPacketAccessor explosionPacket = (ExplosionS2CPacketAccessor) (Object) packet;

            Vec3d knockback = packet.playerKnockback().orElse(Vec3d.ZERO);

            Vec3d scaled = new Vec3d(
                    knockback.x * velocity.getHorizontal().getValue(),
                    knockback.y * velocity.getVertical().getValue(),
                    knockback.z * velocity.getHorizontal().getValue()
            );


            explosionPacket.setPlayerKnockback(Optional.of(scaled));
        }
    }
}
