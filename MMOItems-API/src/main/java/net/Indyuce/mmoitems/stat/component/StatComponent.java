package net.Indyuce.mmoitems.stat.component;

import net.Indyuce.mmoitems.stat.annotation.TerminalComponentException;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.apache.commons.lang.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

//TODO define isEmpty()?
public abstract class StatComponent {

    @Nullable
    public StatComponent get(@NotNull String key) {
        throw new TerminalComponentException(this);
    }

    public abstract boolean isEmpty();

    public abstract StatComponent clone();

    public String getAsString() {
        // Same return value as #toString() but casting will throw an error
        // if it's not a string, which is expected behaviour.
        return ((StringComponent) this).getValue();
    }

    public double getAsDouble() {
        return ((NumberComponent) this).doubleValue();
    }

    public int getAsInteger() {
        return ((NumberComponent) this).intValue();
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

    @Nullable
    public static <C extends StatComponent> C clone(@Nullable C component) {
        return component == null ? null : (C) component.clone();
    }
}
