package net.Indyuce.mmoitems.stat.component.builtin.api;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

@Deprecated
public class CommandComponent extends ObjectComponent {

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {

    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        return null;
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {

    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of();
    }
}
