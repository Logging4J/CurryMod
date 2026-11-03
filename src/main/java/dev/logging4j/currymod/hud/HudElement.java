package dev.logging4j.currymod.hud;

import dev.logging4j.currymod.util.MinecraftInterface;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.DrawContext;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public abstract class HudElement implements MinecraftInterface {

    @Getter private final String name;
    @Getter private final String description;
    @Getter @Setter private boolean shown = true;

    public int x, y;
    public int width, height;
    public float scale = 1.0f;

    public HudElement() {
        Info info = getClass().getAnnotation(Info.class);
        this.name = info.name();
        this.description = info.description();
        this.x = info.defaultX();
        this.y = info.defaultY();
    }

    public void toggle() {
        shown = !shown;
    }

    public void clampHudElement() {
        int maxX = (int) (mc.getWindow().getScaledWidth() / scale) - width;
        int maxY = (int) (mc.getWindow().getScaledHeight() / scale) - height;

        x = Math.max(0, Math.min(x, maxX));
        y = Math.max(0, Math.min(y, maxY));
    }

    public abstract void render(DrawContext context);

    protected void renderLine(DrawContext context, String text) {
        context.drawTextWithShadow(mc.textRenderer, text, x, y, -1);
        width = mc.textRenderer.getWidth(text);
        height = mc.textRenderer.fontHeight;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Info {
        String name();
        String description();
        int defaultX();
        int defaultY();
    }
}
