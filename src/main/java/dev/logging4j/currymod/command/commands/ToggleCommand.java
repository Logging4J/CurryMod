package dev.logging4j.currymod.command.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.command.Command;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.util.ChatUtils;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.util.Formatting;

@Command.Info(name = "toggle", usage = "toggle <module>")
public class ToggleCommand extends Command {

    @Override
    public void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal(getName())
                .executes(context -> sendUsageInstructions())
                .then(ClientCommandManager.argument("module", StringArgumentType.string())
                        .suggests(suggestModules())
                        .executes(this::toggle)
                )
        );
    }

    private int toggle(CommandContext<FabricClientCommandSource> context) {
        String name = StringArgumentType.getString(context, "module");
        Module module = CurryMod.getModuleManager().getModule(name);
        if (module == null) {
            return ChatUtils.sendErrorMessage("Module not found: " + name, 0);
        }

        module.toggle();
        String state = module.isEnabled() ? Formatting.GREEN + "Enabled" : Formatting.RED + "Disabled";
        return ChatUtils.sendClientMessage("Module " + module.getName() + Formatting.WHITE + " [" + state + Formatting.WHITE + "]", 1);
    }
}
