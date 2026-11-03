package dev.logging4j.currymod.util;

import lombok.experimental.UtilityClass;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

@UtilityClass
public class RenderUtils implements MinecraftInterface {

    private static final int AVERI_WIDTH = 255;
    private static final int AVERI_HEIGHT = 231;

    public void drawRect(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + h, color);
    }

    public boolean isHovered(double mouseX, double mouseY, double x, double y, double width, double height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public void drawAveriPointingAtWords(DrawContext context, String description, int x, int y) {
        int textWidth = mc.textRenderer.getWidth(description);

        int boxWidth = textWidth + 8;
        int boxHeight = mc.textRenderer.fontHeight + 4;
        int boxX = Math.min(x + AVERI_WIDTH / 2 - textWidth / 2 - 4, mc.getWindow().getScaledWidth() - boxWidth);
        int boxY = y + 140;

        context.drawTexture(RenderPipelines.GUI_TEXTURED, ResourceBank.AVERI, x, y, 0, 0, AVERI_WIDTH, AVERI_HEIGHT, AVERI_WIDTH, AVERI_HEIGHT);

        drawRect(context, boxX, boxY, boxWidth, boxHeight, Color.BLACK.getRGB());
        context.drawStrokedRectangle(boxX, boxY, boxWidth, boxHeight, Color.WHITE.getRGB());
        context.drawText(mc.textRenderer, description, boxX + 4, boxY + 2, Color.WHITE.getRGB(), false);
    }
}
