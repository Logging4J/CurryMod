package dev.logging4j.currymod.module.option.options;

import dev.logging4j.currymod.module.option.Option;
import lombok.Getter;

import java.util.List;
import java.util.function.Consumer;

@Getter
public class OptionMode extends Option<String> {

    private final List<String> modes;

    public OptionMode(String name, String defaultValue, String... modes) {
        this(name, defaultValue, null, modes);
    }

    public OptionMode(String name, String defaultValue, Consumer<String> update, String... modes) {
        super(name, defaultValue, update);
        this.modes = List.of(modes);
    }

    public void cycle(int step) {
        int index = Math.floorMod(modes.indexOf(getValue()) + step, modes.size());
        setValue(modes.get(index));
    }

    @Override
    protected boolean isValid(String value) {
        return modes.contains(value);
    }
}
