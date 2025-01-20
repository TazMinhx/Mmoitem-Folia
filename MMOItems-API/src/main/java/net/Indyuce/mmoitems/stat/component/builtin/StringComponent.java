package net.Indyuce.mmoitems.stat.component.builtin;


import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.tooltip.TooltipTexture;
import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.lang.Validate;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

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

    public void setValue(@Nullable String value) {
        this.value = value;
    }

    @Override
    public StringComponent clone() {
        return new StringComponent(value == null ? null : value);
    }

    @Override
    public boolean isEmpty() {
        return value == null || value.isEmpty();
    }

    public void mergeWith(StringComponentType.MergeMethod mergeMethod, StringComponent extra) {
        switch (mergeMethod) {
            case REPLACE:
                value = extra.value;
                return;
            case APPEND_RIGHT:
                value += extra.value;
                return;
            case APPEND_LEFT:
                value = extra.value + value;
                return;
            default:
                throw new NotImplementedException();
        }
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static StringComponent tooltip(TooltipTexture tooltipTexture) {
        Validate.notNull(tooltipTexture, "Tooltip texture cannot be null");
        return new StringComponent(tooltipTexture.getId());
    }

    @Nullable
    public static String getValue(@Nullable StringComponent component) {
        return component == null ? null : component.value;
    }

    @Nullable
    public static StringComponent fromString(@Nullable String input) {
        return input == null || input.isEmpty() ? null : new StringComponent(input);
    }

    @Nullable
    public static UUID asUniqueId(@Nullable StringComponent component) {
        return component == null ? null : UUID.fromString(component.toString());
    }
}
