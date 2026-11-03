package dev.logging4j.currymod.screen.clickgui;

import dev.logging4j.currymod.module.option.options.OptionMode;
import dev.logging4j.currymod.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;

public class ModeComponent extends OptionComponent<OptionMode> {

    public ModeComponent(ModuleComponent parent, OptionMode option) {
        super(parent, option);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        updateBounds();

        RenderUtils.drawRect(context, x + 3, y, width - 6, height, ClickGUIScreen.BG_PANEL);
        drawNameAndValue(context, option.getValue());
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isHovered(mouseX, mouseY)) return;

        if (button == 0) option.cycle(1);
        else if (button == 1) option.cycle(-1);
    }
}
