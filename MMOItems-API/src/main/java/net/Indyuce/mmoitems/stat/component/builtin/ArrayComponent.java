package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ArrayComponent<C extends StatComponent> extends StatComponent {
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
}
