package dev.logging4j.currymod.mixin;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.modules.visual.Freecam;
import dev.logging4j.currymod.module.modules.visual.NoRender;
import dev.logging4j.currymod.util.MinecraftInterface;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin implements MinecraftInterface {

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void tiltViewWhenHurtHEAD(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        NoRender noRender = CurryMod.getModuleManager().getModule(NoRender.class);
        if (noRender.isEnabled() && noRender.getHurtCam().getValue()) {
            ci.cancel();
        }
    }

    @Inject(method = "updateCrosshairTarget", at = @At("HEAD"), cancellable = true)
    private void updateCrosshairTargetHEAD(float tickProgress, CallbackInfo ci) {
        Freecam freecam = CurryMod.getModuleManager().getModule(Freecam.class);
        if (!freecam.isActive() || mc.world == null || mc.player == null) return;

        Vec3d start = freecam.getCameraPosition(tickProgress);
        Vec3d direction = Vec3d.fromPolar(freecam.getCameraPitch(tickProgress), freecam.getCameraYaw(tickProgress));
        Vec3d end = start.add(direction.multiply(256.0));

        mc.crosshairTarget = mc.world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
        mc.targetedEntity = null;
        ci.cancel();
    }
}
