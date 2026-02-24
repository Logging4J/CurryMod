package dev.logging4j.currymod.util.discord.callbacks;

import com.sun.jna.Callback;

public interface JoinGameCallback extends Callback {
    void apply(String p0);
}
