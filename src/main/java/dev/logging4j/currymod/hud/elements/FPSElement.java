package dev.logging4j.currymod.hud.elements;

import dev.logging4j.currymod.hud.HudElement;
import net.minecraft.client.gui.DrawContext;

@HudElement.Info(name = "FPS", description = "Shows FPS", defaultX = 20, defaultY = 20)
public class FPSElement extends HudElement {

    @Override
    public void render(DrawContext context) {
        renderLine(context, "FPS: " + mc.getCurrentFps());
    }
}
