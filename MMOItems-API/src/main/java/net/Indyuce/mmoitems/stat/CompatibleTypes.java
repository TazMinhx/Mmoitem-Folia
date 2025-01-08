package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.bukkit.Material;

@HasCategory(cat = "skins")
public class CompatibleTypes extends StringListStat {
    public CompatibleTypes() {
        super("COMPATIBLE_TYPES", new String[]{"skin"});

        setComponentType(ArrayComponentType.arrayOf(StringComponentType.itemType().build())
                .icon(Material.COMMAND_BLOCK)
                .name("Compatible Types")
                .trimDescription("The item types this skin is compatible with.")
                .build());

        setDisplayInLore(false);
    }

    /*
    public void whenDisplayed(List<String> lore, Optional<StringListData> statData) {
        if (statData.isPresent()) {
            lore.add(ChatColor.GRAY + "Current Value:");
            statData.get().getList().forEach(str -> lore.add(ChatColor.GRAY + "* " + str));
        } else
            lore.add(ChatColor.GRAY + "Current Value: " + ChatColor.RED + "Compatible with any item.");

        lore.add("");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Click to add a new type.");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Right click to remove the last type.");
    }
    */
}
