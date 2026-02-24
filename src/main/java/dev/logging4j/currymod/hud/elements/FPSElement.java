package dev.logging4j.currymod.hud.elements;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.hud.HudElement;
import net.minecraft.client.gui.DrawContext;

// TODO
@HudElement.Info(name = "FPS", description = "Shows FPS", defaultX = 20, defaultY = 20)
public class FPSElement extends HudElement {

    @Override
    public void render(DrawContext context) {
        String fpsString  = "FPS: " + CurryMod.getFrameCounter().getFps();
        context.drawTextWithShadow(mc.textRenderer, fpsString, this.x, this.y, -1);

        this.width = mc.textRenderer.getWidth(fpsString);
        this.height = mc.textRenderer.fontHeight;

    }
}
