package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;

import java.util.HashMap;
import java.util.Map;

public class MapComponent<V extends StatComponent> extends StatComponent {
    private final Map<String, V> map = new HashMap<>();

    public Map<String, V> asMap() {
        return map;
    }
}
