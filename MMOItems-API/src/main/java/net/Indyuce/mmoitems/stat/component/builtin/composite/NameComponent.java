package net.Indyuce.mmoitems.stat.component.builtin.api;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class NameComponent extends ObjectComponent {

    private StringComponent baseName;
    private ArrayComponent<StringComponent> prefixes;
    private ArrayComponent<StringComponent> suffixes;

    //region API



    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {

    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of();
    }

    @Override
    public StatComponent clone() {
        return null;
    }

    //endregion
}
