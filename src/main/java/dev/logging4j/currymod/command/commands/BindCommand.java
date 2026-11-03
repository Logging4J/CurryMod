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
import net.minecraft.client.util.InputUtil;

@Command.Info(name = "bind", usage = "bind <module> <key>")
public class BindCommand extends Command {

    private static final String[] KEY_NAMES = {
            "unknown", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e",
            "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u",
            "v", "w", "x", "y", "z", "f1", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10", "f11",
            "f12", "f13", "f14", "f15", "f16", "f17", "f18", "f19", "f20", "f21", "f22", "f23", "f24", "f25", "num.lock", "keypad.0",
            "keypad.1", "keypad.2", "keypad.3", "keypad.4", "keypad.5", "keypad.6", "keypad.7",
            "keypad.8", "keypad.9", "keypad.add", "keypad.decimal", "keypad.enter", "keypad.equal", "keypad.multiply", "keypad.divide",
            "keypad.subtract", "down", "left", "right", "up", "apostrophe", "backslash", "comma",
            "equal", "grave.accent", "left.bracket", "minus", "period", "right.bracket", "semicolon", "slash",
            "space", "tab", "left.alt", "left.control", "left.shift", "left.win", "right.alt", "right.control",
            "right.shift", "right.win", "enter", "escape", "backspace", "delete", "end", "home",
            "insert", "page.down", "page.up", "caps.lock", "pause", "scroll.lock", "menu", "print.screen",
            "world.1", "world.2"
    };

    @Override
    public void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal(getName())
                .executes(context -> sendUsageInstructions())
                .then(ClientCommandManager.argument("module", StringArgumentType.string())
                        .suggests(suggestModules())
                        .then(ClientCommandManager.argument("key", StringArgumentType.string())
                                .suggests((context, builder) -> {
                                    String input = builder.getRemaining().toLowerCase();
                                    for (String key : KEY_NAMES) {
                                        if (key.startsWith(input)) builder.suggest(key);
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(this::bind)
                        )
                )
        );
    }

    private int bind(CommandContext<FabricClientCommandSource> context) {
        String moduleName = StringArgumentType.getString(context, "module");
        Module module = CurryMod.getModuleManager().getModule(moduleName);
        if (module == null) {
            return ChatUtils.sendErrorMessage("Module not found: " + moduleName, 0);
        }

        InputUtil.Key key;
        try {
            key = InputUtil.fromTranslationKey("key.keyboard." + StringArgumentType.getString(context, "key"));
        } catch (IllegalArgumentException e) {
            return ChatUtils.sendErrorMessage("Unknown key: " + StringArgumentType.getString(context, "key"), 0);
        }

        module.getKeybind().setValue(key);
        return ChatUtils.sendClientMessage(module.getName() + " bound to " + key.getLocalizedText().getString(), 1);
    }
}
