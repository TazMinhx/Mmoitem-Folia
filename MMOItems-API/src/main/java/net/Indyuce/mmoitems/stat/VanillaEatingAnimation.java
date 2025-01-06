package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.data.BooleanData;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "consumables")
public class VanillaEatingAnimation extends BooleanStat {
    public VanillaEatingAnimation() {
        super("VANILLA_EATING",
                Material.COOKED_BEEF,
                "Vanilla Eating Animation",
                "When enabled, players have to wait for the vanilla eating animation in order to eat the consumable. This only works on items that are actually edible in vanilla Minecraft.",
                new String[]{"consumable"});
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull BooleanData data) {
        if (data.isEnabled())
            item.addItemTag(new ItemTag("MMOITEMS_VANILLA_EATING", true));
    }
}
