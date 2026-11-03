package dev.logging4j.currymod;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import dev.logging4j.currymod.command.CommandManager;
import dev.logging4j.currymod.file.ConfigManager;
import dev.logging4j.currymod.hud.HudManager;
import dev.logging4j.currymod.listener.IGameJoinListener;
import dev.logging4j.currymod.module.ModuleManager;
import dev.logging4j.currymod.util.ChatUtils;
import dev.logging4j.currymod.util.discord.RPCManager;
import lombok.Getter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Formatting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

public class CurryMod implements ClientModInitializer, IGameJoinListener {

    public static final String MOD_ID = "currymod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final File FOLDER = FabricLoader.getInstance().getGameDir().resolve(MOD_ID).toFile();

    public static final String SHORT_SHA = GitInfo.GIT_SHA.substring(0, 7);
    public static final String VERSION_STRING = GitInfo.MAVEN_NAME + " v" + GitInfo.VERSION + "+" + SHORT_SHA;

    @Getter private static RPCManager rpcManager;
    @Getter private static CommandManager commandManager;
    @Getter private static ModuleManager moduleManager;
    @Getter private static HudManager hudManager;
    private static ConfigManager configManager;

    private boolean firstLaunch;

    @Override
    public void onInitializeClient() {
        firstLaunch = !FOLDER.exists();
        FOLDER.mkdirs();

        rpcManager = new RPCManager();
        commandManager = new CommandManager();
        moduleManager = new ModuleManager();
        hudManager = new HudManager();
        configManager = new ConfigManager();
        configManager.readAll();

        DietrichEvents2.global().subscribe(GameJoinEvent.ID, this);
        Runtime.getRuntime().addShutdownHook(new Thread(configManager::saveAll, "CurryMod-ConfigSave"));
    }

    @Override
    public void onGameJoin(GameJoinEvent event) {
        if (!firstLaunch) return;
        firstLaunch = false;

        ChatUtils.sendClientMessage("Welcome to CurryMod " + ChatUtils.convertTextRainbow("Chudington") + ", default binds are "
                + Formatting.WHITE + "[" + Formatting.GREEN + "ClickGUI" + Formatting.GRAY + ": RShift, "
                + Formatting.GREEN + "Prefix" + Formatting.GRAY + ": -" + Formatting.WHITE + "]");
    }
}
