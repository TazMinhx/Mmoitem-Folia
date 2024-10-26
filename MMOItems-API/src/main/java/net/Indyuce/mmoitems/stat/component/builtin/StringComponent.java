package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import org.jetbrains.annotations.Nullable;

public class StringComponent extends StatComponent implements Model<StringComponent> {
    private String value;

    public StringComponent(@Nullable String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public StringComponent randomizeComponent(MMOItemBuilder builder) {
        return this;
    }

    /*
    @Override
    public void merge(StringComponent component) {
        // By default, mere replacement, but can depend on options configured in the config section!!
        value = component.value;
    }
    */
}
