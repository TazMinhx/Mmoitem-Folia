package net.Indyuce.mmoitems.stat.block;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;

@HasCategory(cat = "blocks")
public class MinXP extends IntegerStat {
    public MinXP() {
        super("MIN_XP", Material.EXPERIENCE_BOTTLE, "Minimum XP",  "The minimum xp you will receive for breaking this custom block." , new String[] { "block" });
    }
}
