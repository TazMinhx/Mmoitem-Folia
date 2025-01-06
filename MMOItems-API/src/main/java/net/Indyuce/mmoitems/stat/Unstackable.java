package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.data.BooleanData;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@HasCategory(cat = "item")
public class Unstackable extends BooleanStat {
    public Unstackable() {
        super("UNSTACKABLE", Material.CHEST_MINECART, "Unstackable",
                "This will make the item unable to be stacked with itself. On MC 1.20.5+ it is recommended to set the item max stack size to 1 instead, which utilizes a stable vanilla item tag.",
                null);
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull BooleanData data) {
        if (data.isEnabled()) {
            item.addItemTag(new ItemTag(getNBTPath(), true));
            item.addItemTag(new ItemTag(getNBTPath() + "_UUID", UUID.randomUUID().toString()));
        }
    }
}
