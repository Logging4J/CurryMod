package dev.logging4j.currymod.util.discord;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.GitInfo;

public class RPCManager {

    private static final String APPLICATION_ID = "1468453256597602389";
    private static final long UPDATE_INTERVAL_MS = 2000L;

    private final DiscordRPC presence = new DiscordRPC();
    private Thread thread;

    public synchronized void startRpc() {
        if (thread != null) return;

        Discord rpc = Discord.INSTANCE;
        rpc.Discord_Initialize(APPLICATION_ID, new DiscordEventHandlers(), true, "");

        presence.startTimestamp = System.currentTimeMillis() / 1000L;
        presence.state = "Playing Minecraft";
        presence.largeImageKey = "big";
        presence.largeImageText = "v" + GitInfo.VERSION;
        presence.smallImageKey = "small";
        presence.smallImageText = CurryMod.VERSION_STRING;

        thread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                rpc.Discord_UpdatePresence(presence);
                rpc.Discord_RunCallbacks();
                try {
                    Thread.sleep(UPDATE_INTERVAL_MS);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "CurryMod-RPC");
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void stopRpc() {
        if (thread == null) return;

        thread.interrupt();
        try {
            thread.join(UPDATE_INTERVAL_MS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        thread = null;
        Discord.INSTANCE.Discord_Shutdown();
    }
}
