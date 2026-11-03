package dev.logging4j.currymod.module.option;

import dev.logging4j.currymod.util.MinecraftInterface;
import lombok.Getter;

import java.util.function.Consumer;

@Getter
public abstract class Option<T> implements MinecraftInterface {

    private final String name;
    private final T defaultValue;
    private final Consumer<T> onUpdate;
    private T value;

    public Option(String name, T defaultValue) {
        this(name, defaultValue, null);
    }

    public Option(String name, T defaultValue, Consumer<T> onUpdate) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
        this.onUpdate = onUpdate;
    }

    public void setValue(T value) {
        if (isValid(value)) {
            this.value = value;
        }
        update();
    }

    public void update() {
        if (onUpdate != null && !nullCheck()) {
            onUpdate.accept(value);
        }
    }

    protected abstract boolean isValid(T value);
}
