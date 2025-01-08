package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.data.BooleanData;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "durability")
public class Unbreakable extends BooleanStat {
    public Unbreakable() {
        super("UNBREAKABLE", Material.ANVIL, "Unbreakable",
                "Enables infinite durability.",
                null);

        // Unbreakable is already saved in the item meta
        // But apparently MMOItems used to save it anyways lol
        //setSaveNbt(false);
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull BooleanData data) {
        if (data.isEnabled()) {

            // Hide unbreakable if
            item.getMeta().setUnbreakable(true);
            item.addItemTag(getAppliedNBT(data)); // Save for backwards compatibility
            item.getMeta().addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        }
    }

    @Override
    @NotNull
    public String getNBTPath() {
        return "Unbreakable";
    }
}
