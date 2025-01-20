package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import org.jetbrains.annotations.Nullable;

public class IntegerComponent extends NumberComponent {
    private int value;

    public IntegerComponent(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public int intValue() {
        return value;
    }

    @Override
    public double doubleValue() {
        // Should not be called
        return value;
    }

    @Override
    public boolean isEmpty() {
        return value == 0;
    }

    @Override
    public IntegerComponent clone() {
        return new IntegerComponent(value);
    }

    @Override
    public void intValue(int value) {
        this.value = value;
    }

    @Override
    public void doubleValue(double value) {
        // Should not be called
        this.value = (int) value;
    }

    @Override
    public Number numberValue() {
        return value;
    }

    @Override
    public void mergeWith(NumberComponentType.MergeMethod mergeMethod, NumberComponent extra) {
        switch (mergeMethod) {
            case SUM:
                value += extra.intValue();
                return;
            case HIGHEST:
                value = Math.max(value, extra.intValue());
                return;
            case LOWEST:
                value = Math.min(value, extra.intValue());
                return;
            case GEOMETRIC_MEAN:
                value = (int) Math.round(Math.sqrt(value * value + extra.intValue() * extra.intValue()));
                return;
            default:
                throw new RuntimeException("Merge method not implemented");
        }
    }

    public static int getValue(@Nullable IntegerComponent component) {
        return component == null ? 0 : component.value;
    }

    @Nullable
    public static IntegerComponent from(int value) {
        return value == 0 ? null : new IntegerComponent(value);
    }
}
