package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.MapComponentType;
import org.apache.commons.lang.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class MapComponent<V extends StatComponent> extends StatComponent {
    private final Map<String, V> map = new HashMap<>();

    public MapComponent() {
        // Empty
    }

    public Map<String, V> asMap() {
        return map;
    }

    @Nullable
    @Override
    public V get(@NotNull String key) {
        return map.get(key);
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public MapComponent<V> clone() {
        MapComponent<V> clone = new MapComponent<>();

        map.forEach((key, val) -> clone.map.put(key, (V) val.clone()));

        return clone;
    }

    public void mergeWith(MapComponentType.MergeMethod mergeMethod, ComponentType<?, V> subtype, MapComponent<V> extra) {
        switch (mergeMethod) {
            case MERGE_EACH:
                // Iterate through 2nd dict to compute through 1st dict
                for (Map.Entry<String, V> entry : extra.map.entrySet())
                    map.compute(entry.getKey(), (key, old) -> {
                        if (old == null) return entry.getValue(); // No LHS, use RHS
                        else {
                            subtype.mergeComponents(old, entry.getValue());
                            return old; // Merge both using subtype
                        }
                    });
                return;

            case REPLACE_EACH:
                map.putAll(extra.map);
                return;

            case REPLACE:
                map.clear();
                map.putAll(extra.map);
                return;
            default:
                throw new NotImplementedException();
        }
    }
}
