package dev.logging4j.currymod.util.discord;

import dev.logging4j.currymod.GitInfo;
import dev.logging4j.currymod.util.MinecraftInterface;

public class RPCManager implements MinecraftInterface {
    public static boolean started;
    private static final Discord rpc = Discord.INSTANCE;
    public static DiscordRPC presence = new DiscordRPC();
    private static Thread thread;

    public void startRpc() {
        if (!started) {
            started = true;
            DiscordEventHandlers handlers = new DiscordEventHandlers();
            rpc.Discord_Initialize("1468453256597602389", handlers, true, "");
            presence.startTimestamp = (System.currentTimeMillis() / 1000L);
            presence.largeImageText = "v" + GitInfo.VERSION;
            rpc.Discord_UpdatePresence(presence);

            thread = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    rpc.Discord_RunCallbacks();

                    presence.state = "Putting black people on shock collars";

                    presence.smallImageText = GitInfo.MAVEN_NAME + " v" + GitInfo.VERSION + "+" + GitInfo.GIT_SHA.substring(0, 7);
                    presence.smallImageKey = "small";

                    presence.largeImageKey = "big";

                    rpc.Discord_UpdatePresence(presence);
                    try {
                        Thread.sleep(2000L);
                    } catch (InterruptedException ignored) {
                    }
                }
            }, "TH-RPC-Handler");
            thread.start();
        }
    }

    public void stopRpc() {
        if (started) {
            started = false;

            if (thread != null && thread.isAlive()) {
                thread.interrupt();
            }

            rpc.Discord_Shutdown();

            thread = null;
        }
    }
}
