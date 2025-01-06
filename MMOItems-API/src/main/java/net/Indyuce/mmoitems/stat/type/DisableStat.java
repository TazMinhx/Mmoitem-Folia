package net.Indyuce.mmoitems.stat.type;

import net.Indyuce.mmoitems.StatCategories;
import org.bukkit.Material;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.data.BooleanData;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import io.lumine.mythic.lib.api.item.ItemTag;
import org.jetbrains.annotations.NotNull;

public class DisableStat extends BooleanStat {
    public DisableStat(String id, Material material, String name, String lore, String[] types) {
        super("DISABLE_" + id, material, name, lore, null);

        setCategory(StatCategories.TOGGLES);
    }
}
