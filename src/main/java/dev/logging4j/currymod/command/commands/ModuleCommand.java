package dev.logging4j.currymod.command.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.command.Command;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.module.option.Option;
import dev.logging4j.currymod.module.option.options.OptionBoolean;
import dev.logging4j.currymod.module.option.options.OptionKeybind;
import dev.logging4j.currymod.module.option.options.OptionMode;
import dev.logging4j.currymod.module.option.options.OptionNumber;
import dev.logging4j.currymod.util.ChatUtils;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

@Command.Info(name = "module", usage = "module <module> <option> <value>")
public class ModuleCommand extends Command {

    @Override
    public void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal(getName())
                .executes(context -> sendUsageInstructions())
                .then(ClientCommandManager.argument("module", StringArgumentType.string())
                        .suggests(suggestModules())
                        .then(ClientCommandManager.argument("option", StringArgumentType.string())
                                .suggests((context, builder) -> {
                                    Module module = getModule(context);
                                    if (module != null) {
                                        String input = builder.getRemaining().toLowerCase();
                                        module.getOptions().stream()
                                                .filter(option -> !(option instanceof OptionKeybind))
                                                .map(Option::getName)
                                                .filter(name -> name.toLowerCase().startsWith(input))
                                                .forEach(builder::suggest);
                                    }
                                    return builder.buildFuture();
                                })
                                .then(ClientCommandManager.argument("value", StringArgumentType.string())
                                        .suggests((context, builder) -> {
                                            String input = builder.getRemaining().toLowerCase();
                                            switch (getOption(context, getModule(context))) {
                                                case OptionBoolean ignored -> {
                                                    builder.suggest("true");
                                                    builder.suggest("false");
                                                    builder.suggest("toggle");
                                                }
                                                case OptionMode mode -> mode.getModes().stream()
                                                        .filter(m -> m.toLowerCase().startsWith(input))
                                                        .forEach(builder::suggest);
                                                case null, default -> {}
                                            }
                                            return builder.buildFuture();
                                        })
                                        .executes(this::setOption)
                                )
                        )
                )
        );
    }

    private int setOption(CommandContext<FabricClientCommandSource> context) {
        String moduleName = StringArgumentType.getString(context, "module");
        String optionName = StringArgumentType.getString(context, "option");
        String rawValue = StringArgumentType.getString(context, "value");

        Module module = getModule(context);
        if (module == null) {
            return ChatUtils.sendErrorMessage("Module not found: " + moduleName, 0);
        }

        Option<?> option = getOption(context, module);
        if (option == null) {
            return ChatUtils.sendErrorMessage("Option not found: " + optionName, 0);
        }

        try {
            switch (option) {
                case OptionBoolean bool -> {
                    if (rawValue.equalsIgnoreCase("toggle")) bool.toggle();
                    else bool.setValue(Boolean.parseBoolean(rawValue));
                }
                case OptionNumber<?> number -> number.setFromDouble(Double.parseDouble(rawValue));
                case OptionMode mode -> {
                    if (!mode.getModes().contains(rawValue)) {
                        return ChatUtils.sendErrorMessage("Invalid mode: " + rawValue, 0);
                    }
                    mode.setValue(rawValue);
                }
                default -> {
                    return ChatUtils.sendErrorMessage("Unsupported option type.", 0);
                }
            }
        } catch (NumberFormatException e) {
            return ChatUtils.sendErrorMessage("Not a number: " + rawValue, 0);
        }

        return ChatUtils.sendClientMessage("Set " + module.getName() + "." + option.getName() + " to " + option.getValue(), 1);
    }

    private Module getModule(CommandContext<FabricClientCommandSource> context) {
        try {
            return CurryMod.getModuleManager().getModule(StringArgumentType.getString(context, "module"));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Option<?> getOption(CommandContext<FabricClientCommandSource> context, Module module) {
        if (module == null) return null;
        try {
            String optionName = StringArgumentType.getString(context, "option");
            return module.getOptions().stream()
                    .filter(option -> option.getName().equalsIgnoreCase(optionName))
                    .findFirst()
                    .orElse(null);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
