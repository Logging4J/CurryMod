package dev.logging4j.currymod.mixin;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.modules.visual.Freecam;
import dev.logging4j.currymod.module.modules.visual.NoRender;
import dev.logging4j.currymod.module.modules.visual.ViewClip;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow protected abstract void setPos(Vec3d pos);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(
            method = "update",
            at = @At("TAIL")
    )
    private void updateTAIL(World area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickProgress, CallbackInfo ci) {
        Freecam freecam = CurryMod.getModuleManager().getModule(Freecam.class);

        if (freecam.isActive()) {
            setPos(freecam.getCameraPosition(tickProgress));
            setRotation(freecam.getCameraYaw(tickProgress), freecam.getCameraPitch(tickProgress));
        }
    }

    @Inject(
            method = "isThirdPerson",
            at = @At("HEAD"),
            cancellable = true
    )
    private void isThirdPersonHEAD(CallbackInfoReturnable<Boolean> cir) {
        if (CurryMod.getModuleManager().getModule(Freecam.class).isActive()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "getSubmersionType",
            at = @At("HEAD"),
            cancellable = true
    )
    private void getSubmergedFluidStateHEAD(CallbackInfoReturnable<CameraSubmersionType> ci) {
        NoRender noRender = CurryMod.getModuleManager().getModule(NoRender.class);

        if (noRender.isEnabled() && noRender.getLiquid().getValue()) {
            ci.setReturnValue(CameraSubmersionType.NONE);
        }
    }

    @Inject(
            method = "clipToSpace",
            at = @At("HEAD"),
            cancellable = true
    )
    private void clipToSpaceHEAD(float f, CallbackInfoReturnable<Float> cir) {
        ViewClip viewClip = CurryMod.getModuleManager().getModule(ViewClip.class);

        if (viewClip.isEnabled()) {
            cir.setReturnValue((float) viewClip.getDistance().getValue());
        }
    }
}
