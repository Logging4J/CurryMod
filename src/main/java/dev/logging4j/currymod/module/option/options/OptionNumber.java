package dev.logging4j.currymod.module.option.options;

import dev.logging4j.currymod.module.option.Option;
import lombok.Getter;

import java.util.function.Consumer;

@Getter
public class OptionNumber<T extends Number> extends Option<T> {

    private final T min, max, increment;

    public OptionNumber(String name, T defaultValue, T min, T max, T increment) {
        this(name, defaultValue, min, max, increment, null);
    }

    public OptionNumber(String name, T defaultValue, T min, T max, T increment, Consumer<T> update) {
        super(name, defaultValue, update);
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    @Override
    protected boolean isValid(T value) {
        if (value == null) return false;

        double val = value.doubleValue();
        return val >= min.doubleValue() && val <= max.doubleValue();
    }

    @SuppressWarnings("unchecked")
    public void setFromDouble(double value) {
        Number converted = switch (getDefaultValue()) {
            case Integer ignored -> (int) Math.round(value);
            case Float ignored -> (float) value;
            default -> value;
        };
        setValue((T) converted);
    }
}
