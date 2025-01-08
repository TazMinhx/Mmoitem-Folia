package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@VersionDependant(version = {1, 20})
@HasCategory(cat = "tooltip")
public class HideTrim extends BooleanStat {
    public HideTrim() {
        super("HIDE_ARMOR_TRIM", Material.LEATHER_CHESTPLATE, "Hide Armor Trim",
                "Hides armor trim from item lore.",
                new String[]{"armor", "skin"});

        // Item meta property for sure
        setItemMetaSaved(true);

        setDisplayInLore(false);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull BooleanComponent component) {
        if (component.getValue()) builder.getMeta().addItemFlags(ItemFlag.HIDE_ARMOR_TRIM);
    }

    @Nullable
    @Override
    public BooleanComponent read(ReadMMOItem mmoitem) {
        return mmoitem.getNBT().getItem().getItemMeta().hasItemFlag(ItemFlag.HIDE_ARMOR_TRIM) ? new BooleanComponent(true) : null;
    }
}
