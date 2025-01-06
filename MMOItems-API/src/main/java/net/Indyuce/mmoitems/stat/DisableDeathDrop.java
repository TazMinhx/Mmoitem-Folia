package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;

@HasCategory(cat = "toggles")
public class DisableDeathDrop extends BooleanStat {
    public DisableDeathDrop() {
        super("DISABLE_DEATH_DROP", Material.BONE, "Disable Drop On Death",
                "Enable this option to prevent this item from dropping from a player inventory while dying.",
                new String[0]);
    }
}
