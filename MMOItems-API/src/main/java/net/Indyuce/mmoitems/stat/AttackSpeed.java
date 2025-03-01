package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;

@HasCategory(cat = "vanilla_attribute")
public class AttackSpeed extends DoubleStat {
    public AttackSpeed() {
        super("ATTACK_SPEED", null);

        setComponentType(NumberComponentType.decimal()
                //.attribute(Attributes.ATTACK_SPEED)
                .weaponBaseStat()
                .icon(Material.LIGHT_GRAY_DYE)
                .name("Attack Speed")
                .trimdesc("The speed at which you may attack with your weapon, in atks/sec.")
                .build());
    }
}
