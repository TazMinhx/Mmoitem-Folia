package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;

@HasCategory(cat = "vanilla_attribute")
public class AttackSpeed extends DoubleStat {
    public AttackSpeed() {
        super("ATTACK_SPEED", null);

        setComponentType(NumberComponentType.decimal()
                .attribute(Attribute.GENERIC_ATTACK_SPEED)
                .attackWeaponStat()
                //.setKey("ATTACK_SPEED")
                .icon(Material.LIGHT_GRAY_DYE)
                .name("Attack Speed")
                .trimDescription("The speed at which you may attack with your weapon, in atks/sec.")
                .build());
    }
}
