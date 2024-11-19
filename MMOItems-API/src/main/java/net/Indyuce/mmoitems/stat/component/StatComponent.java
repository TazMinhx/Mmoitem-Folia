package net.Indyuce.mmoitems.stat.component;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.lang.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class StatComponent {

    @Nullable
    public StatComponent get(@NotNull String key) {
        throw new RuntimeException("No subcomponent for " + getClass().getSimpleName());
    }

    @NotNull
    public JsonElement toJson() {
        throw new NotImplementedException();
    }

    @Nullable
    @Deprecated
    public StatComponent findComponent(String path) {
        String[] split = path.split("\\.");

        ObjectComponent current = (ObjectComponent) this;
        int n = split.length - 1;
        for (int i = 0; i < n; i++) {
            StatComponent next = current.get(split[i]);
            Validate.notNull(next, "Could not find component " + path);
            current = (ObjectComponent) next;
        }

        return current.get(split[n]);
    }
}
