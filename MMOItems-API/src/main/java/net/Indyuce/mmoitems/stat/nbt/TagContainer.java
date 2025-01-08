package net.Indyuce.mmoitems.stat.nbt;

import io.lumine.mythic.lib.api.item.ItemTag;
import org.jetbrains.annotations.NotNull;

// TODO rework.
public interface TagContainer {

    public void inject(@NotNull ItemTag tag);
}
