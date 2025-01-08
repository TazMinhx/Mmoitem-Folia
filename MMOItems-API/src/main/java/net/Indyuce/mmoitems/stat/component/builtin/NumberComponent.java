package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.Mergeable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;

public abstract class NumberComponent extends StatComponent implements Mergeable<NumberComponentType, NumberComponent> {

    public abstract int intValue();

    public abstract double doubleValue();

    public abstract void intValue(int value);

    public abstract void doubleValue(double value);

    public abstract Number numberValue();
}
