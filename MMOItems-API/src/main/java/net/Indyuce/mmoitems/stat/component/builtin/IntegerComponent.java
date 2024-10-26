package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.stat.component.Mergeable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.IntegerComponentType;

public class IntegerComponent extends StatComponent implements Mergeable<IntegerComponentType, IntegerComponent> {
    private int value;

    public IntegerComponent(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public void merge(IntegerComponentType componentType, IntegerComponent component) {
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
