package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class StringComponentType extends ComponentType<StringComponent, StringComponent> {

    @Nullable
    private Integer maximumDisplayLength;

    @NotNull
    @Override
    public List<String> editionUiFormat(StringComponent data) {
        String str;
        if (maximumDisplayLength != null)
            str = data.getValue().length() > maximumDisplayLength ? data.getValue().substring(0, maximumDisplayLength) : data.getValue();
        else str = data.getValue();
        return Collections.singletonList(str);
    }

    @Override
    public StringComponent fromConfig(@NotNull Object object) {
        return new StringComponent(object.toString());
    }

    @Override
    public StringComponent fromInput(@NotNull String playerInput) {
        return new StringComponent(playerInput);
    }

    @Override
    public StringComponent fromJson(@NotNull JsonElement json) {
        return new StringComponent(json.getAsString());
    }

    @NotNull
    public static StringComponentType.Builder init() {
        return new StringComponentType().new Builder();
    }

    public class Builder extends ComponentType<StringComponent, StringComponent>.Builder {
        public Builder() {
            setActionLoreTags("Left click to edit this string.", "Right click to remove this option.");
        }

        public Builder maxUiDisplayLength(int length) {
            maximumDisplayLength = length;
            return this;
        }

        @NotNull
        public StringComponentType build() {
            return (StringComponentType) super.build();
        }
    }
}
