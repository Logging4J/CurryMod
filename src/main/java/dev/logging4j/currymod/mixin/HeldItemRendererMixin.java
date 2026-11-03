package dev.logging4j.currymod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.modules.visual.Animations;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Unique private boolean animate;
    @Unique private float swingProgress;

    @ModifyExpressionValue(
            method = "updateHeldItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;getHandEquippingProgress(F)F"
            )
    )
    private float updateHeldItemsMODIFY$getHandEquippingProgress(float original) {
        return CurryMod.getModuleManager().getModule(Animations.class).shouldRemoveHitDip() ? 1f : original;
    }

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void renderFirstPersonItemHEAD(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        this.animate = CurryMod.getModuleManager().getModule(Animations.class).shouldAnimate(player, hand, item);
        this.swingProgress = swingProgress;
    }

    @WrapOperation(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V"
            )
    )
    private void renderFirstPersonItemWRAP$applyEquipOffset(HeldItemRenderer instance, MatrixStack matrices, Arm arm, float equipProgress, Operation<Void> original) {
        if (animate) {
            CurryMod.getModuleManager().getModule(Animations.class).apply(matrices, arm, equipProgress, swingProgress);
        } else {
            original.call(instance, matrices, arm, equipProgress);
        }
    }

    @WrapOperation(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/item/HeldItemRenderer;swingArm(FLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V"
            )
    )
    private void renderFirstPersonItemWRAP$swingArm(HeldItemRenderer instance, float swingProgress, MatrixStack matrices, int side, Arm arm, Operation<Void> original) {
        if (!animate) original.call(instance, swingProgress, matrices, side, arm);
    }
}
