package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;

@HasCategory(cat = "soulbound")
public class SoulboundLevel extends DoubleStat {
    public SoulboundLevel() {
        super("SOULBOUND_LEVEL", new String[]{"consumable"});

        setComponentType(NumberComponentType.integer()
                .useRoman(true)
                .icon(Material.ENDER_EYE)
                .name("Soulbound Level")
                .trimDescription("Soulbound items cannot be used by any player apart from their soul owner. The soulbound level determines how much damage players will take if they try to use an item that they don't own. Players also need to have a consumable with a soulbound level that matches that of the soulbound they're trying to break.")
                .build());
    }
}
