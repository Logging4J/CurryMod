package dev.logging4j.currymod.hud.elements;

import dev.logging4j.currymod.hud.HudElement;
import dev.logging4j.currymod.util.WorldUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;

//TODO Dynamic pos n dir based on screen pos
@HudElement.Info(name = "Location", description = "Displays Location information like direction and coordinates", defaultX = 20, defaultY = 20)
public class LocationElement extends HudElement {

    private static final String[] DIRECTIONS = {
            direction("South", "+Z"),
            direction("West", "-X"),
            direction("North", "-Z"),
            direction("East", "+X")
    };

    private static String direction(String name, String axis) {
        return name + " " + Formatting.GRAY + "[ " + Formatting.WHITE + axis + Formatting.GRAY + " ]";
    }

    @Override
    public void render(DrawContext context) {
        double px = mc.player.getX(), py = mc.player.getY(), pz = mc.player.getZ();

        double ratio = WorldUtils.isInNether() ? 8.0 : 1.0 / 8.0;
        String coords = String.format(
                "%.2f, %.2f, %.2f " + Formatting.GRAY + "[" + Formatting.WHITE + "%d, %d" + Formatting.GRAY + "]",
                px, py, pz, Math.round(px * ratio), Math.round(pz * ratio)
        );

        float yaw = (mc.player.getYaw() % 360 + 360) % 360;
        String direction = DIRECTIONS[(int) ((yaw + 45) / 90) % 4];

        int coordsWidth = mc.textRenderer.getWidth(coords);
        boolean alignLeft = x < mc.getWindow().getScaledWidth() / 2 - coordsWidth / 2;
        int directionX = alignLeft ? x : x + coordsWidth - mc.textRenderer.getWidth(direction);

        context.drawTextWithShadow(mc.textRenderer, direction, directionX, y, -1);
        context.drawTextWithShadow(mc.textRenderer, coords, x, y + mc.textRenderer.fontHeight, -1);

        width = coordsWidth;
        height = mc.textRenderer.fontHeight * 2;
    }
}
