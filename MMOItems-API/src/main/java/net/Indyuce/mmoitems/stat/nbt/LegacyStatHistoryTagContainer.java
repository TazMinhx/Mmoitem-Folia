package net.Indyuce.mmoitems.stat.nbt;

import io.lumine.mythic.lib.api.item.ItemTag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Deprecated
public class LegacyStatHistoryTagContainer implements TagContainer {
    private final List<ItemTag> tags;

    public LegacyStatHistoryTagContainer(List<ItemTag> tags) {
        this.tags = tags;
    }

    @Override
    public void remove(@NotNull String... keys) {
        throw new RuntimeException("Not supported");
    }

    @Nullable
    @Override
    public String getString(@NotNull String key) {
        for (ItemTag tag : tags)
            if (tag.getPath().equals(key)) return String.valueOf(tag.getValue());
        return null;
    }

    @Override
    public double getDouble(@NotNull String key) {
        for (ItemTag tag : tags)
            if (tag.getPath().equals(key)) return (Double) tag.getValue();
        return 0;
    }

    @Override
    public int getInteger(@NotNull String key) {
        for (ItemTag tag : tags)
            if (tag.getPath().equals(key)) return (Integer) tag.getValue();
        return 0;
    }

    @Override
    public boolean getBoolean(@NotNull String key) {
        for (ItemTag tag : tags)
            if (tag.getPath().equals(key)) return (Boolean) tag.getValue();
        return false;
    }

    @Override
    public void setString(@NotNull String key, String value) {
        throw new RuntimeException("Not supported");
    }

    @Override
    public void setDouble(@NotNull String key, double value) {
        throw new RuntimeException("Not supported");
    }

    @Override
    public void setInteger(@NotNull String key, int value) {
        throw new RuntimeException("Not supported");
    }

    @Override
    public void setBoolean(@NotNull String key, boolean value) {
        throw new RuntimeException("Not supported");
    }
}
