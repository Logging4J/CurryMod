package dev.logging4j.currymod.mixin;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.modules.client.Capes;
import dev.logging4j.currymod.module.modules.fun.Jew;
import dev.logging4j.currymod.util.ResourceBank;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {

    @Inject(
            method = "getSkin",
            at = @At("RETURN"),
            cancellable = true
    )
    private void getSkinTexturesRETURN(CallbackInfoReturnable<SkinTextures> cir) {
        SkinTextures textures = cir.getReturnValue();

        Capes capes = CurryMod.getModuleManager().getModule(Capes.class);
        Jew jew = CurryMod.getModuleManager().getModule(Jew.class);

        cir.setReturnValue(new SkinTextures(
                jew.isEnabled() ? new AssetInfo.TextureAssetInfo(ResourceBank.JEW_SKIN,ResourceBank.JEW_SKIN) : textures.body(),
                capes.isEnabled() ? new AssetInfo.TextureAssetInfo(capes.getCapeMap().get(capes.getMode().getValue()), capes.getCapeMap().get(capes.getMode().getValue())) : textures.cape(),
                textures.elytra(),
                textures.model(),
                textures.secure()
        ));
    }
}
