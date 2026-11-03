package dev.logging4j.currymod.module.option.options;

import dev.logging4j.currymod.CurryMod;
import dev.logging4j.currymod.module.modules.client.Colors;
import dev.logging4j.currymod.module.option.Option;
import lombok.Getter;

import java.awt.*;

public class OptionColor extends Option<Color> {

    @Getter private final boolean syncable;
    @Getter private boolean synced;

    public OptionColor(String name, Color defaultValue) {
        this(name, defaultValue, true);
    }

    public OptionColor(String name, Color defaultValue, boolean syncable) {
        super(name, defaultValue);
        this.syncable = syncable;
    }

    @Override
    public Color getValue() {
        if (synced && CurryMod.getModuleManager() != null) {
            return CurryMod.getModuleManager().getModule(Colors.class).getClientColor().getValue();
        }
        return super.getValue();
    }

    public Color getOwnValue() {
        return super.getValue();
    }

    public void setSynced(boolean synced) {
        if (!syncable || this.synced == synced) return;

        if (!synced) {
            setValue(getValue());
        }
        this.synced = synced;
        update();
    }

    @Override
    protected boolean isValid(Color value) {
        return value != null;
    }
}
