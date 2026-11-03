package dev.logging4j.currymod.screen.clickgui;

import dev.logging4j.currymod.module.option.options.OptionColor;
import dev.logging4j.currymod.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

import java.awt.*;

public class ColorComponent extends OptionComponent<OptionColor> {

    private static final int PICKER_ROWS = 5;
    private static final int PADDING = 3;
    private static final int BAR_HEIGHT = 8;
    private static final int CHECKER_LIGHT = 0xFF9A9A9A, CHECKER_DARK = 0xFF5A5A5A;
    private static final int WHITE = 0xFFFFFFFF, BLACK = 0xFF000000;

    private enum Drag { NONE, SQUARE, HUE, ALPHA }

    private float hue, saturation, brightness, alpha;
    private Color syncedColor;

    private boolean expanded;
    private Drag drag = Drag.NONE;

    private int areaX, areaWidth, squareY, squareHeight, hueY, alphaY;

    public ColorComponent(ModuleComponent parent, OptionColor option) {
        super(parent, option);
        syncFromOption();
    }

    @Override
    public int getRows() {
        if (!expanded) return 1;
        return 1 + PICKER_ROWS + (option.isSyncable() ? 1 : 0);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        updateBounds();
        layout();
        syncFromOption();
        if (drag != Drag.NONE) updateDrag(mouseX, mouseY);

        renderHeader(context);
        if (!expanded) return;

        RenderUtils.drawRect(context, x + 3, y + height, width - 6, PICKER_ROWS * height, ClickGUIScreen.BG_PANEL);
        renderSquare(context);
        renderHueBar(context);
        renderAlphaBar(context);
        if (option.isSyncable()) renderSyncRow(context);
    }

    private int syncRowY() {
        return y + (1 + PICKER_ROWS) * height;
    }

    private void renderSyncRow(DrawContext context) {
        int rowY = syncRowY();
        RenderUtils.drawRect(context, x + 3, rowY, width - 6, height, option.isSynced() ? categoryColor() : ClickGUIScreen.BG_PANEL);
        context.drawTextWithShadow(mc.textRenderer, "Sync Global", x + 5, rowY + (height - mc.textRenderer.fontHeight) / 2, WHITE);
    }

    private void layout() {
        areaX = x + 5;
        areaWidth = width - 10;

        int pickerTop = y + height + PADDING;
        int pickerHeight = PICKER_ROWS * height - PADDING * 2;
        squareHeight = pickerHeight - 2 * (BAR_HEIGHT + PADDING);
        squareY = pickerTop;
        hueY = squareY + squareHeight + PADDING;
        alphaY = hueY + BAR_HEIGHT + PADDING;
    }

    private void renderHeader(DrawContext context) {
        RenderUtils.drawRect(context, x + 3, y, width - 6, height, ClickGUIScreen.BG_PANEL);
        context.drawText(mc.textRenderer, option.getName(), x + 5, textY(), WHITE, true);

        int swatchSize = height - 6;
        int swatchX = x + width - 5 - swatchSize;
        int swatchY = y + 3;
        drawChecker(context, swatchX, swatchY, swatchSize, swatchSize);
        RenderUtils.drawRect(context, swatchX, swatchY, swatchSize, swatchSize, option.getValue().getRGB());
        context.drawStrokedRectangle(swatchX, swatchY, swatchSize, swatchSize, expanded ? WHITE : BLACK);

        String label = option.isSynced() ? "Global" : String.format("#%06X", option.getValue().getRGB() & 0xFFFFFF);
        context.drawText(mc.textRenderer, label, swatchX - 4 - mc.textRenderer.getWidth(label), textY(), 0xFFAAAAAA, true);
    }

    private void renderSquare(DrawContext context) {
        for (int i = 0; i < areaWidth; i++) {
            float columnSaturation = (float) i / (areaWidth - 1);
            context.fillGradient(areaX + i, squareY, areaX + i + 1, squareY + squareHeight, Color.HSBtoRGB(hue, columnSaturation, 1f), BLACK);
        }
        context.drawStrokedRectangle(areaX - 1, squareY - 1, areaWidth + 2, squareHeight + 2, BLACK);

        int markerX = areaX + Math.round(saturation * (areaWidth - 1));
        int markerY = squareY + Math.round((1f - brightness) * (squareHeight - 1));
        context.drawStrokedRectangle(markerX - 3, markerY - 3, 7, 7, BLACK);
        context.drawStrokedRectangle(markerX - 2, markerY - 2, 5, 5, WHITE);
    }

