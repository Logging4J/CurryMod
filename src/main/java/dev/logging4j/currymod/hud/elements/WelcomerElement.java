package dev.logging4j.currymod.hud.elements;

import dev.logging4j.currymod.hud.HudElement;
import net.minecraft.client.gui.DrawContext;

@HudElement.Info(name = "Welcomer", description = "says welcome whenever your ugly ahh face sees the monitor.", defaultX = 10, defaultY = 10)
public class WelcomerElement extends HudElement {

    @Override
    public void render(DrawContext context) {
        renderLine(context, "Billions must vibe, " + mc.player.getName().getString());
    }
}
