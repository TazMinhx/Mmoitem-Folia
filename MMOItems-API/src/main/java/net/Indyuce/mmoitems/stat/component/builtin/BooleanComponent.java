package net.Indyuce.mmoitems.stat.component.builtin;


import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonPrimitive;
import net.Indyuce.mmoitems.stat.component.Jsonable;
import net.Indyuce.mmoitems.stat.component.Mergeable;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.BooleanComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BooleanComponent extends StatComponent implements Mergeable<BooleanComponentType, BooleanComponent>, Jsonable<BooleanComponentType> {
    private boolean value;

    public BooleanComponent(boolean value) {
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    @Nullable
    @Override
    public JsonElement toJson(@NotNull BooleanComponentType componentType) {
        // TODO rules - should keep true/false? return null or false depending on that
        return new JsonPrimitive(value);
    }

    @Override
    public void merge(BooleanComponentType componentType, BooleanComponent component) {
        switch (componentType.mergeMecanism) {
            case OR:
                value |= component.value;
                break;
            case AND:
                value &= component.value;
                break;
            case XOR:
                value ^= component.value;
                break;
        }
    }
}
