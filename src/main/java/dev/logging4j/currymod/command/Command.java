package dev.logging4j.currymod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.Module;
import dev.logging4j.currymod.util.ChatUtils;
import dev.logging4j.currymod.util.MinecraftInterface;
import lombok.Getter;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Getter
public abstract class Command implements MinecraftInterface {

    private final String name;
    private final String usage;

    public Command() {
        Info info = getClass().getAnnotation(Info.class);
        this.name = info.name();
        this.usage = info.usage();
    }

    public abstract void register(CommandDispatcher<FabricClientCommandSource> dispatcher);

    protected int sendUsageInstructions() {
        return ChatUtils.sendErrorMessage("Usage: " + CurryMod.getCommandManager().getPrefix() + usage, 0);
    }

    protected static SuggestionProvider<FabricClientCommandSource> suggestModules() {
        return (context, builder) -> {
            String input = builder.getRemaining().toLowerCase();
            CurryMod.getModuleManager().getModules().stream()
                    .map(Module::getName)
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .forEach(builder::suggest);
            return builder.buildFuture();
        };
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Info {
        String name();
        String usage();
    }
}
