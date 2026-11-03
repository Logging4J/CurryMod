package dev.logging4j.currymod.screen.clickgui;

import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class ToggleComponent extends OptionComponent<OptionBoolean> {

    public ToggleComponent(ModuleComponent parent, OptionBoolean option) {
        super(parent, option);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        updateBounds();

        RenderUtils.drawRect(context, x + 3, y, width - 6, height, option.getValue() ? categoryColor() : ClickGUIScreen.BG_PANEL);
        context.drawTextWithShadow(mc.textRenderer, option.getName(), x + 5, textY(), Color.WHITE.getRGB());
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isHovered(mouseX, mouseY)) {
            option.toggle();
        }
    }
}
