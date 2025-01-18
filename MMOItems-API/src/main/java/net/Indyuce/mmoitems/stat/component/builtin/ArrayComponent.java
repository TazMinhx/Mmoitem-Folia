package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import org.apache.commons.lang.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.function.Consumer;

public class ArrayComponent<C extends StatComponent> extends StatComponent implements Iterable<C> {
    private final List<C> components;

    public ArrayComponent() {
        this(new ArrayList<>());
    }

    public ArrayComponent(List<C> components) {
        this.components = components;
    }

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
    public boolean isEmpty() {
        return components.isEmpty();
    }

    @Override
    public ArrayComponent<C> clone() {
        ArrayComponent<C> clone = new ArrayComponent<>();

        for (StatComponent component : components)
            clone.components.add((C) component.clone());

        return clone;
    }

    @Override
    public Spliterator<C> spliterator() {
        return components.spliterator();
    }

    public void mergeWith(ArrayComponentType.MergeMethod mergeMethod, ArrayComponent<C> extra) {
        switch (mergeMethod) {
            case APPEND:
                // !! No deep copy !!
                components.addAll(extra.components);
                return;
            case REPLACE:
                components.clear();
                components.addAll(extra.components);
                return;
            default:
                throw new NotImplementedException();
        }
    }
}
