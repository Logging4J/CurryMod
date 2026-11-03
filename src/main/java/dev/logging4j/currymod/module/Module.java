package dev.logging4j.currymod.module;

import dev.logging4j.currymod.module.option.Option;
import dev.logging4j.currymod.module.option.options.OptionKeybind;
import dev.logging4j.currymod.util.MinecraftInterface;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.Formatting;

import java.awt.*;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public abstract class Module implements MinecraftInterface {

    private final List<Option<?>> options = new ArrayList<>();
    private final OptionKeybind keybind = new OptionKeybind(InputUtil.UNKNOWN_KEY);
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    @Setter private boolean shown;

    public Module() {
        Info info = getClass().getAnnotation(Info.class);
        this.name = info.name();
        this.description = info.description();
        this.category = info.category();
        this.enabled = info.enabled();
        this.shown = info.shown();

        addOptions(keybind);
    }

    protected void onEnable() {}

    protected void onDisable() {}

    protected void addOptions(Option<?>... options) {
        Collections.addAll(this.options, options);
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public final String getDisplayName() {
        String info = getDisplayInfo();
        return info.isBlank()
                ? name
                : name + Formatting.GRAY + " [" + Formatting.WHITE + info + Formatting.GRAY + "]";
    }

    public String getDisplayInfo() {
        return "";
    }

    protected void send(Packet<?> packet) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(packet);
        }
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Info {
        String name();
        String description();
        Category category();
        boolean enabled() default false;
        boolean shown() default true;
    }

    @Getter
    @AllArgsConstructor
    public enum Category {
        COMBAT("Combat", new Color(230, 77, 58)),
        MOVEMENT("Movement", new Color(142, 69, 174)),
        VISUAL("Visual", new Color(46, 205, 111)),
        EXPLOIT("Exploit", new Color(54, 1, 206)),
        MISC("Misc", new Color(203, 255, 2)),
        CLIENT("Client", new Color(255, 194, 0)),
        FUN("Fun", new Color(51, 152, 217));

        private final String name;
        private final Color color;
    }
}
