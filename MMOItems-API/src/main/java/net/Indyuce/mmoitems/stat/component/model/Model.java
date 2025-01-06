package net.Indyuce.mmoitems.stat.component.model;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.annotation.TerminalComponentException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

// TODO merge with component?
public interface Model<C extends StatComponent> {

    /**
     * @param builder The builder of the random item being generated
     * @return A random stat data instance which will then be merged onto the
     *         base item template
     */
    C randomizeComponent(MMOItemBuilder builder);

    // TODO change name
    @Nullable
    default Model<?> getModel(@NotNull String key) {
        throw new TerminalComponentException(this);
    }
}
