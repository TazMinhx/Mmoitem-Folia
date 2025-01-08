package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.MaterialComponent;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "item")
public class MaterialStat extends ItemStat<MaterialComponent> {
    public MaterialStat() {
        super("MATERIAL", null);

        setComponentType(MaterialComponent.Type.init()
                .icon(org.bukkit.Material.GRASS_BLOCK)
                .name("Item Material")
                .trimDescription("The material of your item. This option determines quite a lot of properties of your item, like durability, interactions with blocks etc. Therefore, you should use a material that makes sense with your item use case.")
                .build());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull MaterialComponent component) {
        /*
         * Material is handled directly in the MMOBuilder constructor. It's the very first thing that needs to be done,
         * as it defines the item meta later on. It's also the only stat that has literally no stat history.
         */
    }

    @Nullable
    @Override
    public MaterialComponent read(ReadMMOItem mmoitem) {
        return new MaterialComponent(mmoitem.getNBT().getItem().getType());
    }
}
