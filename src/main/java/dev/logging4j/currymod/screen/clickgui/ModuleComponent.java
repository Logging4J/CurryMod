package dev.logging4j.currymod.screen.clickgui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.Option;
import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.module.option.options.OptionColor;
import dev.logging4j.currymod.module.option.options.OptionMode;
import dev.logging4j.currymod.module.option.options.OptionNumber;
import dev.logging4j.currymod.util.MinecraftInterface;
import dev.logging4j.currymod.util.RenderUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class ModuleComponent implements MinecraftInterface {

    private static final float ANIM_SPEED = 0.3f;

    private final Module module;
    @Getter private final Panel parent;
    @Getter private final List<OptionComponent<?>> optionComponents = new ArrayList<>();
    @Getter private int x, y, width, height;
    @Getter private boolean open;
    @Setter private int yOffset;
    private float animatedHeight;

    public ModuleComponent(Module module, Panel parent, int yOffset) {
        this.module = module;
        this.parent = parent;
        this.yOffset = yOffset;
        this.animatedHeight = parent.getHeight();

        for (Option<?> option : module.getOptions()) {
            OptionComponent<?> component = switch (option) {
                case OptionBoolean bool -> new ToggleComponent(this, bool);
                case OptionNumber<?> number -> new SliderComponent(this, number);
                case OptionMode mode -> new ModeComponent(this, mode);
                case OptionColor color -> new ColorComponent(this, color);
                default -> null;
            };

            if (component != null) optionComponents.add(component);
        }
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        x = parent.getX();
        y = parent.getY() + yOffset;
        width = parent.getWidth();
        height = parent.getHeight();

        int optionYOffset = parent.getHeight();
        for (OptionComponent<?> component : optionComponents) {
            component.setYOffset(optionYOffset);
            optionYOffset += component.getRows() * parent.getHeight();
        }

        int target = getTargetHeight();
        animatedHeight += (target - animatedHeight) * ANIM_SPEED;
        if (Math.abs(animatedHeight - target) < 0.5f) {
            animatedHeight = target;
        }

        int textY = y + (height - mc.textRenderer.fontHeight) / 2;
        RenderUtils.drawRect(context, x + 3, y, width - 6, height, module.isEnabled() ? parent.getCategory().getColor().getRGB() : ClickGUIScreen.BG_PANEL);
        context.drawTextWithShadow(mc.textRenderer, module.getName(), x + 5, textY, -1);

        String openString = open ? "-" : "+";
        context.drawTextWithShadow(mc.textRenderer, openString, x + width - mc.textRenderer.getWidth(openString) - 5, textY, -1);

        int visibleHeight = (int) (animatedHeight - height);
        if (visibleHeight <= 0) return;

        double scale = mc.getWindow().getScaleFactor();
        int clipTop = y + height;
        RenderSystem.getScissorStateForRenderTypeDraws().enable(
                (int) ((x + 3) * scale),
                (int) ((mc.getWindow().getScaledHeight() - (clipTop + visibleHeight)) * scale),
                (int) ((width - 6) * scale),
                (int) (visibleHeight * scale)
        );

        optionComponents.forEach(component -> component.render(context, mouseX, mouseY, delta));

        RenderSystem.getScissorStateForRenderTypeDraws().disable();
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (RenderUtils.isHovered(mouseX, mouseY, x, y, width, height)) {
            if (button == 0) {
                module.toggle();
            } else if (button == 1) {
                open = !open;
            }
        }

        if (open) optionComponents.forEach(component -> component.mouseClicked(mouseX, mouseY, button));
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (open) optionComponents.forEach(component -> component.mouseReleased(mouseX, mouseY, button));
    }

    public int getTargetHeight() {
        int rows = 1;
        if (open) {
            for (OptionComponent<?> component : optionComponents) rows += component.getRows();
        }
        return rows * parent.getHeight();
    }
}
