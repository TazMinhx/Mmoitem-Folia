package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.stat.type.StringStat;
import net.Indyuce.mmoitems.util.HintedString;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

/**
 * Defines how gem stats will scale when the item they are put on upgrades.
 */
@HasCategory(cat = "gem_stones")
public class GemUpgradeScaling extends StringStat implements GemStoneStat {
    public static final HintedString
            NEVER = new HintedString("NEVER", "Gem stats are never scaled by upgrading the item."),
            HISTORIC = new HintedString("HISTORIC", "Gem stats instantly upgrade to the current item level, and subsequently thereafter."),
            SUBSEQUENT = new HintedString("SUBSEQUENT", "Gem stats scale by upgrading the item, but only after putting the gem in.");

    /**
     * Can't be final as it is a plugin configuration option
     */
    public static String defaultValue = SUBSEQUENT.getId();

    public GemUpgradeScaling() {
        super("GEM_UPGRADE_SCALING", new String[]{"gem_stone"});

        setComponentType(StringComponentType.withChoices(SUBSEQUENT, NEVER, HISTORIC)
                .icon(Material.LIME_DYE)
                .name("Gem Upgrade Scaling")
                .trimDescription("Gem stones add their stats to items, but you may also upgrade your items via crafting stations or consumables.\n\u00a76Should this gem stone stats be affected by upgrading?")
                .build());
    }

    @NotNull
    @Override
    public StringData getClearStatData() {
        return new StringData(defaultValue);
    }
}
