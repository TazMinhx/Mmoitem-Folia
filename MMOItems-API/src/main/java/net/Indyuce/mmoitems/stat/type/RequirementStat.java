package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;

/**
 * Mostly used by external plugins to implement custom level
 * requirements like Heroes secondary hero level reqs or
 * AuraSkills/MMOCore for profession levels.
 *
 * @author Jules
 */
public abstract class RequirementStat extends IntegerStat implements ItemRestriction, GemStoneStat {
    public RequirementStat(String idKey, Material mat, String nameKey, String lore) {
        super("REQUIRED_" + idKey, new String[]{"!block", "all"});

        setComponentType(NumberComponentType.integer()
                .mergeMethod(NumberComponentType.MergeMecanism.HIGHEST)
                .moreIsBetter(false)
                .name("Required " + nameKey)
                .icon(mat)
                .trimdesc(lore)
                .build());
    }

    // small fuckup
    @Deprecated(forRemoval = false)
    @BackwardsCompatibility(version = "unknown")
    public RequirementStat(boolean ignored, String idKey, Material mat, String nameKey, String lore) {
        super(idKey, mat, "Required " + nameKey, lore, new String[]{"!block", "all"});

        setComponentType(NumberComponentType.integer()
                .mergeMethod(NumberComponentType.MergeMecanism.HIGHEST)
                .moreIsBetter(false)
                .name(nameKey)
                .icon(mat)
                .trimdesc(lore)
                .build());
    }

    @Deprecated
    public RequirementStat(String idKey, Material mat, String nameKey, String[] lore) {
        this(idKey, mat, nameKey, MMOUtils.append(lore));
    }
}
