package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponentImpl;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class ObjectModel implements Model<ObjectComponent> {
    private final Map<String, Model<?>> models = new HashMap<>();

    public Map<String, Model<?>> getModels() {
        return models;
    }

    @Nullable
    @Override
    public Model<?> getModel(@NotNull String key) {
        return models.get(key);
    }

    public ObjectComponent randomize(ObjectComponentType componentType, MMOItemBuilder builder) {
        ObjectComponent comp = componentType.generateEmptyComponent();

        for (Map.Entry<String, Model<?>> entry : models.entrySet()) {
            ComponentType subtype = componentType.getChildType(entry.getKey());
            comp.set(entry.getKey(), subtype.randomize(entry.getValue(), builder));
        }

        return comp;
    }
}
