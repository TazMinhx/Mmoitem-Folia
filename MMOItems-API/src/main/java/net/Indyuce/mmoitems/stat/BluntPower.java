package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;

public class BluntPower extends DoubleStat {
    public BluntPower() {
        super("BLUNT_POWER", null);

        setComponentType(NumberComponentType.decimal()
                .weaponBaseStat()
                .icon(Material.IRON_AXE)
                .name("Blunt Power")
                .trimdesc("The radius of the AoE attack. If set to 2.0, enemies within 2 blocks around your target will take damage. &9This stat only applies to Blunt weapons, like hammers or gauntlets.")
                .build());
    }
}
