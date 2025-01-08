package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;

@HasCategory(cat = "tooltip")
public class TooltipStat extends StringStat implements GemStoneStat {
    public TooltipStat() {
        super("TOOLTIP", null);

        setComponentType(StringComponentType.init()
                .adaptor(input -> {
                    input = UtilityMethods.enumName(input);
                    Validate.notNull(MMOItems.plugin.getLore().getTooltip(input), String.format("Could not find tooltip with ID '%s'", input));
                    return input;
                })
                .icon(Material.BIRCH_SIGN)
                .name("Tooltip ")
                .trimdesc("The identifier of the custom tooltip texture you'd like to use. Please refer to the wiki for usage. Tooltips are setup in the 'tooltips.yml' file.")
                .build());

        setDisplayInLore(false);
    }
}
