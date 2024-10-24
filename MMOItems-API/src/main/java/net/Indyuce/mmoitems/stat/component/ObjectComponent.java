package net.Indyuce.mmoitems.stat.component;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class ObjectComponent extends StatComponent {
    private final Map<String, StatComponent> components = new HashMap<>();

    public ObjectComponent() {

    }

    @Nullable
    public StatComponent getComponent(String path) {
        return components.get(path);
    }

    public void forEachComponent(Consumer<StatComponent> action) {
        for (StatComponent component : components.values())
            action.accept(component);
    }

    public Set<String> getComponentKeys() {
        return components.keySet();
    }

    /*
    @Nullable
    public StatComponent findComponent(String path) {
        String[] split = path.split("\\.");

        ObjectComponent current = this;
        int n = split.length - 1;
        for (int i = 0; i < n; i++) {
            StatComponent next = getComponent(split[i]);
            if (next == null || !(next instanceof ObjectComponent))
                return null;

            current = (ObjectComponent) next;
        }

        return current.getComponent(split[n]);
    }
    */
}
