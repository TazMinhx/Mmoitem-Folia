package net.Indyuce.mmoitems.stat.component.type.builtin;

import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.DoubleModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DoubleComponentType extends ComponentType<DoubleModel, DoubleComponent> {

    /**
     * Are higher values of this component better or worse? Debuff stats
     * should set this to false, otherwise should be true by default for
     * most stats.
     */
    public boolean moreIsBetter = true;

    // TODO edit with config. if none specified, fetch from MythicLib
    public DecimalFormat format = new DecimalFormat("0.####");

    @NotNull
    @Override
    public List<String> editionUiFormat(DoubleModel model) {
        return editionUiFormat(format, model.getFormula());
    }

    public static List<String> editionUiFormat(DecimalFormat decFormat, NumericStatFormula formula) {

        // Uniform distribution
        if (formula.isUniform())
            return Collections.singletonList("Uniform: &a" + decFormat.format(formula.getMin()) + "&7 -> &a" + decFormat.format(formula.getMax()));

        String baseFormat = "&a" + decFormat.format(formula.getBase())
                + (formula.getScale() != 0 ? " &7(+&a" + decFormat.format(formula.getScale()) + "&7/Lvl)" : "");

        boolean spread = formula.getSpread() > 0, min = formula.hasMin(), max = formula.hasMax();
        if (!spread && !min && !max)
            return Collections.singletonList(baseFormat);

        // Gaussian distribution
        List<String> list = new ArrayList<>(4);
        list.add("Base Value: " + baseFormat);
        if (spread) list.add("Spread: &a" + decFormat.format(formula.getSpread()));
        if (min) list.add("Min: &a" + decFormat.format(formula.getMin()));
        if (max) list.add("Max: &a" + decFormat.format(formula.getMax()));
        return list;
    }

    @Override
    public DoubleModel initialize(@NotNull Object configObject) {
        return new DoubleModel(new NumericStatFormula(configObject));
    }

    @NotNull
    public static Builder numeric() {
        return new DoubleComponentType().new Builder();
    }

    public class Builder extends ComponentType<DoubleModel, DoubleComponent>.Builder {
        public Builder() {
            setActionLoreTags("Left click to edit this number.", "Right click to remove this option.");
            setTerminal(true);
        }

        public Builder moreIsBetter(boolean val) {
            DoubleComponentType.this.moreIsBetter = val;
            return this;
        }

        public DoubleComponentType build() {
            return (DoubleComponentType) super.build();
        }
    }
}