    private void renderHueBar(DrawContext context) {
        for (int i = 0; i < areaWidth; i++) {
            context.fill(areaX + i, hueY, areaX + i + 1, hueY + BAR_HEIGHT, Color.HSBtoRGB((float) i / (areaWidth - 1), 1f, 1f));
        }
        drawBarFrameAndMarker(context, hueY, hue);
    }

    private void renderAlphaBar(DrawContext context) {
        drawChecker(context, areaX, alphaY, areaWidth, BAR_HEIGHT);
        int rgb = Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
        for (int i = 0; i < areaWidth; i++) {
            int a = Math.round((float) i / (areaWidth - 1) * 255);
            context.fill(areaX + i, alphaY, areaX + i + 1, alphaY + BAR_HEIGHT, (a << 24) | rgb);
        }
        drawBarFrameAndMarker(context, alphaY, alpha);
    }

    private void drawBarFrameAndMarker(DrawContext context, int barY, float value) {
        context.drawStrokedRectangle(areaX - 1, barY - 1, areaWidth + 2, BAR_HEIGHT + 2, BLACK);

        int markerX = areaX + Math.round(value * (areaWidth - 1));
        context.drawStrokedRectangle(markerX - 2, barY - 2, 5, BAR_HEIGHT + 4, BLACK);
        context.fill(markerX - 1, barY - 1, markerX + 2, barY + BAR_HEIGHT + 1, WHITE);
    }

    private void drawChecker(DrawContext context, int x, int y, int w, int h) {
        int cell = 3;
        for (int cx = 0; cx < w; cx += cell) {
            for (int cy = 0; cy < h; cy += cell) {
                int color = ((cx / cell + cy / cell) & 1) == 0 ? CHECKER_LIGHT : CHECKER_DARK;
                context.fill(x + cx, y + cy, x + Math.min(cx + cell, w), y + Math.min(cy + cell, h), color);
            }
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovered(mouseX, mouseY)) {
            if (button == 0 || button == 1) {
                expanded = !expanded;
                drag = Drag.NONE;
            }
            return;
        }

        if (!expanded || button != 0) return;

        if (option.isSyncable() && RenderUtils.isHovered(mouseX, mouseY, x + 3, syncRowY(), width - 6, height)) {
            option.setSynced(!option.isSynced());
            return;
        }

        if (RenderUtils.isHovered(mouseX, mouseY, areaX - 2, squareY - 2, areaWidth + 4, squareHeight + 4)) {
            drag = Drag.SQUARE;
        } else if (RenderUtils.isHovered(mouseX, mouseY, areaX - 2, hueY - 2, areaWidth + 4, BAR_HEIGHT + 4)) {
            drag = Drag.HUE;
        } else if (RenderUtils.isHovered(mouseX, mouseY, areaX - 2, alphaY - 2, areaWidth + 4, BAR_HEIGHT + 4)) {
            drag = Drag.ALPHA;
        }

        if (drag != Drag.NONE) updateDrag(mouseX, mouseY);
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        drag = Drag.NONE;
    }

    private void updateDrag(double mouseX, double mouseY) {
        float px = MathHelper.clamp((float) (mouseX - areaX) / (areaWidth - 1), 0f, 1f);

        switch (drag) {
            case SQUARE -> {
                saturation = px;
                brightness = 1f - MathHelper.clamp((float) (mouseY - squareY) / (squareHeight - 1), 0f, 1f);
            }
            case HUE -> hue = px;
            case ALPHA -> alpha = px;
            case NONE -> { return; }
        }
        applyToOption();
    }

    private void syncFromOption() {
        Color color = option.getValue();
        if (color.equals(syncedColor)) return;

        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        if (hsb[1] > 0 && hsb[2] > 0) hue = hsb[0];
        if (hsb[2] > 0) saturation = hsb[1];
        brightness = hsb[2];
        alpha = color.getAlpha() / 255f;
        syncedColor = color;
    }

    private void applyToOption() {
        int rgb = Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
        Color color = new Color((Math.round(alpha * 255) << 24) | rgb, true);
        if (color.equals(option.getValue())) return;

        option.setSynced(false);
        option.setValue(color);
        syncedColor = color;
    }
}
