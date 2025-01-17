package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;

@HasCategory(cat = "rarity")
public class ItemTierStat extends StringStat implements GemStoneStat {
    public ItemTierStat() {
        super("TIER", null);

        setComponentType(StringComponentType.itemTier()
                .icon(Material.DIAMOND)
                .name("Item Tier")
                .trimdesc("The tier defines how rare your item is and what item is dropped when your item is deconstructed. Tiers can be edited in the 'tiers.yml' config file.")
                .build()
        );
    }
}
