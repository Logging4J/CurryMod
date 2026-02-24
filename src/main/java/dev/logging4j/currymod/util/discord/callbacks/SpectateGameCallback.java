package dev.logging4j.currymod.util.discord.callbacks;

import com.sun.jna.Callback;

public interface SpectateGameCallback extends Callback {
    void apply(String p0);
}
