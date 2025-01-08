package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;

@HasCategory(cat = "consumables")
public class MaxConsume extends IntegerStat {
    public MaxConsume() {
        super("MAX_CONSUME", Material.BLAZE_POWDER, "Max Consume",
                "The maximum amount of times the item can be used before item desintegrating.",
                new String[]{"consumable"});
    }
}
