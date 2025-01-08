package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;

@HasCategory(cat = "tooltip")
public class LoreFormat extends StringStat implements GemStoneStat {
    public LoreFormat() {
        super("LORE_FORMAT", null);

        setComponentType(StringComponentType.init()
                .adaptor(input -> {
                    Validate.isTrue(MMOItems.plugin.getLore().hasFormat(input), String.format("Couldn't find lore format with ID '%s'.", input));
                    return input;
                })
                .icon(Material.MAP)
                .name("Lore Format")
                .trimdesc("The lore format decides where each stat goes. Lore formats can be edited in the 'lore-formats' folder.")
                .build());

        setDisplayInLore(false);
    }
}
