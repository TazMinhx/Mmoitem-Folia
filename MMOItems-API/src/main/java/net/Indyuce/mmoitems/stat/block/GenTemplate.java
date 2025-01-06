package net.Indyuce.mmoitems.stat.block;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;

@HasCategory(cat = "blocks")
public class GenTemplate extends StringStat {
    public GenTemplate() {
        super("GEN_TEMPLATE", Material.PAPER, "Gen Template",
                "Can be set to any template from config file 'gen-templates.yml'.",
                new String[]{"block"});
    }
}
