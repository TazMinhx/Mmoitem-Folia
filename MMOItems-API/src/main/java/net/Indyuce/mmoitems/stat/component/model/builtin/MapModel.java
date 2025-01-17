package net.Indyuce.mmoitems.stat.component.model.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MapComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.MapComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class MapModel<V extends StatComponent> implements Model<MapComponent<V>> {
    private final Map<String, Model<?>> models = new HashMap<>();

    public Map<String, Model<?>> getModels() {
        return models;
    }

    @Nullable
    @Override
    public Model<?> getModel(@NotNull String key) {
        return models.get(key);
    }

    public MapComponent<V> randomize(MapComponentType<V> componentType, MMOItemBuilder builder) {
        MapComponent<V> comp = componentType.generateEmptyComponent();

        for (Map.Entry<String, Model<?>> entry : models.entrySet()) {
            comp.asMap().put(entry.getKey(), (V) ((ComponentType) componentType.getSubtype()).randomize(entry.getValue(), builder));
        }

        return comp;
    }
}
