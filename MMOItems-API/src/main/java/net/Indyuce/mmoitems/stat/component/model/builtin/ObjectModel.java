package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponentImpl;
import net.Indyuce.mmoitems.stat.component.model.Model;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

// TODO merge with component?
public class ObjectModel implements Model<ObjectComponent> {
    private final Map<String, Model<?>> components = new HashMap<>();

    public Map<String, Model<?>> getComponents() {
        return components;
    }

    @Override
    public ObjectComponent randomizeComponent(MMOItemBuilder builder) {
        ObjectComponentImpl comp = new ObjectComponentImpl();

        for (Map.Entry<String, Model<?>> entry : this.components.entrySet())
            comp.set(entry.getKey(), entry.getValue().randomizeComponent(builder));

        return comp;
    }

    @Nullable
    @Override
    public Model<?> getModel(@NotNull String key) {
        return components.get(key);
    }
}
