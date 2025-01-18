package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

public class ObjectComponentImpl extends ObjectComponent {
    private final Map<String, StatComponent> components = new HashMap<>();

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        components.put(key, component);
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        return components.get(key);
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        components.forEach(action);
    }

    @NotNull
    @Override
    public Set<String> getComponentKeys() {
        return components.keySet();
    }

    @Override
    public ObjectComponentImpl clone() {
        ObjectComponentImpl clone = new ObjectComponentImpl();

        components.forEach((key, component) -> clone.components.put(key, component.clone()));

        return clone;
    }
}
