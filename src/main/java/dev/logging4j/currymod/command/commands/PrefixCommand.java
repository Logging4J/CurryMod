package dev.logging4j.currymod.command.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.command.Command;
import dev.logging4j.currymod.util.ChatUtils;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

@Command.Info(name = "prefix", usage = "prefix <prefix>")
public class PrefixCommand extends Command {

    @Override
    public void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal(getName())
                .executes(context -> sendUsageInstructions())
                .then(ClientCommandManager.argument("prefix", StringArgumentType.greedyString())
                        .executes(context -> {
                            String prefix = StringArgumentType.getString(context, "prefix");
                            CurryMod.getCommandManager().setPrefix(prefix);
                            return ChatUtils.sendClientMessage("CurryMod prefix set to \"" + prefix + "\"", 1);
                        })
                )
        );
    }
}
