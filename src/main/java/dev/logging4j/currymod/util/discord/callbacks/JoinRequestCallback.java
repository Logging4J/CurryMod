package dev.logging4j.currymod.util.discord.callbacks;

import com.sun.jna.Callback;
import dev.logging4j.currymod.util.discord.DiscordUser;

public interface JoinRequestCallback extends Callback {
    void apply(DiscordUser p0);
}
