package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;

// TODO abstraction for simple components?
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
}
