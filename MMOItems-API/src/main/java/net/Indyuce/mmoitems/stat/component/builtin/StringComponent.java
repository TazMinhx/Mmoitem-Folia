package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.stat.component.StatComponent;
import org.jetbrains.annotations.Nullable;

public class StringComponent extends StatComponent {
    private String value;

    public StringComponent(@Nullable String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /*
    @Override
    public void merge(StringComponent component) {
        // By default, mere replacement, but can depend on options configured in the config section!!
        value = component.value;
    }
    */

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
