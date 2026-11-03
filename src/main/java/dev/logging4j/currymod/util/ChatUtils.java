package dev.logging4j.currymod.util;

import lombok.experimental.UtilityClass;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@UtilityClass
public class ChatUtils implements MinecraftInterface {

    private static final String PREFIX = Formatting.WHITE + "[" + Formatting.GREEN + "CurryMod" + Formatting.WHITE + "] ";

    private static final Formatting[] RAINBOW = {
            Formatting.RED, Formatting.GOLD, Formatting.YELLOW, Formatting.GREEN,
            Formatting.DARK_AQUA, Formatting.BLUE, Formatting.DARK_PURPLE
    };

    public void sendClientMessage(String message) {
        if (mc.world == null || mc.player == null) return;

        mc.inGameHud.getChatHud().addMessage(Text.literal(PREFIX + Formatting.GRAY + message));
    }

    public int sendClientMessage(String message, int status) {
        sendClientMessage(message);
        return status;
    }

    public void sendErrorMessage(String message) {
        sendClientMessage(Formatting.RED + "[Error] " + Formatting.GRAY + message);
    }

    public int sendErrorMessage(String message, int status) {
        sendErrorMessage(message);
        return status;
    }

    public String convertTextRainbow(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            result.append(RAINBOW[i % RAINBOW.length]).append(text.charAt(i));
        }
        return result.append(Formatting.GRAY).toString();
    }
}
