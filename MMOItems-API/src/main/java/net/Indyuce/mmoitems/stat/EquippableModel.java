package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@VersionDependant(version = {1, 21, 2})
public class EquippableModel extends StringStat {
    public EquippableModel() {
        super("EQUIPPABLE_MODEL",
                Material.LEATHER_CHESTPLATE,
                "Equippable Model",
                "Name-spaced key of model used when the item is equipped. Available only on MC 1.21.2+",
                null);

        setGemstoneTransferable(false);
    }

    @Nullable
    @Override
    public StringComponent read(ReadMMOItem mmoitem) {
        ItemMeta meta = mmoitem.getNBT().getItem().getItemMeta();
        if (!meta.hasEquippable()) return null;

        EquippableComponent comp = mmoitem.getNBT().getItem().getItemMeta().getEquippable();
        return new StringComponent(comp.getModel().toString());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull StringComponent component) {
        EquippableComponent comp = builder.getMeta().getEquippable();
        comp.setModel(NamespacedKey.fromString(component.getValue()));
        builder.getMeta().setEquippable(comp);
    }
}
