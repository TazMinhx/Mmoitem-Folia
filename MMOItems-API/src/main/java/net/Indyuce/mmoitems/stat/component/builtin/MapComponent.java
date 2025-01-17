package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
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
    public StatComponent clone() {
        MapComponent<V> clone = new MapComponent<>();

        map.forEach((key, val) -> clone.map.put(key, (V) val.clone()));

        return clone;
    }
}
