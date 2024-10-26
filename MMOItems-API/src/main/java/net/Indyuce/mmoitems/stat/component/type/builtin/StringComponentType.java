package net.Indyuce.mmoitems.stat.component.type.builtin;

import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public class StringComponentType extends ComponentType<StringComponent, StringComponent> {

    @NotNull
    @Override
    public List<String> editionUiFormat(StringComponent data) {
        return Collections.singletonList(data.getValue());
    }

    @Override
    public StringComponent initialize(@NotNull Object object) {
        return new StringComponent(object.toString());
    }

    @NotNull
    public static StringComponentType.Builder init() {
        return new StringComponentType().new Builder();
    }

    public class Builder extends ComponentType<StringComponent, StringComponent>.Builder {
        public Builder() {
            setActionLoreTags("Left click to edit this string.", "Right click to remove this option.");
        }

        @NotNull
        public StringComponentType build() {
            return (StringComponentType) super.build();
        }
    }
}
