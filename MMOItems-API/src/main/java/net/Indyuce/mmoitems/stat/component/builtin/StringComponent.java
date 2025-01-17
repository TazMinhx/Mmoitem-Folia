package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.tooltip.TooltipTexture;
import org.apache.commons.lang.Validate;
import org.jetbrains.annotations.Nullable;

public class StringComponent extends StatComponent {
    private String value;

    public StringComponent() {
        // Empty
    }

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
    public StatComponent clone() {
        return new StringComponent(value == null ? null : value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean isEmpty() {
        return value == null || value.isEmpty();
    }

    public static StringComponent tooltip(TooltipTexture tooltipTexture) {
        Validate.notNull(tooltipTexture, "Tooltip texture cannot be null");
        return new StringComponent(tooltipTexture.getId());
    }

    @Nullable
    public static String getValue(@Nullable StringComponent component) {
        return component == null ? null : component.getValue();
    }
}
