package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;

@HasCategory(cat = "gem_stones")
public class GemColor extends StringStat implements GemStoneStat {
    public GemColor() {
        super("GEM_COLOR", Material.LIGHT_BLUE_DYE, "Gem Color",
                "Defines the color of the socket in which the gem can be applied.",
                new String[]{"gem_stone"});

        setDisplayInLore(false);
    }
}
