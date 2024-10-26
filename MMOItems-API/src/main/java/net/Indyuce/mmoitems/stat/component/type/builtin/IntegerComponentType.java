package net.Indyuce.mmoitems.stat.component.type.builtin;

import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.IntegerModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.List;

// TODO merge with DoubleComponents? just add an option for whole numbers.
public class IntegerComponentType extends ComponentType<IntegerModel, IntegerComponent> {

    /**
     * Are higher values of this component better or worse? Debuff stats
     * should set this to false, otherwise should be true by default for
     * most stats.
     */
    public boolean moreIsBetter = true;

    /**
     * Should components be displayed using roman integer format.
     */
    public boolean useRoman = false;

    // TODO edit with config. if none specified, fetch from MythicLib
    public DecimalFormat format = new DecimalFormat("0.####");

    public MergeMecanism mergeMecanism = MergeMecanism.SUM;

    @NotNull
    @Override
    public List<String> editionUiFormat(IntegerModel data) {
        return DoubleComponentType.editionUiFormat(format, data.getFormula());
    }

    @Override
    public IntegerModel initialize(@NotNull Object object) {
        return new IntegerModel(new NumericStatFormula(object));
    }

    @NotNull
    public static Builder numericInt() {
        return new IntegerComponentType().new Builder();
    }

    public class Builder extends ComponentType<IntegerModel, IntegerComponent>.Builder {
        public Builder() {
            setActionLoreTags("Left click to edit this int.", "Right click to remove this option.");
            setTerminal(true);
        }

        public Builder moreIsBetter(boolean moreIsBetter) {
            IntegerComponentType.this.moreIsBetter = moreIsBetter;
            return this;
        }

        public Builder useRoman(boolean moreIsBetter) {
            IntegerComponentType.this.moreIsBetter = moreIsBetter;
            return this;
        }

        public Builder mergeMecanism(@NotNull MergeMecanism mergeMecanism) {
            IntegerComponentType.this.mergeMecanism = mergeMecanism;
            return this;
        }

        public IntegerComponentType build() {
            return (IntegerComponentType) super.build();
        }
    }

    public static enum MergeMecanism {

        HIGHEST,

        LOWEST,

        SUM,
    }
}
