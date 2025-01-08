package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.BooleanComponentType;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BooleanStat extends ItemStat<BooleanComponent> {
    public BooleanStat(String id, Material mat, String name, String lore, String[] types) {
        super(id, types);

        setComponentType(BooleanComponentType.toggle()
                //.setKey(id)
                .name(name)
                .icon(mat)
                .trimdesc(lore)
                .build());
    }

    @Nullable
    @Override
    public BooleanComponent read(ReadMMOItem mmoitem) {
        boolean value = mmoitem.getNBT().getBoolean(getNBTPath());

        // TODO using NBTTags you cannot make a difference between no tag and == 0
        // perhaps it will be possible to do that using persistentDataContainers
        return value ? new BooleanComponent(true) : null;
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull BooleanComponent component) {
        if (!component.getValue()) return;

        // Add NBT
        writeBooleanToNbt(builder, component);

        // Display in lore
        if (displaysInLore()) builder.getLore().insert(getPath(), getGeneralStatFormat());
    }

    protected void writeBooleanToNbt(ItemStackBuilder builder, BooleanComponent component) {
        builder.addItemTag(new ItemTag(getNBTPath(), component.getValue()));
    }
}
