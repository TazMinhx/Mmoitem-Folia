package net.Indyuce.mmoitems.stat.block;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;

@HasCategory(cat = "blocks")
public class MaxXP extends IntegerStat {
    public MaxXP() {
        super("MAX_XP", Material.EXPERIENCE_BOTTLE, "Maximum XP", "The maximum xp you will receive for breaking this custom block.", new String[]{"block"});
    }
}