package dev.logging4j.currymod.screen.clickgui;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.modules.client.ClickGUI;
import lombok.Getter;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClickGUIScreen extends Screen {

    public static final int BG_PANEL = new Color(37, 37, 37).getRGB();
    public static final int BG_PANEL_DARK = new Color(26, 26, 26).getRGB();

    private static final int PANEL_WIDTH = 140;
    private static final int PANEL_HEADER_HEIGHT = 17;
    private static final int PANEL_SPACING = 10;

    @Getter
    private static final ClickGUIScreen instance = new ClickGUIScreen();

    private final List<Panel> panels = new ArrayList<>();

    private ClickGUIScreen() {
        super(Text.literal("CurryMod ClickGUI"));

        int x = PANEL_SPACING;
        for (Module.Category category : Module.Category.values()) {
            panels.add(new Panel(category, x, 15, PANEL_WIDTH, PANEL_HEADER_HEIGHT));
            x += PANEL_WIDTH + PANEL_SPACING;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        panels.forEach(panel -> panel.render(context, mouseX, mouseY, delta));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        panels.forEach(panel -> panel.mouseClicked(click.x(), click.y(), click.button()));
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        panels.forEach(panel -> panel.mouseReleased(click.x(), click.y(), click.button()));
        return super.mouseReleased(click);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void close() {
        CurryMod.getModuleManager().getModule(ClickGUI.class).setEnabled(false);
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
