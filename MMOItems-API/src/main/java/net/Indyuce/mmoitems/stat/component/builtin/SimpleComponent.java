package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;

/**
 * Simple components are components with no component types.
 */
public class SimpleComponent<T> extends StatComponent {
    private T value;

    public SimpleComponent(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    @Override
    public boolean isEmpty() {
        return value == null;
    }

    @Override
    public SimpleComponent<T> clone() {
        // Does not support cloning. Non deterministic behaviour
        return this;
    }
}
