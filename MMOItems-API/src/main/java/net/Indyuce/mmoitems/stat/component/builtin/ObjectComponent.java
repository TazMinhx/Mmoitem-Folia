package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.function.BiConsumer;

/**
 * Allows both implementations of abstract objects for user-end
 * fully customizable stat components, and builtin hard-coded
 * implementations of components like abilities, elements for
 * performance.
 * <p>
 * Components for built-in stats like abilities or elements
 * have specific implementations for performance to avoid the
 * abstraction overhead.
 */
public abstract class ObjectComponent extends StatComponent implements Model<ObjectComponent> {

    public abstract void set(@NotNull String key, @NotNull StatComponent component);

    @Nullable
    public abstract StatComponent get(@NotNull String key);

    public abstract void forEachComponent(@NotNull BiConsumer<String, StatComponent> action);

    @NotNull
    public abstract Collection<String> getComponentKeys();

    @Override
    public ObjectComponent randomizeComponent(MMOItemBuilder builder) {
        return this;
    }
}
