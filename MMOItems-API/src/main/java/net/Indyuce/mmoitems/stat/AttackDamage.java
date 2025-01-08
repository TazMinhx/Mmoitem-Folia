package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;

@HasCategory(cat = "vanilla_attribute")
public class AttackDamage extends DoubleStat {
    public AttackDamage() {
        super("ATTACK_DAMAGE", null);

        setComponentType(NumberComponentType.decimal()
                .attribute(Attribute.GENERIC_ATTACK_DAMAGE)
                .attackWeaponStat()
                //.setKey("ATTACK_DAMAGE")
                .icon(Material.IRON_SWORD)
                .name("Attack Damage")
                .trimDescription("The amount of damage dealt by melee or ranged weapon attacks.")
                .build());
    }
}
