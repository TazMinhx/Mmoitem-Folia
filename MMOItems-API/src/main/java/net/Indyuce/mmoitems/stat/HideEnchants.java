package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "tooltip")
public class HideEnchants extends BooleanStat {
    public HideEnchants() {
        super("HIDE_ENCHANTS", Material.BOOK, "Hide Enchantments",
                "Enable to completely hide your item enchants. A notable limitation to this vanilla item tag is that the glowing effect remains visible.",
                null);

        setDisplayInLore(false);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull BooleanComponent component) {
        if (component.getValue())
            builder.getMeta().addItemFlags(ItemFlag.HIDE_ENCHANTS);
    }

    @Nullable
    @Override
    public BooleanComponent read(ReadMMOItem mmoitem) {
        return mmoitem.getNBT().getItem().getItemMeta().hasItemFlag(ItemFlag.HIDE_ENCHANTS) ? new BooleanComponent(true) : null;
    }
}
