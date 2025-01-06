package net.Indyuce.mmoitems.stat.component.builtin;

import io.lumine.mythic.lib.gson.JsonArray;
import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.Jsonable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ArrayComponent<C extends StatComponent> extends StatComponent implements Jsonable<ArrayComponentType<C>> {
    private final List<C> components = new ArrayList<>();

    @Nullable
    public C getComponent(int index) {
        return components.get(index);
    }

    public void forEachComponent(Consumer<C> action) {
        for (C component : components)
            action.accept(component);
    }

    @NotNull
    public List<C> getComponents() {
        return components;
    }

    @Nullable
    @Override
    public JsonElement toJson(@NotNull ArrayComponentType<C> componentType) {
        if (components.isEmpty()) return null;

        JsonArray array = new JsonArray();
        ComponentType<?, ?> subtype = componentType.getSubType();

        for (C comp : components) {
            JsonElement subel = ((Jsonable) comp).toJson(subtype);
            if (subel != null) array.add(subel);
        }

        return array;
    }
}
