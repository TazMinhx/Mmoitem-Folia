package net.Indyuce.mmoitems.stat.nbt;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.NBTItem;
import org.jetbrains.annotations.NotNull;

public class ItemTagContainer implements TagContainer {
    private final NBTItem item;

    public ItemTagContainer(NBTItem item) {
        this.item = item;
    }

    @Override
    public void inject(@NotNull ItemTag tag) {
        this.item.addTag(tag);
    }
}
