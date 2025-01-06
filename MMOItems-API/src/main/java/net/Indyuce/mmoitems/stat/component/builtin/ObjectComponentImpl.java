package net.Indyuce.mmoitems.stat.component.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import net.Indyuce.mmoitems.stat.component.Jsonable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

public class ObjectComponentImpl extends ObjectComponent implements Jsonable<ObjectComponentType> {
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

    @Nullable
    @Override
    public JsonElement toJson(@NotNull ObjectComponentType componentType) {
        JsonObject object = new JsonObject();

        for (Map.Entry<String, StatComponent> entry : components.entrySet()) {
            String key = entry.getKey();
            object.add(key, ((Jsonable) entry.getValue()).toJson(componentType.getChildType(key)));
        }

        return object;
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
}
