package net.Indyuce.mmoitems.stat.type;

import net.Indyuce.mmoitems.StatCategories;
import org.bukkit.Material;

public class DisableStat extends BooleanStat {
    public DisableStat(String id, Material material, String name, String lore, String[] types) {
        super("DISABLE_" + id, material, name, lore, null);

        setCategory(StatCategories.TOGGLES);
    }
}
