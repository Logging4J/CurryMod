package dev.logging4j.currymod.mixin;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.GitInfo;
import dev.logging4j.currymod.screen.title.HomieText;
import dev.logging4j.currymod.util.MinecraftInterface;
import dev.logging4j.currymod.util.ResourceBank;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen implements MinecraftInterface {

    @Unique private static final int AVERI_WIDTH = 1142 / 3;
    @Unique private static final int AVERI_HEIGHT = 1081 / 3;

    @Shadow @Nullable private SplashTextRenderer splashText = new SplashTextRenderer(Text.of(Formatting.LIGHT_PURPLE + "CurryMod"));
    @Unique private final List<HomieText> homieTexts = new ArrayList<>();

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void initTAIL(CallbackInfo ci) {
        String[] homies = {
                "Logging4J", "_WMS", "CatGirlLana", "Audsis", "Tuco", "TudouCat", "Slimmask", "Fuzse",
                "NewHag", "SpikeStinger", "DevOfDeath", "Baitpl", "dogbat", "3958", "Anthhurs", "BossStack",
                "Troppy", "Caden88", "zopwo"
        };

        homieTexts.clear();
        for (String homie : homies) {
            homieTexts.add(new HomieText(homie, width, height));
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void renderTAIL(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int line = mc.textRenderer.fontHeight;
        drawInfoLine(context, GitInfo.MAVEN_NAME, "v" + GitInfo.VERSION + "+" + CurryMod.SHORT_SHA, 1);
        drawInfoLine(context, "Build Date", GitInfo.BUILD_DATE, 1 + line);
        drawInfoLine(context, "Branch", GitInfo.GIT_BRANCH, 1 + line * 2);

        for (HomieText homieText : homieTexts) {
            homieText.updatePos();
            context.drawTextWithShadow(mc.textRenderer, homieText.getName(), (int) homieText.getX(), (int) homieText.getY(), homieText.getColor().getRGB());
        }

        context.drawTexture(RenderPipelines.GUI_TEXTURED, ResourceBank.AVERI, width - AVERI_WIDTH, height - AVERI_HEIGHT, 0, 0, AVERI_WIDTH, AVERI_HEIGHT, AVERI_WIDTH, AVERI_HEIGHT);
    }

    @Unique
    private void drawInfoLine(DrawContext context, String label, String value, int y) {
        String text = Formatting.WHITE + "[" + Formatting.GREEN + label + Formatting.WHITE + "] " + Formatting.GRAY + value;
        context.drawText(mc.textRenderer, text, 1, y, -1, true);
    }

    @Redirect(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/TitleScreen;addDrawableChild(Lnet/minecraft/client/gui/Element;)Lnet/minecraft/client/gui/Element;",
                    ordinal = 4
            )
    )
    private Element initINVOKE$addDrawableChild(TitleScreen instance, Element element) {
        return null;
    }
}
