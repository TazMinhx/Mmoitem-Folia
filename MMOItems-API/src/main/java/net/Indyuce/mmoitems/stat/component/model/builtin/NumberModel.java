package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;

public class NumberModel implements Model<NumberComponent> {
    private final NumericStatFormula formula;
    // TODO add string expression

    public NumberModel(NumericStatFormula formula) {
        this.formula = formula;
    }

    public NumericStatFormula getFormula() {
        return formula;
    }

    public NumberComponent randomize(NumberComponentType componentType, MMOItemBuilder builder) {
        if (componentType.integerValue) return new IntegerComponent((int) formula.calculate(builder.getLevel()));
        return new DoubleComponent(formula.calculate(builder.getLevel()));
    }
}
