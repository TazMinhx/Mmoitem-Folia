package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

/**
 * Mostly used by external plugins to implement custom level
 * requirements like Heroes secondary hero level reqs or
 * AuraSkills/MMOCore for profession levels.
 *
 * @author Jules
 */
public abstract class RequirementStat extends IntegerStat implements Previewable<NumericStatFormula, DoubleData>, ItemRestriction, GemStoneStat {
    public RequirementStat(String idKey, Material mat, String nameKey, String lore) {
        super("REQUIRED_" + idKey, new String[]{"!block", "all"});

        setComponentType(NumberComponentType.integer()
                .moreIsBetter(false)
                .name("Required " + nameKey)
                .icon(mat)
                .trimDescription(lore)
                .build());
    }

    // small fuckup
    @Deprecated(forRemoval = false)
    @BackwardsCompatibility(version = "unknown")
    public RequirementStat(boolean ignored, String idKey, Material mat, String nameKey, String lore) {
        super(idKey, mat, "Required " + nameKey, lore, new String[]{"!block", "all"});

        setComponentType(NumberComponentType.integer()
                .moreIsBetter(false)
                .name(nameKey)
                .icon(mat)
                .trimDescription(lore)
                .build());
    }

    @Deprecated
    public RequirementStat(String idKey, Material mat, String nameKey, String[] lore) {
        this(idKey, mat, nameKey, MMOUtils.append(lore));
    }

    @Override
    public void whenPreviewed(@NotNull ItemStackBuilder item, @NotNull DoubleData currentData, @NotNull NumericStatFormula templateData) throws IllegalArgumentException {
        // TODO

        final boolean handleNegativeStats = true;

        // Get Value
        double techMinimum = templateData.calculate(0, NumericStatFormula.FormulaInputType.LOWER_BOUND);
        double techMaximum = templateData.calculate(0, NumericStatFormula.FormulaInputType.UPPER_BOUND);

        // Cancel if it its NEGATIVE and this doesn't support negative stats.
        if (techMaximum < 0 && !handleNegativeStats) return;

        if (techMinimum < 0 && !handleNegativeStats) techMinimum = 0;
        if (techMinimum < templateData.getBase() - templateData.getMaxSpread())
            techMinimum = templateData.getBase() - templateData.getMaxSpread();
        if (techMaximum > templateData.getBase() + templateData.getMaxSpread())
            techMaximum = templateData.getBase() + templateData.getMaxSpread();

        // Add NBT Path
        item.addItemTag(getAppliedNBT(currentData));

        // Display if not ZERO
        if (techMinimum != 0 || techMaximum != 0) {
            final String builtRange = DoubleStat.formatPath(getPath(), getGeneralStatFormat(), false, false, Math.floor(techMinimum), Math.floor(techMaximum));
            item.getLore().insert(getPath(), builtRange);
        }
    }
}
