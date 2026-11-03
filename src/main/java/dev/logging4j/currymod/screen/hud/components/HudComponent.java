package dev.logging4j.currymod.screen.hud.components;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.hud.HudElement;
import dev.logging4j.currymod.module.modules.client.HudEditor;
import dev.logging4j.currymod.util.MinecraftInterface;
import dev.logging4j.currymod.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

import java.awt.*;

public class HudComponent implements MinecraftInterface {

    private static final float MIN_SCALE = 0.1f;
    private static final float MAX_SCALE = 5.0f;
    private static final int HIDDEN_OVERLAY = new Color(255, 0, 0, 100).getRGB();

    private final HudElement hudElement;

    private boolean dragging;
    private int dragX, dragY;

    public HudComponent(HudElement hudElement) {
        this.hudElement = hudElement;
    }

    public void render(DrawContext context, int mouseX, int mouseY) {
        if (dragging) {
            hudElement.x = (int) ((mouseX - dragX) / hudElement.scale);
            hudElement.y = (int) ((mouseY - dragY) / hudElement.scale);
        }

        hudElement.clampHudElement();

        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.scale(hudElement.scale, hudElement.scale);
        hudElement.render(context);
        matrices.popMatrix();

        int x = scaledX(), y = scaledY(), w = scaledWidth(), h = scaledHeight();

        context.drawStrokedRectangle(x, y, w, h, Color.WHITE.getRGB());

        if (!hudElement.isShown()) {
            context.fill(x, y, x + w, y + h, HIDDEN_OVERLAY);
        }

        if (isHovered(mouseX, mouseY)) {
            String scaleString = String.format("%s Element Scale: %.1f", hudElement.getName(), hudElement.scale);
            context.drawTextWithShadow(mc.textRenderer, scaleString,
                    mc.getWindow().getScaledWidth() / 2 - mc.textRenderer.getWidth(scaleString) / 2,
                    mc.getWindow().getScaledHeight() / 2 - mc.textRenderer.fontHeight / 2,
                    Color.WHITE.getRGB()
            );

            if (CurryMod.getModuleManager().getModule(HudEditor.class).getDescriptionPerson().getValue()) {
                RenderUtils.drawAveriPointingAtWords(context, hudElement.getDescription(), mc.getWindow().getScaledWidth() - 260, mc.getWindow().getScaledHeight() - 230);
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isHovered(mouseX, mouseY)) return;

        if (button == 0) {
            dragging = true;
            dragX = (int) (mouseX - scaledX());
            dragY = (int) (mouseY - scaledY());
        } else if (button == 1) {
            hudElement.toggle();
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
    }

    public void mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isHovered(mouseX, mouseY)) {
            float scale = hudElement.scale + (float) (verticalAmount / 10);
            hudElement.scale = Math.clamp(Math.round(scale * 10) / 10f, MIN_SCALE, MAX_SCALE);
        }
    }

    private boolean isHovered(double mouseX, double mouseY) {
        return RenderUtils.isHovered(mouseX, mouseY, scaledX(), scaledY(), scaledWidth(), scaledHeight());
    }

    private int scaledX() {
        return (int) (hudElement.x * hudElement.scale);
    }

    private int scaledY() {
        return (int) (hudElement.y * hudElement.scale);
    }

    private int scaledWidth() {
        return (int) (hudElement.width * hudElement.scale);
    }

    private int scaledHeight() {
        return (int) (hudElement.height * hudElement.scale);
    }
}
