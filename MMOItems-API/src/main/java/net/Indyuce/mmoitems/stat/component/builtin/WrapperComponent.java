package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;

// TODO implement mergeable?
public class WrapperComponent<T> extends StatComponent implements Model<WrapperComponent<T>> {
    private T value;

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    @Override
    public WrapperComponent<T> randomizeComponent(MMOItemBuilder builder) {
        return this;
    }
}
