package net.Indyuce.mmoitems.comp.mmoinventory.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "misc")
public class AccessorySet extends StringStat implements GemStoneStat {
    public AccessorySet() {
        super("ACCESSORY_SET", Material.OAK_SIGN, "Accessory Set (MMOInventory)", "MMOInventory features slots (marked with slot restriction 'unique') which allow the player to only equip one accessory per set. Sets are defined as items with the same accessory set ID. This option can be used to edit the accessory set ID. Leave it empty to ignore.", new String[]{"!block", "all"});
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StringData data) {
        item.addItemTag(new ItemTag(getNBTPath(), data.toString()));
    }
}
