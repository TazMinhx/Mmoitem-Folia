package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.BooleanComponentType;
import org.apache.commons.lang.NotImplementedException;

public class BooleanComponent extends StatComponent {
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
    public BooleanComponent clone() {
        return new BooleanComponent(value);
    }

    public void mergeWith(BooleanComponentType.MergeMethod mergeMethod, BooleanComponent extra) {
        switch (mergeMethod) {
            case OR:
                value |= extra.value;
                break;
            case AND:
                value &= extra.value;
                break;
            case XOR:
                value ^= extra.value;
                break;
            default:
                throw new NotImplementedException();
        }
    }
}
