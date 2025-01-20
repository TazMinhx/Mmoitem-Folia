package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import org.apache.commons.lang.NotImplementedException;
import org.jetbrains.annotations.Nullable;

public class DoubleComponent extends NumberComponent {
    private double value;

    public DoubleComponent(double value) {
        this.value = value;
    }

    @Override
    public double doubleValue() {
        return value;
    }

    @Override
    public int intValue() {
        // Should never be called
        return (int) value;
    }

    @Override
    public boolean isEmpty() {
        return value == 0;
    }

    @Override
    public DoubleComponent clone() {
        return new DoubleComponent(value);
    }

    @Override
    public void doubleValue(double value) {
        this.value = value;
    }

    @Override
    public void intValue(int value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public Number numberValue() {
        return value;
    }

    @Override
    public void mergeWith(NumberComponentType.MergeMethod mergeMethod, NumberComponent extra) {
        switch (mergeMethod) {
            case SUM:
                value += extra.doubleValue();
                return;
            case HIGHEST:
                value = Math.max(value, extra.doubleValue());
                return;
            case LOWEST:
                value = Math.min(value, extra.doubleValue());
                return;
            case GEOMETRIC_MEAN:
                value = Math.sqrt(value * value + extra.doubleValue() * extra.doubleValue());
                return;
            default:
                throw new NotImplementedException();
        }
    }

    public static double getValue(@Nullable DoubleComponent component) {
        return component == null ? 0 : component.value;
    }

    @Nullable
    public static DoubleComponent from(double value) {
        return value == 0 ? null : new DoubleComponent(value);
    }
}
