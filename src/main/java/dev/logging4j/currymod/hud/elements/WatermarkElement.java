package dev.logging4j.currymod.hud.elements;

import dev.logging4j.currymod.GitInfo;
import dev.logging4j.currymod.hud.HudElement;
import net.minecraft.client.gui.DrawContext;

@HudElement.Info(name = "Watermark", description = "Client name with some version information", defaultX = 10, defaultY = 10)
public class WatermarkElement extends HudElement {

    @Override
    public void render(DrawContext context) {
        renderLine(context, GitInfo.MAVEN_NAME + " v" + GitInfo.VERSION);
    }
}
