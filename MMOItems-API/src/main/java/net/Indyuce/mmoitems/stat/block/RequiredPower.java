package net.Indyuce.mmoitems.stat.block;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;

@HasCategory(cat = "blocks")
public class RequiredPower extends IntegerStat {
    public RequiredPower() {
        super("REQUIRED_POWER", Material.IRON_PICKAXE, "Required Pickaxe Power", "The pickaxe power needed to break this custom block.", new String[]{"block"});
    }
}
