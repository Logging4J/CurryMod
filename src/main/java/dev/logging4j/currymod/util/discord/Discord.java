package dev.logging4j.currymod.util.discord;

import com.sun.jna.Library;
import com.sun.jna.Native;

public interface Discord extends Library {
    Discord INSTANCE = Native.load("discord-rpc", Discord.class);

    void Discord_RunCallbacks();

    void Discord_Initialize(String p0, DiscordEventHandlers p1, boolean p2, String p3);
    void Discord_Shutdown();
    void Discord_UpdatePresence(DiscordRPC p0);
}