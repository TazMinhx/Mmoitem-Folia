package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class GemstonesComponent extends ObjectComponent {
    // TODO

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {

    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        return null;
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {

    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of();
    }
}
