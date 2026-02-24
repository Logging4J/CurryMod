package dev.logging4j.currymod.mixin;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.modules.visual.SkyColor;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.awt.*;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    @ModifyArgs(
            method = "addClientSideAttributes",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/ColorHelper;getArgb(III)I"
            )
    )
    public void addClientSideAttributesINVOKE$getArgb(Args args) {
        SkyColor skyColor = CurryMod.getModuleManager().getModule(SkyColor.class);
        if (skyColor.isEnabled()) {
            args.set(0, skyColor.getSkyColor().getValue().getRed());
            args.set(1, skyColor.getSkyColor().getValue().getGreen());
            args.set(2, skyColor.getSkyColor().getValue().getBlue());
        }
    }

}
