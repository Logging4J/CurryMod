package dev.logging4j.currymod.hud.elements;

import dev.logging4j.currymod.hud.HudElement;
import dev.logging4j.currymod.screen.hud.HudEditorScreen;
import dev.logging4j.currymod.util.WorldUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Formatting;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@HudElement.Info(name = "TextRadar", description = "text radar thingy", defaultX = 10, defaultY = 10)
public class TextRadarElement extends HudElement {

    private static final DecimalFormat DISTANCE_FORMAT = new DecimalFormat("0.0");
    private static final int HEAD_SIZE = 8;
    private static final int HEAD_PADDING = 3;
    private static final int PREVIEW_ENTRIES = 5;

    private final List<Entry> previewEntries = new ArrayList<>();

    @Override
    public void render(DrawContext context) {
        boolean inEditor = mc.currentScreen instanceof HudEditorScreen;
        if (!inEditor) previewEntries.clear();

        List<Entry> entries = new ArrayList<>();
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player) entries.add(realEntry(player));
        }

        if (entries.isEmpty() && inEditor) {
            if (previewEntries.isEmpty()) {
                for (int i = 0; i < PREVIEW_ENTRIES; i++) previewEntries.add(previewEntry());
            }
            entries = previewEntries;
        }

        int lineHeight = mc.textRenderer.fontHeight + 1;
        int textX = x + HEAD_SIZE + HEAD_PADDING;
        int maxWidth = 0;

        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            int entryY = y + i * lineHeight;

            if (entry.skin() != null) {
                PlayerSkinDrawer.draw(context, entry.skin(), x, entryY, HEAD_SIZE);
            }
            context.drawTextWithShadow(mc.textRenderer, entry.text(), textX, entryY, -1);

            maxWidth = Math.max(maxWidth, HEAD_SIZE + HEAD_PADDING + mc.textRenderer.getWidth(entry.text()));
        }

        width = maxWidth;
        height = entries.size() * lineHeight;
    }

    private Entry realEntry(PlayerEntity player) {
        PlayerListEntry listEntry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
        int health = Math.round(player.getHealth() + player.getAbsorptionAmount());

        String text = format(
                player.getDisplayName().getString(),
                player.distanceTo(mc.player),
                WorldUtils.getPing(player),
                health,
                player.getHealth() / player.getMaxHealth()
        );
        return new Entry(listEntry == null ? null : listEntry.getSkinTextures(), text);
    }

    private Entry previewEntry() {
        int health = 1 + mc.world.random.nextInt(20);
        String text = format(
                "Player" + (100 + mc.world.random.nextInt(900)),
                5 + mc.world.random.nextDouble() * 80,
                10 + mc.world.random.nextInt(180),
                health,
                health / 20.0
        );
        SkinTextures skin = new SkinTextures(new AssetInfo.TextureAssetInfo(DefaultSkinHelper.getTexture()), null, null, PlayerSkinType.WIDE, false);
        return new Entry(skin, text);
    }

    private static String format(String name, double distance, int ping, int health, double healthPct) {
        return name + " "
                + Formatting.GRAY + "[" + Formatting.WHITE + DISTANCE_FORMAT.format(distance) + "m"
                + Formatting.GRAY + "] [" + Formatting.WHITE + ping + "ms"
                + Formatting.GRAY + "] [" + healthColor(healthPct) + health
                + Formatting.GRAY + "]";
    }

    private static Formatting healthColor(double pct) {
        if (pct <= 0.333) return Formatting.RED;
        if (pct <= 0.666) return Formatting.YELLOW;
        return Formatting.GREEN;
    }

    private record Entry(SkinTextures skin, String text) {}
}
