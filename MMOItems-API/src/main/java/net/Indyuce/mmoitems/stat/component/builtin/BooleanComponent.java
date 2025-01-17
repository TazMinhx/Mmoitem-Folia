package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.stat.component.Mergeable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.BooleanComponentType;

public class BooleanComponent extends StatComponent implements Mergeable<BooleanComponentType, BooleanComponent> {
    private boolean value;

    public BooleanComponent(boolean value) {
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    @Override
    public boolean isEmpty() {
        return !value;
    }

    @Override
    public StatComponent clone() {
        return new BooleanComponent(value);
    }

    @Override
    public void merge(BooleanComponentType componentType, BooleanComponent component) {
        switch (componentType.mergeMecanism) {
            case OR:
                value |= component.value;
                break;
            case AND:
                value &= component.value;
                break;
            case XOR:
                value ^= component.value;
                break;
        }
    }
}
