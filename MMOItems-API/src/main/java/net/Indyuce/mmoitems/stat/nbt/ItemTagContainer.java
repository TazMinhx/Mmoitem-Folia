package net.Indyuce.mmoitems.stat.nbt;

import io.lumine.mythic.lib.api.item.NBTItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemTagContainer implements TagContainer {
    private final NBTItem item;

    public ItemTagContainer(NBTItem item) {
        this.item = item;
    }

    @Override
    public void remove(@NotNull String... keys) {
        item.removeTag(keys);
    }

    @Nullable
    @Override
    public String getString(@NotNull String key) {
        return item.getString(key);
    }

    @Override
    public double getDouble(@NotNull String key) {
        return item.getDouble(key);
    }

    @Override
    public int getInteger(@NotNull String key) {
        return item.getInteger(key);
    }

    @Override
    public boolean getBoolean(@NotNull String key) {
        return item.getBoolean(key);
    }

    @Override
    public void setString(@NotNull String key, String value) {
        item.setString(key, value);
    }

    @Override
    public void setDouble(@NotNull String key, double value) {
        item.setDouble(key, value);
    }

    @Override
    public void setInteger(@NotNull String key, int value) {
        item.setInteger(key, value);
    }

    @Override
    public void setBoolean(@NotNull String key, boolean value) {
        item.setBoolean(key, value);
    }
}
