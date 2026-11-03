package dev.logging4j.currymod.hud.elements;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.hud.HudElement;
import dev.logging4j.currymod.module.Module;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@HudElement.Info(name = "ModuleList", description = "List of active modules", defaultX = 10, defaultY = 10)
public class ModuleListElement extends HudElement {

    private record Entry(String text, int width) {}

    @Override
    public void render(DrawContext context) {
        List<Module> enabledModules = CurryMod.getModuleManager().getEnabledModules();
        height = mc.textRenderer.fontHeight * enabledModules.size();

        // Build each display name and measure it once, rather than inside the sort comparator
        List<Entry> entries = new ArrayList<>(enabledModules.size());
        for (Module module : enabledModules) {
            String text = module.getDisplayName();
            entries.add(new Entry(text, mc.textRenderer.getWidth(text)));
        }

        boolean flipVertical = y + height > (mc.getWindow().getScaledHeight() / scale) / 2;
        if (flipVertical) {
            entries.sort(Comparator.comparingInt(Entry::width));
        } else {
            entries.sort(Comparator.comparingInt(Entry::width).reversed());
        }

        width = entries.isEmpty() ? 0 : flipVertical ? entries.getLast().width() : entries.getFirst().width();

        int yOffset = 0;
        boolean alignRight = x + width > (mc.getWindow().getScaledWidth() / scale) / 2;

        for (Entry entry : entries) {
            int drawX = alignRight ? x + width - entry.width() : x;
            context.drawTextWithShadow(mc.textRenderer, entry.text(), drawX, y + yOffset, -1);
            yOffset += mc.textRenderer.fontHeight;
        }
    }
}
