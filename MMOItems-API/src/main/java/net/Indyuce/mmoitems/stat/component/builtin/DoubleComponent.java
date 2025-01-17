package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;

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
    public StatComponent clone() {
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
    public void merge(NumberComponentType componentType, NumberComponent component) {
        switch (componentType.mergeMecanism) {
            case SUM:
                value += component.doubleValue();
                break;
            case HIGHEST:
                value = Math.max(value, component.doubleValue());
                break;
            case LOWEST:
                value = Math.min(value, component.doubleValue());
                break;
        }
    }
}
