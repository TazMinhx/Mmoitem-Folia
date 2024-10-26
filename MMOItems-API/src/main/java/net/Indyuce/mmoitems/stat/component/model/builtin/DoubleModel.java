package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.TerminalComponentException;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DoubleModel implements Model<DoubleComponent> {
    private final NumericStatFormula formula;
    // TODO add string expression

    public DoubleModel(NumericStatFormula formula) {
        this.formula = formula;
    }

    public NumericStatFormula getFormula() {
        return formula;
    }

    @Override
    public DoubleComponent randomizeComponent(MMOItemBuilder builder) {
        return new DoubleComponent(formula.calculate(builder.getLevel()));
    }
}
