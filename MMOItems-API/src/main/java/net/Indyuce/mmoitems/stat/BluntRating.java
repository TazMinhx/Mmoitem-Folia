package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;

public class BluntRating extends DoubleStat {
    public BluntRating() {
        super("BLUNT_RATING", null);

        setComponentType(NumberComponentType.decimal()
                .weaponBaseStat()
                .icon(Material.BRICK)
                .name("Blunt Rating")
                .trimdesc("The force of the blunt attack. If set to 50%, enemies hit by the attack will take 50% of the initial damage. This stat only applies to Blunt weapons, like hammers or gauntlets.")
                .build());
    }
}
