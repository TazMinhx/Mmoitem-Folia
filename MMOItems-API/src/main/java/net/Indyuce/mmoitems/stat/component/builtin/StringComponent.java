package net.Indyuce.mmoitems.stat.component.builtin;


import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonPrimitive;
import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.Jsonable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StringComponent extends StatComponent implements Model<StringComponent>, Jsonable<StringComponentType> {
    private String value;

    public StringComponent(@Nullable String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Nullable
    @Override
    public JsonElement toJson(@NotNull StringComponentType componentType) {
        // TODO rules. keep empty or null? etc
        return value == null ? null : new JsonPrimitive(value);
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
