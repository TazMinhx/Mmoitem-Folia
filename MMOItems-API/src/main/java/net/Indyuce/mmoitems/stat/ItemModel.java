package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@VersionDependant(version = {1, 21, 2})
public class ItemModel extends StringStat {
    public ItemModel() {
        super("MODEL",
                Material.PAINTING,
                "Item Model",
                "Model to be used to render the item. It is meant to replace the CustomModelData tag in 1.21.2+. Allows modifying the item texture, model and UI icon without having to use CustomModelData. Available only on MC 1.21.2+",
                null);

        setGemstoneTransferable(false);
    }

    @Nullable
    @Override
    public StringComponent read(ReadMMOItem mmoitem) {
        ItemMeta meta = mmoitem.getNBT().getItem().getItemMeta();
        return meta.hasItemModel() ? new StringComponent(meta.getItemModel().asString()) : null;
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull StringComponent component) {
        builder.getMeta().setItemModel(NamespacedKey.fromString(component.getValue()));
    }
}
