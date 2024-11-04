package net.Indyuce.mmoitems.stat.component.type.builtin;

import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.DoubleModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.apache.commons.lang3.Validate;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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

    private Attribute attribute;

    /**
     * Attack damage and attack speed must have offsets applied onto values
     * shown in the item lore because players have base attack speed of 4
     * and base attack damage of 1, not indicated by vanilla tooltips,
     * most likely to avoid confusing the player.
     * <p>
     * Only these two attributes have such behaviour, others are fine.
     */
    private boolean attackWeaponStat;

    /**
     * Proper stats should not transfer to items on gemstone application.
     */
    private boolean transferWithGemstones;

    public boolean integerValue;

    /**
     * Should components be displayed using roman integer format.
     */
    public boolean useRoman = false;

    // TODO edit with config. if none specified, fetch from MythicLib
    public DecimalFormat decFormat = new DecimalFormat("0.####");

    public DoubleComponentType.MergeMecanism mergeMecanism = DoubleComponentType.MergeMecanism.SUM;

    public boolean isAttackWeapon() {
        return attackWeaponStat;
    }

    public boolean transfersFromGemstones() {
        return transferWithGemstones;
    }

    /**
     * Since the default attack speed is 4, holding a 2 atk speed
     * weapon actually LOWERS the player's attack speed. When a weapon
     * has 2 atk speed, it actually applies a modifier with value -2.
     * The difference between the 'apparent stat value' and the 'modifier
     * value' is equal to the player's base attribute value.
     * <p>
     * This method used to return a constant but now requires a player
     * as parameter because the offset depends on the player's base
     * attribute value.
     * <p>
     * Before MI 6.7, MI used to consider that the base attribute value
     * was equal to the DEFAULT attribute value which is not always the case.
     * This generated issues when MMOCore changed the player's base attribute
     * value to non default values.
     *
     * @return Offset that needs to be substract from the apparent stat value
     */
    public double getWeaponOffset(@NotNull Player player) {
        Validate.isTrue(attackWeaponStat, "Not an attack-weapon stat");
        return player.getAttribute(attribute).getBaseValue();
    }

    @NotNull
    @Override
    public List<String> editionUiFormat(DoubleModel model) {
        NumericStatFormula formula = model.getFormula();

        // Uniform distribution
        if (formula.isUniform())
            return Collections.singletonList("Uniform: &a" + decFormat.format(formula.getMin()) + "&7 -> &a" + decFormat.format(formula.getMax()));

        String baseFormat = "&a" + decFormat.format(formula.getBase()) + (formula.getScale() != 0 ? " &7(+&a" + decFormat.format(formula.getScale()) + "&7/Lvl)" : "");

        boolean spread = formula.getSpread() > 0, min = formula.hasMin(), max = formula.hasMax();
        if (!spread && !min && !max) return Collections.singletonList(baseFormat);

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
    public static Builder numericInt() {
        return new DoubleComponentType().new Builder().integer();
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

        public Builder attribute(@Nullable Attribute attribute) {
            DoubleComponentType.this.attribute = attribute;
            return this;
        }

        public Builder moreIsBetter(boolean val) {
            DoubleComponentType.this.moreIsBetter = val;
            return this;
        }

        public Builder transferWithGemstones(boolean val) {
            DoubleComponentType.this.transferWithGemstones = val;
            return this;
        }

        public Builder integer() {
            DoubleComponentType.this.integerValue = true;
            return this;
        }

        public Builder useRoman() {
            Validate.isTrue(integerValue, "Roman display is only available with integer stats");
            DoubleComponentType.this.useRoman = true;
            return this;
        }

        public Builder attackWeaponStat() {
            Validate.notNull(attribute, "Attribute must be set for attack weapon stats");
            DoubleComponentType.this.attackWeaponStat = true;
            return this;
        }

        public DoubleComponentType build() {
            return (DoubleComponentType) super.build();
        }
    }

    public static enum MergeMecanism {

        HIGHEST,

        LOWEST,

        SUM,
    }
}
