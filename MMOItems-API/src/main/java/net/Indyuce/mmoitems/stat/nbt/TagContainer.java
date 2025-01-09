package net.Indyuce.mmoitems.stat.nbt;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

// TODO rework.
public interface TagContainer {

    public void remove(@NotNull String... keys);

    @Nullable
    public String getString(@NotNull String key);

    public double getDouble(@NotNull String key);

    public int getInteger(@NotNull String key);

    public boolean getBoolean(@NotNull String key);

    public void setString(@NotNull String key, String value);

    public void setDouble(@NotNull String key, double value);

    public void setInteger(@NotNull String key, int value);

    public void setBoolean(@NotNull String key, boolean value);
}
