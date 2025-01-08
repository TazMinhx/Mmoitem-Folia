package net.Indyuce.mmoitems.comp.mmocore.stat;

import net.Indyuce.mmocore.api.player.attribute.PlayerAttribute;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;

@HasCategory(cat = "mmocore_attributes")
public class ExtraAttribute extends IntegerStat {
    public ExtraAttribute(PlayerAttribute attribute) {
        super("ADDITIONAL_" + attribute.getId().toUpperCase().replace("-", "_"), new String[]{"!block", "all"});

        setComponentType(NumberComponentType.integer()
                .icon(Material.LIME_DYE)
                .name(String.format("Additional %s (MMOCore)", attribute.getName()))
                .trimDescription("Amount of points in attribute " + attribute.getName() + " the player is provided when holding/wearing this item.")
                .build());
    }
}
