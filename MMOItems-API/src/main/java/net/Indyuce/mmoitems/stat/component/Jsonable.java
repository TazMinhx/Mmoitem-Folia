package net.Indyuce.mmoitems.stat.component;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Jsonable<T extends ComponentType<?, ?>> {

    @Nullable
    public JsonElement toJson(@NotNull T componentType);
}
