package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StringStat extends ItemStat<StringComponent> {

    @Deprecated
    public StringStat(String id, Material mat, String name, String[] lore, String[] types) {
        this(id, mat, name, MMOUtils.append(lore), types);
    }

    public StringStat(String id, Material mat, String name, String lore, String[] types) {
        super(id, types);

        setComponentType(StringComponentType.init()
                //.setKey(id)
                .icon(mat)
                .name(name)
                .trimdesc(lore)
                .build());
    }

    public StringStat(String id, String[] types) {
        super(id, types);
    }

    @Nullable
    @Override
    public StringComponent read(ReadMMOItem mmoitem) {
        String format = mmoitem.getNBT().getString(getNBTPath());

        // If null or empty, skip
        if (format == null || format.isEmpty()) return null;

        // Return after validation
        return new StringComponent(format);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull StringComponent component) {

        // Add NBT
        writeStringToNbt(builder, component);

        // Display in lore
        if (displaysInLore())
            builder.getLore().insert(getPath(), getGeneralStatFormat().replace("{value}", component.getValue()));
    }

    protected void writeStringToNbt(ItemStackBuilder builder, StringComponent component) {
        builder.addItemTag(new ItemTag(getNBTPath(), component.getValue()));
    }
}
