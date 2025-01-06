package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;

@HasCategory(cat = "consumables")
public class RepairReference extends StringStat implements GemStoneStat {
    public RepairReference() {
        super("REPAIR_TYPE", Material.ANVIL, "Repair Reference",
                "A repair consumable may only be used onto an item with the same repair reference.",
                null);
    }
}
