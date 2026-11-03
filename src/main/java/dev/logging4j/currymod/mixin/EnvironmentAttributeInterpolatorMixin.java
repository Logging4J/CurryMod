package dev.logging4j.currymod.mixin;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.modules.visual.SkyColor;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeInterpolator;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;

@Mixin(EnvironmentAttributeInterpolator.class)
public class EnvironmentAttributeInterpolatorMixin {

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void getHEAD(EnvironmentAttribute<?> attribute, float tickDelta, CallbackInfoReturnable<Object> cir) {
        if (attribute != EnvironmentAttributes.SKY_COLOR_VISUAL) return;

        SkyColor skyColor = CurryMod.getModuleManager().getModule(SkyColor.class);
        if (skyColor.isEnabled()) {
            Color color = skyColor.getSkyColor().getValue();
            cir.setReturnValue(ColorHelper.getArgb(color.getRed(), color.getGreen(), color.getBlue()));
        }
    }
}
