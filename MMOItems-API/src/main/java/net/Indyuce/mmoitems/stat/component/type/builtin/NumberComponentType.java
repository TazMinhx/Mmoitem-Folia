package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonPrimitive;
import io.lumine.mythic.lib.util.annotation.NotUsed;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.NumberModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.apache.commons.lang.Validate;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;

public class NumberComponentType extends ComponentType<NumberModel, NumberComponent> {

    /**
     * Are higher values of this component better or worse? Debuff stats
     * should set this to false, otherwise should be true by default for
     * most stats.
     */
    public boolean moreIsBetter = true;

    public boolean loreDisplayPlus = true;

    /**
     * Does this component support negative stat values?
     */
    @NotUsed
    public boolean negativeValues = true;

    public double multiplyConstant = 1;

    /**
     * By default, zero values will be saved as 'null' in the item
     * configuration section, which means the (key, value) of the
     * corresponding stat or component will just be deleted
     * to increase clarity for the user.
     * <p>
     * However, some double components actually need to save zero
     * values, like ability modifiers which have non-zero default values.
     * Otherwise, this prevents the overriding of ability modifiers.
     */
    public boolean keepZeroValues = false;

    /**
     * @see IntegerComponent
     * @see DoubleComponent
     * @see NumberComponent
     */
    public boolean integerValue;

    /**
     * Should components be displayed using roman integer format.
     */
    public boolean useRoman = false;

    // TODO edit with config. if none specified, fetch from MythicLib
    public DecimalFormat decFormat = new DecimalFormat("0.####");

    public MergeMethod mergeMethod = MergeMethod.SUM;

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

    public boolean isAttackWeapon() {
        return attackWeaponStat;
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

    public boolean isInteger() {
        return integerValue;
    }

    @Override
    public Object inputToConfig(@NotNull String playerInput) {
        return new NumericStatFormula(playerInput).toBukkitConfigurationObject(keepZeroValues);
    }

    @NotNull
    @Override
    public NumberComponent fromJson(@NotNull JsonElement json) {
        return integerValue ? new IntegerComponent(json.getAsInt()) : new DoubleComponent(json.getAsDouble());
    }

    @Override
    public void displayInEditor(LoreWrapper lore, NumberModel model) {
        NumericStatFormula formula = model.getFormula();

        // Uniform distribution
        if (formula.isUniform()) {
            lore.append("&a" + decFormat.format(formula.getMin()) + "&7 -> &a" + decFormat.format(formula.getMax()));
            return;
        }

        String baseFormat = "&a" + decFormat.format(formula.getBase()) + (formula.getScale() != 0 ? " &7(+&a" + decFormat.format(formula.getScale()) + "&7/Lvl)" : "");

        boolean spread = formula.getSpread() > 0, min = formula.hasMin(), max = formula.hasMax();
        if (!spread && !min && !max) {
            lore.append(baseFormat);
            return;
        }

        // Gaussian distribution
        lore.releaseBuffer();
        lore.append("Base Value: " + baseFormat);
        if (spread) lore.append("Spread: &a" + decFormat.format(formula.getSpread() * 100) + "%");
        if (min) lore.append("Min: &a" + decFormat.format(formula.getMin()));
        if (max) lore.append("Max: &a" + decFormat.format(formula.getMax()));
    }

    @Override
    public NumberModel fromConfig(@NotNull Object configObject) {
        return new NumberModel(new NumericStatFormula(configObject));
    }

    @Override
    public NumberComponent generateEmptyComponent() {
        return integerValue ? new IntegerComponent(0) : new DoubleComponent(0);
    }

    @Override
    public JsonElement toJson(@NotNull NumberComponent component) {
        // TODO rules to keep 0, negative etc.
        return new JsonPrimitive(component.numberValue());
    }

    @Override
    public NumberComponent randomize(NumberModel model, MMOItemBuilder builder) {
        return model.randomize(this, builder);
    }

    //region Merging

    @Override
    public void mergeComponents(@NotNull NumberComponent base, @NotNull NumberComponent extra) {
        base.mergeWith(mergeMethod, extra);
    }

    public static enum MergeMethod {

        /**
         * Used for numeric (level, profession, exp...) requirements.
         * Sum could work too but this one makes the most sense
         * <p>
         * TODO fix config option 'stat-merging.additive-levels'
         */
        HIGHEST,

        /**
         * Not used atm
         */
        LOWEST,

        /**
         * Used for all numeric stats
         */
        SUM,

        GEOMETRIC_MEAN,
    }

    //endregion

    //region Build

    @NotNull
    public static Builder integer() {
        return new NumberComponentType().new Builder().integer();
    }

    @NotNull
    public static Builder decimal() {
        return new NumberComponentType().new Builder();
    }

    public class Builder extends ComponentType<NumberModel, NumberComponent>.Builder {
        Builder() {
            actionLoreTags("Left click to edit this number.", "Right click to remove this option.");
            terminal(true);
            inputable(true);
        }

        public Builder mergeMethod(@NotNull MergeMethod mergeMethod) {
            Validate.notNull(mergeMethod, "Merge method cannot be null");

            NumberComponentType.this.mergeMethod = mergeMethod;
            return this;
        }

        public Builder attribute(@Nullable Attribute attribute) {
            NumberComponentType.this.attribute = attribute;
            return this;
        }

        public Builder moreIsBetter(boolean moreIsBetter) {
            NumberComponentType.this.moreIsBetter = moreIsBetter;
            return this;
        }

        public Builder loreDisplayPlus(boolean loreDisplayPlus) {
            NumberComponentType.this.loreDisplayPlus = loreDisplayPlus;
            return this;
        }

        public Builder integer() {
            NumberComponentType.this.integerValue = true;
            return this;
        }

        public Builder multiplyWhenDisplayed(double multiplyConstant) {
            NumberComponentType.this.multiplyConstant = multiplyConstant;
            return this;
        }

        public Builder keepZeroValues(boolean keepZeroValues) {
            NumberComponentType.this.keepZeroValues = keepZeroValues;
            return this;
        }

        public Builder useRoman(boolean useRoman) {
            Validate.isTrue(integerValue, "Roman display is only available with integer stats");
            NumberComponentType.this.useRoman = useRoman;
            return this;
        }

        public Builder attackWeaponStat() {
            Validate.notNull(attribute, "Attribute must be set for attack weapon stats");
            NumberComponentType.this.attackWeaponStat = true;
            return this;
        }

        public NumberComponentType build() {
            return (NumberComponentType) super.build();
        }
    }
    //endregion
}
