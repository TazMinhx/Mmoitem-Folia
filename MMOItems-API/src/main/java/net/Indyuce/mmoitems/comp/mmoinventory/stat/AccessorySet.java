package net.Indyuce.mmoitems.comp.mmoinventory.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;

@HasCategory(cat = "misc")
public class AccessorySet extends StringStat implements GemStoneStat {
    public AccessorySet() {
        super("ACCESSORY_SET", new String[]{"!block", "all"});

        setComponentType(StringComponentType.init()
                .icon(Material.OAK_SIGN)
                .name("Accessory Set (MMOInventory)")
                .trimDescription("MMOInventory features slots (marked with slot restriction 'unique') which allow the player to only equip one accessory per set. Sets are defined as items with the same accessory set ID. This option can be used to edit the accessory set ID. Leave it empty to ignore.")
                .displayInLore(false)
                .build());
    }
}
