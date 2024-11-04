package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.stat.component.Mergeable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.DoubleComponentType;

public class DoubleComponent extends StatComponent implements Mergeable<DoubleComponentType, DoubleComponent> {
    private double value;

    public DoubleComponent(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public void merge(DoubleComponentType componentType, DoubleComponent component) {
        switch (componentType.mergeMecanism) {
            case SUM:
                value += component.value;
                break;
            case HIGHEST:
                value = Math.max(value, component.value);
                break;
            case LOWEST:
                value = Math.min(value, component.value);
                break;
        }
    }
}
