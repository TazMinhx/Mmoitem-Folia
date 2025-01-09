package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.function.Consumer;

public class ArrayComponent<C extends StatComponent> extends StatComponent implements Iterable<C> {
    private final List<C> components = new ArrayList<>();

    @Nullable
    public C getComponent(int index) {
        return components.get(index);
    }

    @NotNull
    public List<C> asList() {
        return components;
    }

    @NotNull
    @Override
    public Iterator<C> iterator() {
        return components.iterator();
    }

    @Override
    public void forEach(Consumer<? super C> action) {
        for (C component : components)
            action.accept(component);
    }

    @Override
    public Spliterator<C> spliterator() {
        return components.spliterator();
    }
}
