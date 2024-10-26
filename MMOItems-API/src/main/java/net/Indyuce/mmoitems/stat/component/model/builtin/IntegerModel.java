package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;

public class IntegerModel implements Model<IntegerComponent> {
    private final NumericStatFormula formula;

    public IntegerModel(NumericStatFormula formula) {
        this.formula = formula;
    }

    public NumericStatFormula getFormula() {
        return formula;
    }

    @Override
    public IntegerComponent randomizeComponent(MMOItemBuilder builder) {
        // TODO add rule for round/ceil/floor?
        // TODO make this function require a componentType as argument. cannot save it inside of models/components!
        return new IntegerComponent((int) Math.round(formula.calculate(builder.getLevel())));
    }
}
