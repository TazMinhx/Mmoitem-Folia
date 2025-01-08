package net.Indyuce.mmoitems.stat.component.model;

import net.Indyuce.mmoitems.stat.annotation.TerminalComponentException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Cannot be an abstract class just yet because some components are both models and components
 *
 * @param <C>
 */
public interface Model<C extends StatComponent> {

    // TODO find a better name
    @Nullable
    default Model<?> getModel(@NotNull String key) {
        throw new TerminalComponentException(this);
    }
}
