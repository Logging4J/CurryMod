package dev.logging4j.currymod.module.option.options;

import dev.logging4j.currymod.module.option.Option;
import net.minecraft.client.util.InputUtil;

public class OptionKeybind extends Option<InputUtil.Key> {

    public OptionKeybind(InputUtil.Key defaultValue) {
        super("Key", defaultValue);
    }

    @Override
    protected boolean isValid(InputUtil.Key value) {
        return value != null;
    }
}
