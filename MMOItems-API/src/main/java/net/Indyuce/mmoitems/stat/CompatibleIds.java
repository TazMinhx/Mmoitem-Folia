package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.bukkit.Material;

@HasCategory(cat = "skins")
public class CompatibleIds extends StringListStat {
    public CompatibleIds() {
        super("COMPATIBLE_IDS", new String[]{"skin"});

        setComponentType(ArrayComponentType.arrayOf(
                        StringComponentType.init().adaptor(UtilityMethods::enumName) // Transform to uppercase
                                .icon(Material.OAK_SIGN)
                                .name(comp -> String.format("ID: `%s`", comp.getValue()))
                                // Don't provide a list of possible values, it's much too long
                                .build())
                .icon(Material.COMMAND_BLOCK)
                .name("Compatible Items")
                .trimDescription("Provide here the IDs of items this skin should be compatible with. If empty, it is compatible with any item.")
                .build());

        // lore tooltips? lol nah just hide it
        setDisplayInLore(false);
    }
}
