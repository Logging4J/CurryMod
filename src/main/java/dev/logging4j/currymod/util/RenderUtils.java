package dev.logging4j.currymod.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.logging4j.currymod.CurryMod;
import lombok.experimental.UtilityClass;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

import java.awt.*;

@UtilityClass
public class RenderUtils implements MinecraftInterface {

    public void drawRect(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + h, color);
    }

    public void drawAveriPointingAtWords(DrawContext context, String description, int x, int y) {
        int textureWidth = 255;
        int textureHeight = 231;

        int textWidth = mc.textRenderer.getWidth(description);
        int textHeight = mc.textRenderer.fontHeight;

        int boxX = x + (textureWidth / 2) - (textWidth / 2) - 4;
        int boxY = y + 140;
        int boxWidth = textWidth + 8;
        int boxHeight = textHeight + 4;

        if (boxX + boxWidth > mc.getWindow().getScaledWidth()) {
            boxX -= boxX + boxWidth - mc.getWindow().getScaledWidth();
        }

        context.drawTexture(RenderPipelines.GUI_TEXTURED, ResourceBank.AVERI, x, y, 0, 0, textureWidth, textureHeight, textureWidth, textureHeight);

        RenderUtils.drawRect(context, boxX, boxY, boxWidth, boxHeight, Color.BLACK.getRGB());

        context.drawStrokedRectangle(boxX, boxY, boxWidth, boxHeight, Color.WHITE.getRGB());

        int textX = boxX + 4;
        int textY = boxY + 2;

        context.drawText(mc.textRenderer, description, textX, textY, Color.WHITE.getRGB(), false);
    }
}
