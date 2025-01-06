package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "gem_stones")
public class GemColor extends StringStat implements GemStoneStat {
    public GemColor() {
        super("GEM_COLOR", Material.LIGHT_BLUE_DYE, "Gem Color",
                "Defines the color of the socket in which the gem can be applied.",
                new String[]{"gem_stone"});
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StringData data) {
        item.addItemTag(new ItemTag(getNBTPath(), data.toString()));
    }
}
