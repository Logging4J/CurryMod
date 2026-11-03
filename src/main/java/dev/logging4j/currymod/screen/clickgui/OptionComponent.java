package dev.logging4j.currymod.screen.clickgui;

import dev.logging4j.currymod.module.option.Option;
import dev.logging4j.currymod.util.MinecraftInterface;
import dev.logging4j.currymod.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public abstract class OptionComponent<O extends Option<?>> implements MinecraftInterface {

    protected final ModuleComponent parent;
    protected final O option;
    protected int yOffset;
    protected int x, y, width, height;

    protected OptionComponent(ModuleComponent parent, O option) {
        this.parent = parent;
        this.option = option;
    }

    public int getRows() {
        return 1;
    }

    void setYOffset(int yOffset) {
        this.yOffset = yOffset;
    }

    protected void updateBounds() {
        x = parent.getX();
        y = parent.getY() + yOffset;
        width = parent.getWidth();
        height = parent.getHeight();
    }

    public abstract void render(DrawContext context, int mouseX, int mouseY, float delta);

    public void mouseClicked(double mouseX, double mouseY, int button) {}

    public void mouseReleased(double mouseX, double mouseY, int button) {}

    protected boolean isHovered(double mouseX, double mouseY) {
        return RenderUtils.isHovered(mouseX, mouseY, x, y, width, height);
    }

    protected int categoryColor() {
        return parent.getParent().getCategory().getColor().getRGB();
    }

    protected int textY() {
        return y + (height - mc.textRenderer.fontHeight) / 2;
    }

    protected void drawNameAndValue(DrawContext context, String value) {
        context.drawText(mc.textRenderer, option.getName() + ": ", x + 5, textY(), Color.WHITE.getRGB(), true);
        context.drawText(mc.textRenderer, value, x + width - mc.textRenderer.getWidth(value) - 5, textY(), Color.WHITE.getRGB(), true);
    }
}
