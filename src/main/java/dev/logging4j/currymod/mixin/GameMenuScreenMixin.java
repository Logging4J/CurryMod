package dev.logging4j.currymod.mixin;

import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenMixin extends Screen {

    protected GameMenuScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void addCopyIpButton(CallbackInfo ci) {
        if (client.getCurrentServerEntry() == null) return;

        int buttonWidth = 204;
        int buttonY = (int) (height * 0.25F) - 24;

        ButtonWidget button = ButtonWidget.builder(Text.literal("Copy IP"), b -> {
            ServerInfo server = client.getCurrentServerEntry();
            if (server != null) {
                client.keyboard.setClipboard(server.address);
            }
        }).width(buttonWidth).build();

        button.setPosition(width / 2 - buttonWidth / 2, buttonY);
        addDrawableChild(button);
    }
}
