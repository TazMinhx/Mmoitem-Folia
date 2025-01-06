package net.Indyuce.mmoitems.stat.component.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.StatComponent;

// TODO abstraction for simple components?
public abstract class SimpleComponent<T> extends StatComponent {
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
