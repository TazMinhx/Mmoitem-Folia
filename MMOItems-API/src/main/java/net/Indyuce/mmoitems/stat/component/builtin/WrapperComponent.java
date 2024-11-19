package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;

// TODO implement mergeable?
public class WrapperComponent<T> extends StatComponent {
    private T value;

    public WrapperComponent(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}
