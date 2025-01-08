package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class IntegerStat extends ItemStat<IntegerComponent> {
    public IntegerStat(String id, String[] types) {
        super(id, types);
    }

    public IntegerStat(String id, Material mat, String name, String lore, String[] types) {
        super(id, types);

        setComponentType(NumberComponentType.integer()
                .name(name)
                .icon(mat)
                .trimDescription(lore)
                .build());
    }

    @Nullable
    @Override
    public IntegerComponent read(ReadMMOItem mmoitem) {
        int intValue = mmoitem.getNBT().getInteger(getNBTPath());

        // TODO using NBTTags you cannot make a difference between no tag and == 0
        // perhaps it will be possible to do that using persistentDataContainers
        return intValue == 0 ? null : new IntegerComponent(intValue);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {
        if (component.getValue() == 0) return;

        // TODO same thing as doubles you know what i mean

        writeIntToNbt(builder, component);

        if (displaysInLore()) {
            String format = getGeneralStatFormat().replace("{value}", String.valueOf(component.getValue()));
            builder.getLore().insert(getPath(), format);
        }
    }

    protected void writeIntToNbt(ItemStackBuilder builder, IntegerComponent component) {
        builder.addItemTag(new ItemTag(getNBTPath(), component.getValue()));
    }
}
