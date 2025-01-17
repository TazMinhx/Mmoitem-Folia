package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;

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
    public StatComponent clone() {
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
    public void merge(NumberComponentType componentType, NumberComponent component) {
        switch (componentType.mergeMecanism) {
            case SUM:
                value += component.intValue();
                break;
            case HIGHEST:
                value = Math.max(value, component.intValue());
                break;
            case LOWEST:
                value = Math.min(value, component.intValue());
                break;
        }
    }
}
