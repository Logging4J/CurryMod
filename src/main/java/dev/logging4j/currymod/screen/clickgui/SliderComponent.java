package dev.logging4j.currymod.screen.clickgui;

import dev.logging4j.currymod.module.option.options.OptionNumber;
import dev.logging4j.currymod.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public class SliderComponent extends OptionComponent<OptionNumber<?>> {

    private boolean sliding;

    public SliderComponent(ModuleComponent parent, OptionNumber<?> option) {
        super(parent, option);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        updateBounds();

        double min = option.getMin().doubleValue();
        double max = option.getMax().doubleValue();

        if (sliding) {
            double percent = MathHelper.clamp((mouseX - (x + 3)) / (double) (width - 6), 0.0, 1.0);
            option.setFromDouble(snap(min + percent * (max - min), min, max));
        }

        int filled = (int) ((option.getValue().doubleValue() - min) / (max - min) * (width - 6));

        RenderUtils.drawRect(context, x + 3, y, width - 6, height, ClickGUIScreen.BG_PANEL);
        RenderUtils.drawRect(context, x + 3, y + height - 2, filled, 2, categoryColor());
        drawNameAndValue(context, String.valueOf(option.getValue()));
    }

    private double snap(double value, double min, double max) {
        double increment = option.getIncrement().doubleValue();
        double snapped = min + Math.round((value - min) / increment) * increment;
        return MathHelper.clamp(Math.round(snapped * 1e6) / 1e6, min, max);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isHovered(mouseX, mouseY)) {
            sliding = true;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        sliding = false;
    }
}
